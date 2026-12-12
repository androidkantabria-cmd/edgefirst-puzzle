package com.example.puzzle.data

import androidx.compose.ui.graphics.ImageBitmap
import com.example.puzzle.model.MuseumCollection
import com.example.puzzle.model.Painting
import com.example.puzzle.network.httpGetImageBitmap
import com.example.puzzle.network.httpGetText
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

object MuseumRepository {
    private val searchCache = mutableMapOf<String, List<Painting>>()
    private val imageCache = mutableMapOf<String, ImageBitmap>()
    private val imageDownloadSemaphore = Semaphore(4)
    private val thumbWidthRegex = Regex("/\\d+px-")
    private val seriesSuffixRegex = Regex("(\\s+--\\s+\\d+.*|\\s+[-#]?\\d+[a-z]?$|\\s+\\(\\d+\\)$|\\s+g\\d+$|\\s+v\\d+$|\\s+edit$)", RegexOption.IGNORE_CASE)

    private fun canonicalMediaUrl(rawUrl: String): String {
        val noQuery = if (rawUrl.contains("wikimedia.org/")) rawUrl.substringBefore('?') else rawUrl
        return noQuery.replace("https://thumb.wikimedia.org/", "https://upload.wikimedia.org/")
    }

    fun seriesKey(title: String): String {
        return title.trim().lowercase()
            .replace(seriesSuffixRegex, "")
            .replace(Regex("\\b\\d{4}(-\\d{2})?(-\\d{2})?\\b"), "")
            .replace(Regex("[^\\p{L}\\p{N}]+"), " ")
            .trim()
            .take(42)
    }

    fun peekCachedImage(url: String?): ImageBitmap? {
        if (url.isNullOrBlank()) return null
        val cleanUrl = canonicalMediaUrl(url)
        return imageCache[cleanUrl] ?: imageCache[url]
    }

    suspend fun loadCachedImage(url: String): ImageBitmap? {
        val cleanUrl = canonicalMediaUrl(url)
        imageCache[cleanUrl]?.let { return it }
        imageCache[url]?.let { return it }

        var loaded: ImageBitmap? = null
        val backoffMs = longArrayOf(0L, 250L, 650L)
        for (waitMs in backoffMs) {
            if (waitMs > 0L) delay(waitMs)
            loaded = imageDownloadSemaphore.withPermit {
                imageCache[cleanUrl]?.let { return@withPermit it }
                httpGetImageBitmap(cleanUrl) ?: if (cleanUrl != url) httpGetImageBitmap(url) else null
            }
            if (loaded != null) break
        }
        if (loaded == null) return null

        if (imageCache.size > 240) {
            imageCache.keys.take(50).forEach { imageCache.remove(it) }
        }
        imageCache[cleanUrl] = loaded
        return loaded
    }

    /**
     * Quietly preloads the top free collections' metadata and leading thumbnails
     * in the background after initial screen render so opening a collection feels instant.
     */
    suspend fun prefetchGalleryWarmup(
        collections: List<MuseumCollection>,
        maxCollections: Int = 3,
        thumbsPerCollection: Int = 6
    ) {
        delay(450)
        val targets = collections.filter { !it.isProOnly }.take(maxCollections)
        for (col in targets) {
            val items = runCatching { fetchMuseumPaintings(col, page = 1) }.getOrDefault(emptyList())
            if (items.isNotEmpty()) {
                prefetchPaintingThumbnails(items, limit = thumbsPerCollection)
            }
            delay(150)
        }
    }

    /**
     * Preloads remote thumbnails for a visible list of paintings using bounded concurrency.
     */
    suspend fun prefetchPaintingThumbnails(paintings: List<Painting>, limit: Int = 10) {
        val urls = paintings
            .asSequence()
            .filter { it.drawableRes == null }
            .mapNotNull { it.thumbnailUrl }
            .filter { peekCachedImage(it) == null }
            .take(limit)
            .toList()
        if (urls.isEmpty()) return
        coroutineScope {
            for (u in urls) {
                launch {
                    runCatching { loadCachedImage(u) }
                }
            }
        }
    }

    // Optional API key for Pixabay (https://pixabay.com/api/docs/) to add extra 16:9 stock photos
    var pixabayApiKey: String = ""

