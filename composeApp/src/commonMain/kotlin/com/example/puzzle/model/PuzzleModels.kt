package com.example.puzzle.model

import androidx.compose.ui.graphics.Color
import org.jetbrains.compose.resources.DrawableResource

data class Painting(
    val id: String,
    val title: String,
    val artist: String,
    val year: String,
    val museum: String,
    val style: String,
    val description: String,
    val story: String = "",
    val drawableRes: DrawableResource? = null,
    val thumbnailUrl: String? = null,
    val imageUrl: String? = null,
    val customImageId: String? = null,
    val isUnlockedByDefault: Boolean = true
)

data class MuseumCollection(
    val id: String,
    val name: String,
    val city: String,
    val searchQuery: String,
    val isProOnly: Boolean = false
)

val WorldCollections = listOf(
    MuseumCollection("nasa_space", "Espacio y Universo 4K", "Quality HD 16:9", "filetype:bitmap incategory:\"Featured pictures of astronomy\" nebula OR galaxy OR planet OR star", isProOnly = false),
    MuseumCollection("nasa_earth", "Planeta Tierra HD", "Quality HD 16:9", "filetype:bitmap incategory:\"Quality images\" earth OR aurora OR glacier OR volcano", isProOnly = false),
    MuseumCollection("wiki_landscapes", "Paisajes del Mundo", "Quality HD 16:9", "filetype:bitmap incategory:\"Quality images\" mountain OR sunset OR lake OR valley", isProOnly = false),
    MuseumCollection("wiki_cities", "Ciudades y Monumentos", "Quality HD 16:9", "filetype:bitmap incategory:\"Quality images\" skyline OR cityscape OR bridge", isProOnly = false),
    MuseumCollection("wiki_skyscrapers", "Rascacielos y Puentes", "Quality HD 16:9", "filetype:bitmap incategory:\"Quality images\" skyscraper OR skyline OR suspension bridge", isProOnly = false),
    MuseumCollection("wiki_beaches", "Playas e Islas", "Quality HD 16:9", "filetype:bitmap incategory:\"Quality images\" beach OR island OR lagoon", isProOnly = false),
    MuseumCollection("wiki_ships", "Barcos y Veleros", "Quality HD 16:9", "filetype:bitmap incategory:\"Quality images\" ship OR sailboat OR harbor", isProOnly = false),
    MuseumCollection("wiki_cars", "Coches y Motos", "Quality HD 16:9", "filetype:bitmap incategory:\"Quality images\" car OR motorcycle OR ferrari OR porsche", isProOnly = false),
    MuseumCollection("wiki_mountains", "Montañas, Valles y Países", "Quality HD 16:9", "filetype:bitmap incategory:\"Quality images\" alps OR canyon OR waterfall OR valley", isProOnly = false),
    MuseumCollection("wiki_maps", "Mapas del Mundo", "Cartografía HD", "filetype:bitmap world map vintage atlas", isProOnly = false),
    MuseumCollection("wiki_comics", "Cómics Clásicos", "Dominio Público", "filetype:bitmap comic book cover golden age", isProOnly = false),
    MuseumCollection("wiki_animals", "Fauna Salvaje HD", "Quality HD 16:9", "filetype:bitmap incategory:\"Quality images\" wildlife OR lion OR eagle OR tiger", isProOnly = true),
    MuseumCollection("wiki_ocean", "Océanos y Costas", "Quality HD 16:9", "filetype:bitmap incategory:\"Quality images\" ocean OR waves OR lighthouse OR coast", isProOnly = true),
    MuseumCollection("wiki_forests", "Bosques y Otoño", "Quality HD 16:9", "filetype:bitmap incategory:\"Quality images\" forest OR autumn OR trees", isProOnly = true),
    MuseumCollection("wiki_aurora", "Auroras y Cielos", "Quality HD 16:9", "filetype:bitmap incategory:\"Quality images\" aurora OR milky way OR night sky", isProOnly = true),
    MuseumCollection("wiki_castles", "Castillos y Palacios", "Quality HD 16:9", "filetype:bitmap incategory:\"Quality images\" castle OR palace", isProOnly = true),
    MuseumCollection("wiki_flowers", "Flores y Jardines", "Quality HD 16:9", "filetype:bitmap incategory:\"Quality images\" flower OR garden OR tulip", isProOnly = true),
    MuseumCollection("wiki_japan", "Japón y Oriente", "Quality HD 16:9", "filetype:bitmap incategory:\"Quality images\" japan OR tokyo OR kyoto", isProOnly = true),
    MuseumCollection("wiki_deserts", "Desiertos y Cañones", "Quality HD 16:9", "filetype:bitmap incategory:\"Quality images\" desert OR dunes OR canyon", isProOnly = true)
)

