package com.example.puzzle.data

import androidx.compose.ui.graphics.ImageBitmap
import com.example.puzzle.model.MuseumCollection
import com.example.puzzle.model.Painting
import com.example.puzzle.network.httpGetImageBitmap
import com.example.puzzle.network.httpGetText
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

object MuseumRepository {
    private val searchCache = mutableMapOf<String, List<Painting>>()
    private val imageCache = mutableMapOf<String, ImageBitmap>()
    private val inFlightImages = mutableMapOf<String, CompletableDeferred<ImageBitmap?>>()
    // Cross-collection ownership map so the exact same Wikimedia photo never repeats in two different categories
    private val globalItemOwner = mutableMapOf<String, String>()
    private val imageDownloadSemaphore = Semaphore(8)
    private val thumbWidthRegex = Regex("/\\d+px-")
    private val seriesSuffixRegex = Regex("(\\s+--\\s+\\d+.*|\\s+[-#]?\\d+[a-z]?$|\\s+\\(\\d+\\)$|\\s+g\\d+$|\\s+v\\d+$|\\s+edit$)", RegexOption.IGNORE_CASE)
    private val duplicateNoiseWords = setOf(
        "view", "from", "the", "and", "with", "near", "over", "front", "rear", "side",
        "left", "right", "interior", "exterior", "panorama", "panoramic", "night",
        "sunset", "sunrise", "winter", "summer", "autumn", "spring", "aerial", "detail",
        "crop", "cropped", "hdr", "retouched", "edit", "photo", "image", "frontansicht",
        "heckansicht", "seitenansicht", "ansicht", "nord", "sued", "ost", "west",
        "north", "south", "east", "de", "del", "la", "el", "los", "las", "di", "da", "in", "at", "of", "by", "on", "to"
    )

    private fun canonicalMediaUrl(rawUrl: String): String {
        val noQuery = if (rawUrl.contains("wikimedia.org/")) rawUrl.substringBefore('?') else rawUrl
        return noQuery.replace("https://thumb.wikimedia.org/", "https://upload.wikimedia.org/")
    }

    fun seriesKey(title: String): String {
        val cleaned = title.trim().lowercase()
            .replace(seriesSuffixRegex, "")
            .replace(Regex("\\b\\d{4}(-\\d{2})?(-\\d{2})?\\b"), " ")
            .replace(Regex("\\b(img|dsc|dscn|p\\d{3,}|pa\\d+|pb\\d+|dji)\\w*\\b"), " ")
            .replace(Regex("\\b\\d+\\b"), " ")
            .replace(Regex("[^\\p{L}\\p{N}]+"), " ")
            .trim()
        val tokens = cleaned.split(" ").filter { it.length >= 2 && it !in duplicateNoiseWords }
        return (if (tokens.isNotEmpty()) tokens.take(5).joinToString(" ") else cleaned).take(44)
    }

    internal fun subjectStem(title: String): String {
        val key = seriesKey(title)
        val tokens = key.split(" ").filter { it.length >= 3 }
        return tokens.take(2).joinToString(" ").ifBlank { key }
    }

    internal fun deduplicatePaintings(
        items: List<Painting>,
        collectionId: String? = null,
        maxPerSubjectStem: Int = 2,
        enforceGlobalOwnership: Boolean = true
    ): List<Painting> {
        val seenIds = HashSet<String>()
        val seenUrls = HashSet<String>()
        val seenSeries = HashSet<String>()
        val stemCounts = HashMap<String, Int>()
        val out = ArrayList<Painting>(items.size)

        for (p in items) {
            if (!seenIds.add(p.id)) continue
            val thumbCanonical = p.thumbnailUrl?.let(::canonicalMediaUrl)
            if (thumbCanonical != null && !seenUrls.add(thumbCanonical)) continue
            val sKey = seriesKey(p.title).ifBlank { p.id }
            if (!seenSeries.add(sKey)) continue

            if (enforceGlobalOwnership && collectionId != null) {
                val idOwner = globalItemOwner[p.id]
                if (idOwner != null && idOwner != collectionId) continue
                if (thumbCanonical != null) {
                    val urlOwner = globalItemOwner[thumbCanonical]
                    if (urlOwner != null && urlOwner != collectionId) continue
                }
            }

            val stem = subjectStem(p.title)
            if (stem.isNotBlank() && maxPerSubjectStem > 0) {
                val count = stemCounts[stem] ?: 0
                if (count >= maxPerSubjectStem) continue
                stemCounts[stem] = count + 1
            }

            if (enforceGlobalOwnership && collectionId != null) {
                globalItemOwner[p.id] = collectionId
                if (thumbCanonical != null) {
                    globalItemOwner[thumbCanonical] = collectionId
                }
            }
            out.add(p)
        }
        return out
    }