    suspend fun fetchMuseumPaintings(museum: MuseumCollection, page: Int = 1): List<Painting> {
        val cacheKey = "museum:${museum.id}:p$page"
        searchCache[cacheKey]?.let { return it }
        val offset = (page - 1).coerceAtLeast(0) * 50
        val results = when {
            museum.id == "wiki_maps" -> queryWikimedia(
                rawSearch = museum.searchQuery,
                museumLabel = museum.name,
                collectionId = museum.id,
                onlyLandscape = false,
                offset = offset
            )
            museum.id.startsWith("kids_") && page == 1 -> coroutineScope {
                val p1 = async {
                    runCatching {
                        queryWikimedia(
                            rawSearch = museum.searchQuery,
                            museumLabel = museum.name,
                            collectionId = museum.id,
                            onlyLandscape = true,
                            offset = 0
                        )
                    }.getOrDefault(emptyList())
                }
                val p2 = async {
                    runCatching {
                        queryWikimedia(
                            rawSearch = museum.searchQuery,
                            museumLabel = museum.name,
                            collectionId = museum.id,
                            onlyLandscape = true,
                            offset = 50
                        )
                    }.getOrDefault(emptyList())
                }
                val p3 = async {
                    runCatching {
                        if (museum.id == "kids_space_trains") {
                            queryNasa("planet OR rocket OR astronaut", limit = 60, page = 1)
                        } else {
                            queryWikimedia(
                                rawSearch = museum.searchQuery,
                                museumLabel = museum.name,
                                collectionId = museum.id,
                                onlyLandscape = true,
                                offset = 100
                            )
                        }
                    }.getOrDefault(emptyList())
                }
                (p1.await() + p2.await() + p3.await())
                    .distinctBy { seriesKey(it.title).ifBlank { it.id } }
                    .take(100)
                    .map { it.copy(style = "Infantil 3+", museum = museum.name) }
            }
            museum.id.startsWith("kids_") -> queryWikimedia(
                rawSearch = museum.searchQuery,
                museumLabel = museum.name,
                collectionId = museum.id,
                onlyLandscape = true,
                offset = offset + 100
            ).map { it.copy(style = "Infantil 3+") }
            else -> queryWikimedia(
                rawSearch = museum.searchQuery,
                museumLabel = museum.name,
                collectionId = museum.id,
                onlyLandscape = true,
                offset = offset
            )
        }
        if (results.isNotEmpty()) {
            searchCache[cacheKey] = results
        }
        return results
    }

