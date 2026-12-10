package com.example.puzzle.data

import androidx.compose.ui.graphics.ImageBitmap
import com.example.puzzle.model.MuseumCollection
import com.example.puzzle.model.Painting
import com.example.puzzle.network.httpGetImageBitmap
import com.example.puzzle.network.httpGetText
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

object MuseumRepository {
    private val searchCache = mutableMapOf<String, List<Painting>>()
    private val imageCache = mutableMapOf<String, ImageBitmap>()
    private val imageDownloadSemaphore = Semaphore(8)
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

    suspend fun loadCachedImage(url: String): ImageBitmap? {
        val cleanUrl = canonicalMediaUrl(url)
        imageCache[cleanUrl]?.let { return it }
        imageCache[url]?.let { return it }

        val first = imageDownloadSemaphore.withPermit {
            imageCache[cleanUrl]?.let { return@withPermit it }
            httpGetImageBitmap(cleanUrl) ?: if (cleanUrl != url) httpGetImageBitmap(url) else null
        }
        val loaded = if (first != null) {
            first
        } else {
            delay(250)
            imageDownloadSemaphore.withPermit {
                httpGetImageBitmap(cleanUrl) ?: if (cleanUrl != url) httpGetImageBitmap(url) else null
            }
        } ?: return null

        if (imageCache.size > 240) {
            imageCache.keys.take(50).forEach { imageCache.remove(it) }
        }
        imageCache[cleanUrl] = loaded
        return loaded
    }

    // Optional API key for Pixabay (https://pixabay.com/api/docs/) to add extra 16:9 stock photos
    var pixabayApiKey: String = ""