    private fun imageCacheKey(cleanUrl: String, isThumbnail: Boolean): String =
        if (isThumbnail) "t:$cleanUrl" else "f:$cleanUrl"

    fun peekCachedImage(url: String?, isThumbnail: Boolean = true): ImageBitmap? {
        if (url.isNullOrBlank()) return null
        val cleanUrl = canonicalMediaUrl(url)
        val preferredKey = imageCacheKey(cleanUrl, isThumbnail)
        return imageCache[preferredKey]
            ?: (if (isThumbnail) imageCache[imageCacheKey(cleanUrl, false)] else null)
            ?: imageCache[cleanUrl]
            ?: imageCache[url]
    }

    suspend fun loadCachedImage(url: String, isThumbnail: Boolean = false): ImageBitmap? {
        val cleanUrl = canonicalMediaUrl(url)
        val key = imageCacheKey(cleanUrl, isThumbnail)
        peekCachedImage(cleanUrl, isThumbnail)?.let { return it }

        // Deduplicate concurrent downloads for the exact same image (prefetch + visible card)
        val existingInFlight = inFlightImages[key]
        if (existingInFlight != null) {
            return existingInFlight.await()
        }

        val deferred = CompletableDeferred<ImageBitmap?>()
        inFlightImages[key] = deferred
        try {
            val maxDim = if (isThumbnail) 512 else 2048
            var loaded: ImageBitmap? = null
            val backoffMs = if (isThumbnail) longArrayOf(0L, 120L) else longArrayOf(0L, 180L, 480L)
            for (waitMs in backoffMs) {
                if (waitMs > 0L) delay(waitMs)
                loaded = imageDownloadSemaphore.withPermit {
                    peekCachedImage(cleanUrl, isThumbnail)?.let { return@withPermit it }
                    httpGetImageBitmap(cleanUrl, maxDimension = maxDim)
                        ?: if (cleanUrl != url) httpGetImageBitmap(url, maxDimension = maxDim) else null
                }
                if (loaded != null) break
            }
            if (loaded != null) {
                if (imageCache.size > 320) {
                    imageCache.keys.take(70).forEach { imageCache.remove(it) }
                }
                imageCache[key] = loaded
            }
            deferred.complete(loaded)
            return loaded
        } catch (t: Throwable) {
            deferred.complete(null)
            return null
        } finally {
            inFlightImages.remove(key)
        }
    }

    /**
     * Quietly preloads all free collections' metadata and leading thumbnails in bounded
     * batches after initial render so every collection opens fast and automatically.
     */
    suspend fun prefetchGalleryWarmup(
        collections: List<MuseumCollection>,
        maxCollections: Int = collections.size,
        thumbsPerCollection: Int = 6
    ) {
        delay(220)
        val targets = collections.filter { !it.isProOnly }.take(maxCollections)
        for (batch in targets.chunked(3)) {
            coroutineScope {
                for (col in batch) {
                    launch {
                        val items = runCatching { fetchMuseumPaintings(col, page = 1) }.getOrDefault(emptyList())
                        if (items.isNotEmpty()) {
                            prefetchPaintingThumbnails(items, limit = thumbsPerCollection)
                        }
                    }
                }
            }
        }
    }