    private fun normalizeSearchQuery(raw: String): Pair<String, Boolean> {
        return when (raw.trim().lowercase()) {
            "nebulosa", "nebulosas", "nebulosa nasa", "galaxia", "espacio", "universo", "planetas" ->
                "(\"Orion Nebula\" OR \"Carina Nebula\" OR \"Andromeda Galaxy\" OR \"Crab Nebula\" OR \"Helix Nebula\")" to true
            "paisaje", "paisaje 16:9", "paisajes" -> "intitle:/(landscape|mountain|valley|waterfall|fjord)/i" to false
            "rascacielos" -> "intitle:/(skyline|skyscraper|Manhattan|Hong_Kong_Night)/i" to false
            "playas", "playa", "islas", "isla" -> "intitle:/(beach|playa|strand|lagoon)/i" to false
            "barcos", "barco", "faros", "faro" -> "intitle:/(lighthouse|leuchtturm|sailboat|Schooner|Frigate)/i" to false
            "trenes", "tren", "ferrocarril" -> "intitle:/(locomotive|steam_train|railway_station|viaduct|railroad)/i" to false
            "coches", "coche", "motos", "moto" -> "intitle:/(Ferrari|Porsche|Lamborghini|Ducati|Bugatti|McLaren)/i" to false
            "montañas", "montaña", "montana", "valles", "valle" -> "intitle:/(Matterhorn|Dolomites|Alps|Mont_Blanc|Bernina)/i" to false
            "cataratas", "cascadas", "lagos" -> "intitle:/(waterfall|wasserfall|cascada|dettifoss)/i" to false
            "mapas", "mapa" -> "intitle:/(Ortelius|Mercator|Piri_Reis|World_Map)/i" to true
            "atardecer" -> "intitle:/(sunset|sunrise|sonnenuntergang)/i" to false
            "bosques", "bosque" -> "intitle:/(redwoods|beech_forest|Waldweg|woodland)/i" to false
            "océano", "oceano" -> "intitle:/(ocean|lighthouse|coastline)/i" to false
            "auroras", "aurora" -> "intitle:/(Aurora|Polarlicht|Northern_lights)/i" to false
            "animales" -> "intitle:/(Panthera_leo|African_lion|Panthera_tigris|Loxodonta|bald_eagle|leopard|cheetah|brown_bear)/i" to false
            "castillos", "castillo" -> "intitle:/(Neuschwanstein|Alhambra|Mont-Saint-Michel|Château|Schloss|Castle)/i" to false
            "monumento", "monumentos", "iconos", "icónicos" -> "intitle:/(Eiffel_Tower|Tour_Eiffel|Eiffelturm|Colosseo|Colosseum|Taj_Mahal|Parthenon|Sagrada_Familia)/i" to false
            "fuente", "fuentes" -> "intitle:/(Trevi_fountain|Fontana|Springbrunnen|Neptunbrunnen|fountain)/i" to false
            "puente", "puentes" -> "intitle:/(Golden_Gate_Bridge|Tower_Bridge|Brooklyn_Bridge|Rialto_Bridge|bridge|puente|brücke)/i" to false
            "plaza", "plazas", "maravilla", "maravillas" -> "intitle:/(Machu_Picchu|Santorini|Petra|Grand_Canal|Plaza_Mayor|Venezia|Venice)/i" to false
            "catedral", "catedrales" -> "intitle:/(Cathedral|Catedral|Notre-Dame|Basilica|Duomo)/i" to false
            "torre", "torres" -> "intitle:/(Eiffel_Tower|Tour_Eiffel|Tokyo_Tower|Big_Ben)/i" to false
            "flores", "flor" -> "intitle:/(Tulipa|sunflower|water_lily|rose_garden|tulip_festival)/i" to false
            "parís", "paris" -> "intitle:/(Paris|Eiffel|Louvre|Seine)/i" to false
            "tokio" -> "intitle:/(Mount_Fuji|Kinkaku|Fushimi_Inari|Himeji|Tokyo_Tower|Kyoto)/i" to false
            "niños", "ninos", "infantil", "kids" -> "puppy OR kitten OR butterfly OR dinosaur OR panda OR dolphin" to true
            "dinosaurios", "dinosaurio" -> "dinosaur OR triceratops OR tyrannosaurus" to true
            else -> "intitle:/${raw.replace(Regex("[^\\p{L}\\p{N}_\\s-]"), "").trim().replace(" ", "_")}/i" to false
        }
    }

    suspend fun searchPaintings(query: String, page: Int = 1): List<Painting> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        val cacheKey = "search:${trimmed.lowercase()}:p$page"
        searchCache[cacheKey]?.let { return it }

        val offset = (page - 1).coerceAtLeast(0) * 50
        val (normalized, bypassQuality) = normalizeSearchQuery(trimmed)
        val allowPortrait = normalized.contains("comic") || normalized.contains("map")
        val pixabayResults = if (pixabayApiKey.isNotBlank() && page == 1) {
            runCatching { queryPixabay(query = trimmed, limit = 30) }.getOrDefault(emptyList())
        } else {
            emptyList()
        }
        val wikiPrimary = if (bypassQuality) {
            runCatching {
                queryWikimedia(
                    rawSearch = "filetype:bitmap $normalized",
                    museumLabel = "Galería HD",
                    onlyLandscape = !allowPortrait,
                    offset = offset
                )
            }.getOrDefault(emptyList())
        } else {
            runCatching {
                queryWikimedia(
                    rawSearch = "filetype:bitmap incategory:Quality_images $normalized",
                    museumLabel = "Galería Quality HD",
                    onlyLandscape = true,
                    offset = offset
                )
            }.getOrDefault(emptyList())
        }
        val wikiFallback = if (bypassQuality || wikiPrimary.size + pixabayResults.size >= 6) {
            emptyList()
        } else {
            runCatching {
                queryWikimedia(
                    rawSearch = "filetype:bitmap $normalized",
                    museumLabel = "Galería HD 16:9",
                    onlyLandscape = true,
                    offset = offset
                )
            }.getOrDefault(emptyList())
        }

