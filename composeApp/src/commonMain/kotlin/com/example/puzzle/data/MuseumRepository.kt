package com.example.puzzle.data

import androidx.compose.ui.graphics.ImageBitmap
import com.example.puzzle.model.MuseumCollection
import com.example.puzzle.model.Painting
import com.example.puzzle.network.httpGetImageBitmap
import com.example.puzzle.network.httpGetText

object MuseumRepository {
    private val searchCache = mutableMapOf<String, List<Painting>>()
    private val imageCache = mutableMapOf<String, ImageBitmap>()

    suspend fun loadCachedImage(url: String): ImageBitmap? {
        imageCache[url]?.let { return it }
        val loaded = httpGetImageBitmap(url) ?: return null
        if (imageCache.size > 48) {
            imageCache.clear()
        }
        imageCache[url] = loaded
        return loaded
    }

    suspend fun fetchMuseumPaintings(museum: MuseumCollection): List<Painting> {
        val cacheKey = "museum:${museum.id}"
        searchCache[cacheKey]?.let { return it }
        val results = queryWikimedia(
            rawSearch = museum.searchQuery,
            museumLabel = "${museum.name}, ${museum.city}"
        )
        if (results.isNotEmpty()) {
            searchCache[cacheKey] = results
        }
        return results
    }

    suspend fun searchPaintings(query: String): List<Painting> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        val cacheKey = "search:${trimmed.lowercase()}"
        searchCache[cacheKey]?.let { return it }
        val results = queryWikimedia(
            rawSearch = "filetype:bitmap painting $trimmed",
            museumLabel = "Wikimedia Commons"
        )
        if (results.isNotEmpty()) {
            searchCache[cacheKey] = results
        }
        return results
    }

    @Suppress("UNCHECKED_CAST")
    private suspend fun queryWikimedia(rawSearch: String, museumLabel: String): List<Painting> {
        val encoded = encodeUrlParam(rawSearch)
        val apiUrl = "https://commons.wikimedia.org/w/api.php" +
            "?action=query&generator=search&gsrsearch=$encoded" +
            "&gsrnamespace=6&gsrlimit=18&prop=imageinfo&iiprop=url|size|extmetadata" +
            "&iiextmetadatafilter=Artist|DateTimeOriginal|ImageDescription&iiextmetadatalanguage=es" +
            "&iiurlwidth=900&format=json&origin=*"

        val body = httpGetText(apiUrl) ?: return emptyList()
        val root = SimpleJson.parseObject(body) ?: return emptyList()
        val query = root["query"] as? Map<String, Any?> ?: return emptyList()
        val pages = query["pages"] as? Map<String, Any?> ?: return emptyList()

        val items = mutableListOf<Painting>()
        for ((pageId, rawPage) in pages) {
            val page = rawPage as? Map<String, Any?> ?: continue
            val rawTitle = page["title"] as? String ?: continue
            if (rawTitle.endsWith(".svg", ignoreCase = true) || rawTitle.endsWith(".tif", ignoreCase = true)) {
                continue
            }
            val infoList = page["imageinfo"] as? List<Any?> ?: continue
            val info = infoList.firstOrNull() as? Map<String, Any?> ?: continue

            val thumbUrl = info["thumburl"] as? String
            val fullUrl = info["url"] as? String
            val boardUrl = thumbUrl ?: fullUrl ?: continue

            val cleanTitle = cleanCommonsTitle(rawTitle)
            val extMeta = info["extmetadata"] as? Map<String, Any?>
            val metaArtist = extractMetaText(extMeta, "Artist")?.take(80) ?: "Colección de Museo"
            val metaYear = extractMetaText(extMeta, "DateTimeOriginal")?.take(32) ?: "Dominio público"
            val metaDesc = extractMetaText(extMeta, "ImageDescription")?.take(420)
                ?: "Obra obtenida de $museumLabel a través de Wikimedia Commons."
            items.add(
                Painting(
                    id = "wiki_$pageId",
                    title = cleanTitle,
                    artist = metaArtist,
                    year = metaYear,
                    museum = museumLabel,
                    style = "Obra de Museo",
                    description = metaDesc,
                    story = metaDesc,
                    drawableRes = null,
                    thumbnailUrl = thumbUrl ?: fullUrl,
                    imageUrl = boardUrl,
                    isUnlockedByDefault = true
                )
            )
        }
        return items.sortedBy { it.title }
    }

    @Suppress("UNCHECKED_CAST")
    private fun extractMetaText(extMeta: Map<String, Any?>?, key: String): String? {
        val entry = extMeta?.get(key) as? Map<String, Any?> ?: return null
        val raw = entry["value"] as? String ?: return null
        val stripped = raw
            .replace(Regex("<[^>]*>"), " ")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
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