val WorldMuseums = WorldCollections

data class DifficultyLevel(
    val id: String,
    val label: String,
    val rows: Int,
    val cols: Int,
    val recommendedFor: String,
    val isProOnly: Boolean = false
) {
    val totalPieces: Int get() = rows * cols
}

val DefaultDifficulties = listOf(
    DifficultyLevel("4", "4 piezas", 2, 2, "Móvil · Rápido", isProOnly = false),
    DifficultyLevel("9", "9 piezas", 3, 3, "Móvil · Fácil", isProOnly = false),
    DifficultyLevel("16", "16 piezas", 4, 4, "Móvil · Casual", isProOnly = false),
    DifficultyLevel("25", "25 piezas", 5, 5, "Móvil · Normal", isProOnly = false),
    DifficultyLevel("36", "36 piezas", 6, 6, "Móvil / Tablet", isProOnly = false),
    DifficultyLevel("64", "64 piezas", 8, 8, "Móvil / Tablet", isProOnly = false),
    DifficultyLevel("100", "100 piezas", 10, 10, "Tablet / PC", isProOnly = true),
    DifficultyLevel("144", "144 piezas", 12, 12, "Tablet / PC", isProOnly = true),
    DifficultyLevel("256", "256 piezas", 16, 16, "Tablet / PC", isProOnly = true),
    DifficultyLevel("400", "400 piezas", 20, 20, "PC / Tablet", isProOnly = true),
    DifficultyLevel("625", "625 piezas", 25, 25, "PC / Tablet", isProOnly = true),
    DifficultyLevel("1000", "1000 piezas", 25, 40, "Ultra · PC / Tablet", isProOnly = true)
)

data class BoardTheme(
    val id: String,
    val name: String,
    val backgroundColor: Color,
    val boardSurfaceColor: Color,
    val frameColor: Color,
    val gridLineColor: Color,
    val isDark: Boolean,
    val isProOnly: Boolean = false
)

val DefaultBoardThemes = listOf(
    BoardTheme(
        id = "studio_light",
        name = "Luz Moderna",
        backgroundColor = Color(0xFFE8EEF6),
        boardSurfaceColor = Color(0xFFF8FAFD),
        frameColor = Color(0xFFCBD5E1),
        gridLineColor = Color(0x30475569),
        isDark = false
    ),
    BoardTheme(
        id = "warm_sand",
        name = "Arena Luminosa",
        backgroundColor = Color(0xFFEEECE6),
        boardSurfaceColor = Color(0xFFFAF9F5),
        frameColor = Color(0xFFD6CEC0),
        gridLineColor = Color(0x2E57534E),
        isDark = false
    ),
    BoardTheme(
        id = "sky_breeze",
        name = "Cielo Claro",
        backgroundColor = Color(0xFFE0F0FA),
        boardSurfaceColor = Color(0xFFF2F9FF),
        frameColor = Color(0xFF93C5FD),
        gridLineColor = Color(0x2E0369A1),
        isDark = false
    ),
    BoardTheme(
        id = "midnight_slate",
        name = "Pizarra Nocturna",
        backgroundColor = Color(0xFF0B1220),
        boardSurfaceColor = Color(0xFF131D33),
        frameColor = Color(0xFF334155),
        gridLineColor = Color(0x2894A3B8),
        isDark = true,
        isProOnly = true
    ),
    BoardTheme(
        id = "emerald_glass",
        name = "Esmeralda Oscuro",
        backgroundColor = Color(0xFF0A1F1C),
        boardSurfaceColor = Color(0xFF102E29),
        frameColor = Color(0xFF10B981),
        gridLineColor = Color(0x2834D399),
        isDark = true,
        isProOnly = true
    )
)

data class PuzzlePiece(
    val id: Int,
    val row: Int,
    val col: Int,
    val topEdge: Int,
    val rightEdge: Int,
    val bottomEdge: Int,
    val leftEdge: Int,
    val packIndex: Int,
    val boardX: Float = 0f,
    val boardY: Float = 0f,
    val rotation: Int = 0,
    val isPlaced: Boolean = false,
    val inTray: Boolean = true,
    val boxIndex: Int = 0,
    val groupId: Int = id
) {
    val isEdgePiece: Boolean
        get() = topEdge == 0 || rightEdge == 0 || bottomEdge == 0 || leftEdge == 0
}

enum class TrayFilter {
    ALL,
    EDGES,
    PACK,
    BOX
}