        val combined = (pixabayResults + wikiPrimary + wikiFallback)
            .distinctBy { seriesKey(it.title).ifBlank { it.id } }
        if (combined.isNotEmpty()) {
            searchCache[cacheKey] = combined
        }
        return combined
    }

    @Suppress("UNCHECKED_CAST")
    private suspend fun queryArtInstituteChicago(query: String, limit: Int = 12): List<Painting> {
        val encoded = encodeUrlParam(query)
        val apiUrl = "https://api.artic.edu/api/v1/artworks/search" +
            "?q=$encoded&fields=id,title,artist_title,date_display,image_id,style_title,description&limit=$limit"
        val body = httpGetText(apiUrl) ?: return emptyList()
        val root = SimpleJson.parseObject(body) ?: return emptyList()
        val data = root["data"] as? List<Any?> ?: return emptyList()

        val items = mutableListOf<Painting>()
        for (rawItem in data) {
            val item = rawItem as? Map<String, Any?> ?: continue
            val imageId = item["image_id"] as? String ?: continue
            if (imageId.isBlank()) continue
            val id = item["id"]?.toString() ?: imageId
            val title = (item["title"] as? String)?.trim()?.takeIf { it.isNotBlank() } ?: continue
            val artist = (item["artist_title"] as? String)?.trim()?.takeIf { it.isNotBlank() } ?: "Art Institute of Chicago"
            val year = (item["date_display"] as? String)?.trim()?.takeIf { it.isNotBlank() } ?: "Dominio público"
            val style = (item["style_title"] as? String)?.trim()?.takeIf { it.isNotBlank() } ?: "Obra de Museo"
            val desc = stripHtml(item["description"] as? String)?.take(420)
                ?: "Obra de la colección del Art Institute of Chicago."
            items.add(
                Painting(
                    id = "artic_$id",
                    title = title,
                    artist = artist,
                    year = year,
                    museum = "Art Institute of Chicago",
                    style = style,
                    description = desc,
                    story = desc,
                    drawableRes = null,
                    thumbnailUrl = "https://www.artic.edu/iiif/2/$imageId/full/400,/0/default.jpg",
                    imageUrl = "https://www.artic.edu/iiif/2/$imageId/full/843,/0/default.jpg",
                    isUnlockedByDefault = true
                )
            )
        }
        return items
    }

    @Suppress("UNCHECKED_CAST")
    private suspend fun queryCleveland(query: String, limit: Int = 12): List<Painting> {
        val encoded = encodeUrlParam(query)
        val apiUrl = "https://openaccess-api.clevelandart.org/api/artworks/?q=$encoded&has_image=1&cc0=1&limit=$limit"
        val body = httpGetText(apiUrl) ?: return emptyList()
        val root = SimpleJson.parseObject(body) ?: return emptyList()
        val data = root["data"] as? List<Any?> ?: return emptyList()

        val items = mutableListOf<Painting>()
        for (rawItem in data) {
            val item = rawItem as? Map<String, Any?> ?: continue
            val images = item["images"] as? Map<String, Any?> ?: continue
            val webImg = images["web"] as? Map<String, Any?> ?: continue
            val webUrl = (webImg["url"] as? String)?.takeIf { it.isNotBlank() } ?: continue
            val id = item["id"]?.toString() ?: webUrl
            val title = (item["title"] as? String)?.trim()?.takeIf { it.isNotBlank() } ?: continue
            val creators = item["creators"] as? List<Any?>
            val firstCreator = creators?.firstOrNull() as? Map<String, Any?>
            val artist = (firstCreator?.get("description") as? String)?.trim()?.takeIf { it.isNotBlank() }
                ?: "Cleveland Museum of Art"
            val year = (item["creation_date"] as? String)?.trim()?.takeIf { it.isNotBlank() } ?: "Dominio público"
            val style = (item["technique"] as? String)?.trim()?.takeIf { it.isNotBlank() } ?: "Obra de Museo"
            val rawDesc = (item["fun_fact"] as? String)?.takeIf { it.isNotBlank() }
                ?: (item["description"] as? String)
            val desc = stripHtml(rawDesc)?.take(420)
                ?: "Obra de acceso abierto del Cleveland Museum of Art."
            items.add(
                Painting(
                    id = "clev_$id",
                    title = title,
                    artist = artist,
                    year = year,
                    museum = "Cleveland Museum of Art",
                    style = style,
                    description = desc,
                    story = desc,
                    drawableRes = null,
                    thumbnailUrl = webUrl,
                    imageUrl = webUrl,
                    isUnlockedByDefault = true
                )
            )
        }
        return items
    }

    private val junkKeywords = listOf(
        "diagram", "chart", "graph", "logo", "icon", "flag", "locator",
        "screenshot", "scan", "document", "stub", "banner", "coat of arms",
        "emblem", "signature", "badge", "patch", "briefing", "conference",
        "ceremony", "award", "signing", "blueprint", "schematic", "portrait",
        "postkarte", "championship", "table tennis", "fountain pen", "writing",
        "leporicypraea", "ponticus", "sprinkler", "accidente", "accident",
        "compilation", "annotated", "statue", "sculpture", "busto", "head ",
        "pavilion", "archmus", "rhyton", "dead "
    )

    private val nonAnimalBanKeywords = listOf(
        "macaque", "monkey", "chimpanzee", "gorilla", "hummingbird", "flycatcher",
        "cuckoo", "sparrow", "pigeon", "duck", "gull", "eagle", "moth", "butterfly",
        "beetle", "insect", "spider", "mushroom", "fungus", "porling", "ganoderma",
        "snail", "shell", "lionfish", "nebularia", "nebularis", "lacinia", "chlosyne",
        "wren", "trithemis", "heteractis", "amphiprion", "pez payaso", "lopinga",
        "hipparchia", "sarangesa", "seal", "phoca", "ibex", "ladybug", "woodland brown",
        "woodland grayling"
    )

    private fun isGoodPuzzleTitle(title: String, collectionId: String? = null): Boolean {
        val lower = title.lowercase()
        if (junkKeywords.any { lower.contains(it) }) return false
        if (lower.startsWith("img ") || lower.startsWith("dsc ") || lower.startsWith("dscn")) return false
        val isKidsCollection = collectionId?.startsWith("kids_") == true
        if (!isKidsCollection && collectionId != "wiki_animals" && nonAnimalBanKeywords.any { lower.contains(it) }) {
            return false
        }
        return when (collectionId) {
            "monuments_iconic" -> !lower.contains("sabazios") && !lower.contains("binnenzijde")
            "fountains_iconic" -> listOf("fountain", "fontana", "fontaine", "brunnen", "fuente").any { lower.contains(it) }
            "bridges_iconic" -> listOf("bridge", "puente", "brücke", "ponte", "pont ").any { lower.contains(it) }
            "castles_palaces" -> !lower.contains("japan") && !lower.contains("himeji")
            "wiki_beaches" -> !lower.contains("birnbaum") && !lower.contains("café") && !lower.contains("monument")
            "wiki_cars" -> !lower.contains("corvette") && !lower.contains("museum") && !lower.contains("education")
            "wiki_ships" -> !lower.contains("submarine") && !lower.contains("tennis") && !lower.contains("busto") && !lower.contains("graffiti")
            "wiki_aurora" -> !lower.contains("cruiser") && !lower.contains("croiseur") && !lower.contains("apartment") &&
                !lower.contains("hotel") && !lower.contains("mühle") && !lower.contains("brücke")
            "wiki_flowers" -> !lower.contains("nissan")
            "wiki_forests" -> !lower.contains("colchicum") && !lower.contains("wegweiser") && !lower.contains("water tower")
            "wiki_deserts" -> !lower.contains("lionnes") && !lower.contains("louvre") && !lower.contains("saharatech")
            "wiki_animals" -> !lower.contains("river") && !lower.contains("danaus") && !lower.contains("agama")
            "wiki_maps" -> listOf("map", "orbis", "theatrum", "atlas", "world").any { lower.contains(it) }
            else -> true
        }
    }

    @Suppress("UNCHECKED_CAST")
    private suspend fun queryNasa(query: String, limit: Int = 100, page: Int = 1): List<Painting> {
        val encoded = encodeUrlParam(query)
        val apiUrl = "https://images-api.nasa.gov/search?q=$encoded&media_type=image&page_size=$limit&page=$page"
        val body = httpGetText(apiUrl) ?: return emptyList()
        val root = SimpleJson.parseObject(body) ?: return emptyList()
        val collection = root["collection"] as? Map<String, Any?> ?: return emptyList()
        val rawItems = collection["items"] as? List<Any?> ?: return emptyList()

        val items = mutableListOf<Painting>()
        for (rawItem in rawItems) {
            if (items.size >= limit) break
            val item = rawItem as? Map<String, Any?> ?: continue
            val dataList = item["data"] as? List<Any?> ?: continue
            val meta = dataList.firstOrNull() as? Map<String, Any?> ?: continue
            val links = item["links"] as? List<Any?> ?: continue
            val linkObj = links.firstOrNull() as? Map<String, Any?> ?: continue
            val thumbHref = (linkObj["href"] as? String)?.takeIf {
                it.startsWith("http") && (it.endsWith(".jpg", true) || it.endsWith(".jpeg", true))
            } ?: continue
            val nasaId = (meta["nasa_id"] as? String)?.takeIf { it.isNotBlank() } ?: thumbHref
            val title = (meta["title"] as? String)?.trim()?.takeIf { it.isNotBlank() && isGoodPuzzleTitle(it) } ?: continue
            val center = (meta["center"] as? String)?.trim()?.takeIf { it.isNotBlank() } ?: "NASA"
            val year = (meta["date_created"] as? String)?.take(4) ?: "NASA"
            val desc = stripHtml(meta["description"] as? String)?.take(420)
                ?: "Fotografía espacial HD de la NASA."
            items.add(
                Painting(
                    id = "nasa_$nasaId",
                    title = title,
                    artist = center,
                    year = year,
                    museum = "NASA Espacio HD",
                    style = "Espacio · 16:9",
                    description = desc,
                    story = desc,
                    drawableRes = null,
                    thumbnailUrl = thumbHref,
                    imageUrl = thumbHref,
                    isUnlockedByDefault = true
                )
            )
        }
        return items
    }

    @Suppress("UNCHECKED_CAST")
    private suspend fun queryPixabay(query: String, limit: Int = 18): List<Painting> {
        if (pixabayApiKey.isBlank()) return emptyList()
        val encoded = encodeUrlParam(query)
        val apiUrl = "https://pixabay.com/api/?key=${encodeUrlParam(pixabayApiKey)}&q=$encoded" +
            "&image_type=photo&orientation=horizontal&safesearch=true&per_page=$limit"
        val body = httpGetText(apiUrl) ?: return emptyList()
        val root = SimpleJson.parseObject(body) ?: return emptyList()
        val hits = root["hits"] as? List<Any?> ?: return emptyList()

        val items = mutableListOf<Painting>()
        for (rawHit in hits) {
            val hit = rawHit as? Map<String, Any?> ?: continue
            val id = hit["id"]?.toString() ?: continue
            val preview = (hit["webformatURL"] as? String)?.takeIf { it.isNotBlank() } ?: continue
            val full = (hit["largeImageURL"] as? String)?.takeIf { it.isNotBlank() } ?: preview
            val tags = (hit["tags"] as? String)?.trim()?.takeIf { it.isNotBlank() } ?: "Fotografía HD"
            val user = (hit["user"] as? String)?.trim()?.takeIf { it.isNotBlank() } ?: "Pixabay"
            items.add(
                Painting(
                    id = "pixabay_$id",
                    title = tags.replaceFirstChar { it.uppercase() },
                    artist = user,
                    year = "HD 16:9",
                    museum = "Pixabay",
                    style = "Fotografía Panorámica",
                    description = "Fotografía panorámica libre de derechos ($tags).",
                    story = "Fotografía panorámica libre de derechos ($tags).",
                    drawableRes = null,
                    thumbnailUrl = preview,
                    imageUrl = full,
                    isUnlockedByDefault = true
                )
            )
        }
        return items
    }

    @Suppress("UNCHECKED_CAST")
    private suspend fun queryWikimedia(
        rawSearch: String,
        museumLabel: String,
        collectionId: String? = null,
        onlyLandscape: Boolean = false,
        offset: Int = 0
    ): List<Painting> {
        val encoded = encodeUrlParam(rawSearch)
        val thumbW = 330
        val limit = 50
        val apiUrl = "https://commons.wikimedia.org/w/api.php" +
            "?action=query&generator=search&gsrsearch=$encoded" +
            "&gsrnamespace=6&gsrlimit=$limit&gsroffset=$offset&prop=imageinfo&iiprop=url|size|extmetadata" +
            "&iiextmetadatafilter=Artist|DateTimeOriginal|ImageDescription&iiextmetadatalanguage=es" +
            "&iiurlwidth=$thumbW&format=json&origin=*"

        val body = httpGetText(apiUrl) ?: return emptyList()
        val root = SimpleJson.parseObject(body) ?: return emptyList()
        val query = root["query"] as? Map<String, Any?> ?: return emptyList()
        val pages = query["pages"] as? Map<String, Any?> ?: return emptyList()

        val items = mutableListOf<Painting>()
        for ((pageId, rawPage) in pages) {
            val page = rawPage as? Map<String, Any?> ?: continue
            val rawTitle = page["title"] as? String ?: continue
            if (!(rawTitle.endsWith(".jpg", true) || rawTitle.endsWith(".jpeg", true) || rawTitle.endsWith(".webp", true))) {
                continue
            }
            val cleanTitle = cleanCommonsTitle(rawTitle)
            if (!isGoodPuzzleTitle(cleanTitle, collectionId)) continue
            val infoList = page["imageinfo"] as? List<Any?> ?: continue
            val info = infoList.firstOrNull() as? Map<String, Any?> ?: continue

            val isKids = collectionId?.startsWith("kids_") == true
            val minW = if (isKids) 800.0 else 1000.0
            val minH = if (isKids) 500.0 else 600.0
            val w = (info["width"] as? Number)?.toDouble() ?: 0.0
            val h = (info["height"] as? Number)?.toDouble() ?: 0.0
            if (w < minW || h < minH) continue
            if (onlyLandscape) {
                val ratio = w / h
                val minRatio = if (isKids) 1.0 else 1.25
                if (ratio < minRatio || ratio > 2.4) continue
            }

            val rawThumb = info["thumburl"] as? String
            val rawFull = info["url"] as? String
            val fastThumbUrl = rawThumb?.let(::canonicalMediaUrl)
                ?: rawFull?.let(::canonicalMediaUrl)
                ?: continue
            val boardUrl = if (rawThumb != null && w > 960.0 && thumbWidthRegex.containsMatchIn(fastThumbUrl)) {
                thumbWidthRegex.replace(fastThumbUrl, "/960px-")
            } else {
                rawFull?.let(::canonicalMediaUrl) ?: fastThumbUrl
            }

            val extMeta = info["extmetadata"] as? Map<String, Any?>
            val metaArtist = extractMetaText(extMeta, "Artist")?.take(80) ?: "Colección HD"
            val metaYear = extractMetaText(extMeta, "DateTimeOriginal")?.take(32) ?: "Dominio público"
            val metaDesc = extractMetaText(extMeta, "ImageDescription")?.take(420)
                ?: "Fotografía HD de $museumLabel."
            items.add(
                Painting(
                    id = "wiki_$pageId",
                    title = cleanTitle,
                    artist = metaArtist,
                    year = metaYear,
                    museum = museumLabel,
                    style = if (onlyLandscape) "Panorámica 16:9" else "Colección HD",
                    description = metaDesc,
                    story = metaDesc,
                    drawableRes = null,
                    thumbnailUrl = fastThumbUrl,
                    imageUrl = boardUrl,
                    isUnlockedByDefault = true
                )
            )
        }
        return items
            .distinctBy { seriesKey(it.title).ifBlank { it.id } }
            .sortedBy { (it.title.hashCode() * 31) xor it.id.hashCode() }
    }

    @Suppress("UNCHECKED_CAST")
    private fun extractMetaText(extMeta: Map<String, Any?>?, key: String): String? {
        val entry = extMeta?.get(key) as? Map<String, Any?> ?: return null
        val raw = entry["value"] as? String ?: return null
        return stripHtml(raw)
    }

    private fun stripHtml(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        val stripped = raw
            .replace(Regex("<[^>]*>"), " ")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace(Regex("\\s+"), " ")
            .trim()
        return stripped.takeIf { it.isNotBlank() }
    }

    private fun cleanCommonsTitle(rawTitle: String): String {
        return rawTitle
            .removePrefix("File:")
            .substringBeforeLast('.')
            .replace('_', ' ')
            .replace(" - Google Art Project", "")
            .replace(" - Google Cultural Institute", "")
            .trim()
    }

    private fun encodeUrlParam(value: String): String {
        val sb = StringBuilder()
        for (byte in value.encodeToByteArray()) {
            val ch = byte.toInt() and 0xFF
            when {
                ch in 'a'.code..'z'.code ||
                    ch in 'A'.code..'Z'.code ||
                    ch in '0'.code..'9'.code ||
                    ch == '-'.code || ch == '_'.code || ch == '.'.code -> sb.append(ch.toChar())
                ch == ' '.code -> sb.append("%20")
                else -> {
                    val hex = ch.toString(16).uppercase().padStart(2, '0')
                    sb.append('%').append(hex)
                }
            }
        }
        return sb.toString()
    }
}