    suspend fun fetchMuseumPaintings(museum: MuseumCollection, page: Int = 1): List<Painting> {
        val cacheKey = "museum:${museum.id}:p$page"
        searchCache[cacheKey]?.let { return it }
        val offset = (page - 1).coerceAtLeast(0) * 50
        val results = when (museum.id) {
            "wiki_maps" -> queryWikimedia(
                rawSearch = museum.searchQuery,
                museumLabel = museum.name,
                collectionId = museum.id,
                onlyLandscape = false,
                offset = offset
            )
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
            "paisaje", "paisaje 16:9", "paisajes" -> "intitle:/(landscape|mountain|valley|waterfall|fjord)/i -bird -moth" to false
            "rascacielos" -> "intitle:/(skyline|skyscraper|Burj_Khalifa|Manhattan)/i -bird -moth" to false
            "playas", "playa" -> "intitle:/(beach|playa|strand|lagoon)/i -Chlosyne -moth -butterfly -insect" to false
            "islas", "isla" -> "intitle:/(island|archipelago|lagoon)/i -moth -bird -insect" to false
            "barcos", "barco", "faros", "faro" -> "intitle:/(lighthouse|faro|sailboat|Schooner|Frigate)/i -Championships -tennis -submarine" to false
            "coches", "coche", "motos", "moto" -> "intitle:/(Ferrari|Porsche|Lamborghini|Ducati|Bugatti|Mustang|sports_car)/i -corvette -ship -building" to false
            "montañas", "montaña", "montana", "valles", "valle" -> "intitle:/(Matterhorn|Dolomites|waterfall|Alps|Mont_Blanc)/i -hummingbird -moth -beetle" to false
            "mapas", "mapa" -> "incategory:Old_maps_of_the_world intitle:/(world_map|mappa|orbis|theatrum)/i -chart -nobel" to true
            "atardecer" -> "intitle:/(sunset|sunrise|sonnenuntergang)/i -moth -bird" to false
            "bosques", "bosque" -> "intitle:/(redwood|woodland|Waldweg|autumn|beech_forest)/i -chimpanzee -flycatcher -cuckoo -bird -moth" to false
            "océano", "oceano" -> "intitle:/(ocean|lighthouse|faro|coastline)/i -moth -bird" to false
            "auroras", "aurora" -> "intitle:/(Northern_lights|Aurora_borealis|Milky_Way)/i -bird -moth" to false
            "animales" -> "intitle:/(lion|tiger|bald_eagle|elephant|leopard|cheetah|bear|fox)/i -lionfish -moth -snail" to false
            "castillos", "castillo" -> "intitle:/(Neuschwanstein|Alhambra|Mont-Saint-Michel|Château|Schloss|Castle)/i -moth -bird" to false
            "monumento", "monumentos", "iconos", "icónicos" -> "intitle:/(Eiffel_Tower|Tour_Eiffel|Eiffelturm|Colosseo|Colosseum|Taj_Mahal|Parthenon|Sagrada_Familia)/i -moth -bird" to false
            "fuente", "fuentes" -> "intitle:/(Trevi_fountain|Fontana|Springbrunnen|Neptunbrunnen|fountain)/i -pen -writing -bird -fungus" to false
            "puente", "puentes" -> "intitle:/(Golden_Gate_Bridge|Tower_Bridge|Brooklyn_Bridge|Rialto_Bridge|bridge|puente|brücke)/i -ponticus -moth -bird" to false
            "plaza", "plazas", "maravilla", "maravillas" -> "intitle:/(Machu_Picchu|Santorini|Petra|Grand_Canal|Plaza_Mayor|Venezia|Venice)/i -macaque -monkey -bird" to false
            "catedral", "catedrales" -> "intitle:/(cathedral|Sagrada_Familia|basilica|dom|catedral)/i -moth -bird" to false
            "torre", "torres" -> "intitle:/(Eiffel_Tower|Tour_Eiffel|Tokyo_Tower|Big_Ben)/i -bird -moth" to false
            "flores", "flor" -> "intitle:/(tulip|sunflower|sakura|water_lily|rose_garden)/i -moth -bee -fly -butterfly" to false
            "parís", "paris" -> "intitle:/(Paris|Eiffel|Louvre|Seine)/i -bird -moth" to false
            "tokio" -> "intitle:/(Tokyo|Kyoto|Mount_Fuji|Himeji)/i -bird" to false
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
        "leporicypraea", "ponticus", "sprinkler"
    )

    private val nonAnimalBanKeywords = listOf(
        "macaque", "monkey", "chimpanzee", "gorilla", "hummingbird", "flycatcher",
        "cuckoo", "sparrow", "pigeon", "duck", "gull", "eagle", "moth", "butterfly",
        "beetle", "insect", "spider", "mushroom", "fungus", "porling", "ganoderma",
        "snail", "shell", "lionfish", "nebularia", "nebularis", "lacinia", "chlosyne"
    )

    private fun isGoodPuzzleTitle(title: String, collectionId: String? = null): Boolean {
        val lower = title.lowercase()
        if (junkKeywords.any { lower.contains(it) }) return false
        if (lower.startsWith("img ") || lower.startsWith("dsc ") || lower.startsWith("dscn")) return false
        if (collectionId != "wiki_animals" && nonAnimalBanKeywords.any { lower.contains(it) }) {
            return false
        }
        return when (collectionId) {
            "fountains_iconic" -> listOf("fountain", "fontana", "fontaine", "brunnen", "fuente").any { lower.contains(it) }
            "bridges_iconic" -> listOf("bridge", "puente", "brücke", "ponte", "pont ").any { lower.contains(it) }
            "wiki_cars" -> !lower.contains("corvette") && !lower.contains("museum") && !lower.contains("education")
            "wiki_ships" -> !lower.contains("submarine") && !lower.contains("tennis")
            "wiki_maps" -> listOf("map", "mappa", "orbis", "theatrum", "atlas", "carta").any { lower.contains(it) } &&
                !lower.contains("czechoslovak") && !lower.contains("nobel") && !lower.contains("school")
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

            val w = (info["width"] as? Number)?.toDouble() ?: 0.0
            val h = (info["height"] as? Number)?.toDouble() ?: 0.0
            if (w < 1000.0 || h < 600.0) continue
            if (onlyLandscape) {
                val ratio = w / h
                if (ratio < 1.25 || ratio > 2.35) continue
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