    /**
     * Preloads remote thumbnails for a visible list of paintings using bounded concurrency.
     */
    suspend fun prefetchPaintingThumbnails(paintings: List<Painting>, limit: Int = 18) {
        val urls = paintings
            .asSequence()
            .filter { it.drawableRes == null }
            .mapNotNull { it.thumbnailUrl }
            .distinct()
            .filter { peekCachedImage(it, isThumbnail = true) == null }
            .take(limit)
            .toList()
        if (urls.isEmpty()) return
        coroutineScope {
            for (u in urls) {
                launch {
                    runCatching { loadCachedImage(u, isThumbnail = true) }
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
            museum.id == "wiki_maps" -> deduplicatePaintings(
                queryWikimedia(
                    rawSearch = museum.searchQuery,
                    museumLabel = museum.name,
                    collectionId = museum.id,
                    onlyLandscape = false,
                    offset = offset
                ),
                collectionId = museum.id,
                maxPerSubjectStem = 2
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
                deduplicatePaintings(p1.await() + p2.await(), collectionId = museum.id, maxPerSubjectStem = 2)
                    .take(60)
                    .map { it.copy(style = "Infantil 3+", museum = museum.name) }
            }
            museum.id.startsWith("kids_") -> deduplicatePaintings(
                queryWikimedia(
                    rawSearch = museum.searchQuery,
                    museumLabel = museum.name,
                    collectionId = museum.id,
                    onlyLandscape = true,
                    offset = offset + 50
                ).map { it.copy(style = "Infantil 3+") },
                collectionId = museum.id,
                maxPerSubjectStem = 2
            )
            else -> {
                val firstBatch = queryWikimedia(
                    rawSearch = museum.searchQuery,
                    museumLabel = museum.name,
                    collectionId = museum.id,
                    onlyLandscape = true,
                    offset = offset
                )
                val broadenedBatch = if (firstBatch.size < 6 && museum.searchQuery.contains("incategory:Quality_images")) {
                    // Auto-fallback: relax Quality_images filter if a collection query returned too few results
                    val relaxedQuery = museum.searchQuery.replace("incategory:Quality_images", "").replace("  ", " ").trim()
                    val relaxed = runCatching {
                        queryWikimedia(
                            rawSearch = relaxedQuery,
                            museumLabel = museum.name,
                            collectionId = museum.id,
                            onlyLandscape = true,
                            offset = offset
                        )
                    }.getOrDefault(emptyList())
                    firstBatch + relaxed
                } else {
                    firstBatch
                }
                val combined = if (page == 1 && broadenedBatch.size < 18) {
                    val secondBatch = runCatching {
                        queryWikimedia(
                            rawSearch = museum.searchQuery,
                            museumLabel = museum.name,
                            collectionId = museum.id,
                            onlyLandscape = true,
                            offset = offset + 50
                        )
                    }.getOrDefault(emptyList())
                    broadenedBatch + secondBatch
                } else {
                    broadenedBatch
                }
                deduplicatePaintings(combined, collectionId = museum.id, maxPerSubjectStem = 2)
            }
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

        val combined = deduplicatePaintings(
            pixabayResults + wikiPrimary + wikiFallback,
            collectionId = null,
            maxPerSubjectStem = 2,
            enforceGlobalOwnership = false
        )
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
        "postkarte", "postcard", "championship", "table tennis", "fountain pen", "writing",
        "leporicypraea", "ponticus", "sprinkler", "accidente", "accident",
        "compilation", "annotated", "statue", "sculpture", "busto", "head ",
        "pavilion", "archmus", "rhyton", "dead ", "skeleton", "fossil", "skull",
        "plaque", "signpost", "street sign", "info board", "ticket", "stamp ",
        "coin ", "medal", "grave", "tombstone", "cemetery", "tank ", "panzer",
        "howitzer", "missile", "warship", "battleship", "destroyer", "submarine",
        "sewing machine", "cocktail", "beer ", "wine ", "bottle", "steering wheel",
        "dashboard", "cockpit", "engine bay", "wheel rim", "license plate",
        "organ pipes", "altarpiece", "stained glass", "ceiling detail", "floor plan",
        "cross section", "map of ", "location map", "drawing of", "etching", "engraving",
        "museum interior", "exhibition", "display case", "taxidermy", "stuffed ",
        "mounted specimen", "doll ", "toy ", "lego ", "figurine", "graffiti", "poster"
    )

    private val nonAnimalBanKeywords = listOf(
        "macaque", "monkey", "chimpanzee", "gorilla", "hummingbird", "flycatcher",
        "cuckoo", "sparrow", "pigeon", "duck", "gull", "eagle", "moth", "butterfly",
        "beetle", "insect", "spider", "mushroom", "fungus", "porling", "ganoderma",
        "snail", "shell", "lionfish", "nebularia", "nebularis", "lacinia", "chlosyne",
        "wren", "trithemis", "heteractis", "amphiprion", "pez payaso", "lopinga",
        "hipparchia", "sarangesa", "seal", "phoca", "ibex", "ladybug", "woodland brown",
        "woodland grayling", "frigatebird"
    )

    internal fun isTitleAllowedForCollection(title: String, collectionId: String? = null, desc: String = ""): Boolean {
        val lower = title.lowercase()
        val combined = "$lower ${desc.lowercase()}"
        if (junkKeywords.any { lower.contains(it) }) return false
        if (lower.startsWith("img ") || lower.startsWith("dsc ") || lower.startsWith("dscn")) return false
        val isKidsCollection = collectionId?.startsWith("kids_") == true
        if (!isKidsCollection && collectionId != "wiki_animals" && nonAnimalBanKeywords.any { lower.contains(it) }) {
            return false
        }
        return when (collectionId) {
            "monuments_iconic" ->
                listOf("eiffel", "colosseo", "colosseum", "taj mahal", "parthenon", "sagrada familia", "statue of liberty", "arc de triomphe", "brandenburg", "big ben")
                    .any { lower.contains(it) } &&
                    !lower.contains("trevi") && !lower.contains("sabazios") && !lower.contains("binnenzijde") &&
                    !lower.contains("model") && !lower.contains("replica") && !lower.contains("souvenir")

            "fountains_iconic" ->
                listOf("fountain", "fontana", "fontaine", "brunnen", "fuente").any { lower.contains(it) } &&
                    !lower.contains("pen") && !lower.contains("drinking")

            "bridges_iconic" ->
                listOf("bridge", "puente", "brücke", "ponte", "pont ").any { lower.contains(it) } &&
                    !lower.contains("glenfinnan") && !lower.contains("landwasser") && !lower.contains("locomotive") && !lower.contains("train")

            "wonders_plazas" ->
                listOf("machu picchu", "santorini", "oia", "khazneh", "petra", "grand canal", "plaza mayor", "san marco", "angkor", "chichen itza")
                    .any { lower.contains(it) } &&
                    !lower.contains("petra ") && !lower.contains("venice beach") && !lower.contains("painting")

            "castles_palaces" ->
                listOf("neuschwanstein", "alhambra", "mont-saint-michel", "château", "chateau", "schloss", "hohenzollern", "alcázar", "alcazar", "eilean donan", "chambord", "chenonceau", "edinburgh castle", "windsor castle")
                    .any { lower.contains(it) } &&
                    !lower.contains("newcastle") && !lower.contains("japan") && !lower.contains("himeji") && !lower.contains("street")

            "wiki_cathedrals" ->
                listOf("cathedral", "catedral", "notre-dame", "duomo", "basilica", "westminster abbey")
                    .any { lower.contains(it) } &&
                    !lower.contains("organ") && !lower.contains("window") && !lower.contains("detail") && !lower.contains("crypt") && !lower.contains("rue ")

            "wiki_skyscrapers" ->
                listOf("skyline", "skyscraper", "manhattan", "hong kong", "burj khalifa", "chicago", "singapore", "dubai marina")
                    .any { lower.contains(it) } &&
                    !lower.contains("cocktail") && !lower.contains("bench") && !lower.contains("subway")

            "wiki_beaches" ->
                listOf("beach", "playa", "lagoon", "maldives", "seychelles", "bora bora", "coastline")
                    .any { lower.contains(it) } &&
                    !lower.contains("strand") && !lower.contains("birnbaum") && !lower.contains("café") && !lower.contains("monument") && !lower.contains("parking")

            "wiki_ships" ->
                listOf("lighthouse", "leuchtturm", "sailboat", "tall ship", "sailing ship", "windjammer", "galleon", "clipper")
                    .any { lower.contains(it) } &&
                    !lower.contains("frigatebird") && !lower.contains("bird") && !lower.contains("navy") && !lower.contains("destroyer") && !lower.contains("tennis")

            "wiki_trains" ->
                listOf("locomotive", "train", "viaduct", "glenfinnan", "landwasser")
                    .any { lower.contains(it) } &&
                    !lower.contains("ticket") && !lower.contains("sign") && !lower.contains("map") && !lower.contains("interior")

            "wiki_cars" ->
                listOf("ferrari", "porsche", "lamborghini", "ducati", "bugatti", "mclaren", "aston martin")
                    .any { lower.contains(it) } &&
                    !lower.contains("museum") && !lower.contains("education") && !lower.contains("interior") &&
                    !lower.contains("wheel") && !lower.contains("badge") && !lower.contains("driver")

            "wiki_mountains" ->
                listOf("matterhorn", "dolomites", "mont blanc", "eiger", "jungfrau", "tre cime", "rainier", "patagonia", "banff", "alps")
                    .any { lower.contains(it) } &&
                    !lower.contains("bernina") && !lower.contains("sewing") && !lower.contains("train") && !lower.contains("hotel")

            "wiki_waterfalls" ->
                listOf("waterfall", "wasserfall", "cascada", "dettifoss", "skógafoss", "skogafoss", "seljalandsfoss", "iguazu", "plitvice", "falls")
                    .any { lower.contains(it) } &&
                    !lower.contains("hotel") && !lower.contains("street") && !lower.contains("winery")

            "nasa_space" ->
                listOf("nebula", "galaxy", "supernova", "pillars of creation", "andromeda", "orion", "carina", "helix", "crab", "whirlpool", "sombrero")
                    .any { lower.contains(it) } &&
                    !combined.contains("telescope") && !combined.contains("observatory") && !combined.contains("astronaut") && !lower.contains("artist")

            "nasa_earth" ->
                listOf("glacier", "volcano", "geyser", "fjord", "perito moreno", "vatnajökull", "vatnajokull", "iceberg")
                    .any { lower.contains(it) } &&
                    !lower.contains("ford") && !lower.contains("horse") && !lower.contains("car")

            "wiki_maps" ->
                listOf("map", "orbis", "theatrum", "atlas", "world", "ortelius", "mercator", "piri reis", "blaeu")
                    .any { lower.contains(it) } &&
                    !lower.contains("statue") && !lower.contains("bust")

            "wiki_animals" ->
                listOf("panthera", "lion", "tiger", "tigris", "loxodonta", "elephant", "eagle", "leopard", "cheetah", "acinonyx", "bear", "ursus", "giraffe", "giraffa")
                    .any { lower.contains(it) } &&
                    !combined.contains("tank") && !combined.contains("leopard 2") && !combined.contains("leopard 1") &&
                    !lower.contains("river") && !lower.contains("danaus") && !lower.contains("agama") && !lower.contains("cage") && !lower.contains("zoo sign")

            "wiki_forests" ->
                listOf("redwood", "beech", "waldweg", "forest", "herbstwald", "birch", "pine")
                    .any { lower.contains(it) } &&
                    !lower.contains("colchicum") && !lower.contains("wegweiser") && !lower.contains("water tower") && !lower.contains("hills")

            "wiki_aurora" ->
                listOf("aurora", "polarlicht", "northern lights", "milky way")
                    .any { lower.contains(it) } &&
                    !lower.contains("cruiser") && !lower.contains("croiseur") && !lower.contains("apartment") &&
                    !lower.contains("hotel") && !lower.contains("mühle") && !lower.contains("brücke") && !lower.contains("colorado")

            "wiki_flowers" ->
                listOf("tulip", "sunflower", "water lily", "rose", "lavender", "cherry blossom", "keukenhof", "flower")
                    .any { lower.contains(it) } &&
                    !lower.contains("nissan") && !lower.contains("van gogh") && !lower.contains("painting")

            "wiki_japan" ->
                listOf("fuji", "kinkaku", "fushimi inari", "himeji", "itsukushima", "arashiyama", "chureito", "sensoji", "pagoda")
                    .any { lower.contains(it) } &&
                    !lower.contains("train") && !lower.contains("station") && !lower.contains("sign")

            "wiki_deserts" ->
                listOf("monument valley", "dune", "wadi rum", "erg chebbi", "sahara", "namib", "grand canyon", "antelope canyon", "desert")
                    .any { lower.contains(it) } &&
                    !lower.contains("alma") && !lower.contains("telescope") && !lower.contains("lionnes") && !lower.contains("louvre") && !lower.contains("saharatech")

            "kids_animals_cute" ->
                listOf("puppy", "kitten", "koala", "panda", "bunny", "rabbit", "hedgehog", "otter", "duckling")
                    .any { lower.contains(it) } && !lower.contains("dead") && !lower.contains("meat")

            "kids_dinos_ocean" ->
                listOf("dolphin", "turtle", "clownfish", "penguin", "starfish", "coral", "whale", "seahorse")
                    .any { lower.contains(it) } && !lower.contains("museum") && !lower.contains("tank")

            "kids_space_trains" ->
                listOf("balloon", "fire engine", "space shuttle", "shuttle", "rocket", "train", "locomotive", "ferris")
                    .any { lower.contains(it) } && !lower.contains("accident") && !lower.contains("crash")

            "kids_nature_butterflies" ->
                listOf("butterfly", "rainbow", "ladybird", "ladybug", "dragonfly", "papilio")
                    .any { lower.contains(it) } && !lower.contains("pinned") && !lower.contains("collection")

            "kids_castles_fairy" ->
                listOf("carousel", "merry-go-round", "windmill", "kinderdijk", "fairytale", "mill")
                    .any { lower.contains(it) } && !lower.contains("neuschwanstein") && !lower.contains("ruin")

            else -> true
        }
    }

    private fun isGoodPuzzleTitle(title: String, collectionId: String? = null, desc: String = ""): Boolean =
        isTitleAllowedForCollection(title, collectionId, desc)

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
            if (!isGoodPuzzleTitle(cleanTitle, collectionId, metaDesc)) continue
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
        return deduplicatePaintings(
            items.sortedBy { (it.title.hashCode() * 31) xor it.id.hashCode() },
            collectionId = collectionId,
            maxPerSubjectStem = 2,
            enforceGlobalOwnership = false
        )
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
