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
    MuseumCollection("nasa_space", "Espacio y Universo 4K", "NASA · 16:9", "nebula galaxy planet cosmos", isProOnly = false),
    MuseumCollection("nasa_earth", "Planeta Tierra HD", "NASA · 16:9", "earth astronaut orbit horizon", isProOnly = false),
    MuseumCollection("wiki_landscapes", "Paisajes del Mundo", "Panorámica 16:9", "filetype:bitmap landscape mountains sunset lake", isProOnly = false),
    MuseumCollection("wiki_cities", "Ciudades y Monumentos", "Panorámica 16:9", "filetype:bitmap skyline panorama city architecture", isProOnly = false),
    MuseumCollection("wiki_skyscrapers", "Rascacielos y Puentes", "Panorámica 16:9", "filetype:bitmap skyscraper skyline bridge night", isProOnly = false),
    MuseumCollection("wiki_beaches", "Playas e Islas", "Panorámica 16:9", "filetype:bitmap tropical island beach turquoise lagoon", isProOnly = false),
    MuseumCollection("wiki_ships", "Barcos y Veleros", "Panorámica 16:9", "filetype:bitmap sailing ship boat harbor sea", isProOnly = false),
    MuseumCollection("wiki_cars", "Coches y Motos", "Motor 16:9", "filetype:bitmap sports car motorcycle classic racing", isProOnly = false),
    MuseumCollection("wiki_mountains", "Montañas, Valles y Países", "Panorámica 16:9", "filetype:bitmap mountain valley alps landscape panorama", isProOnly = false),
    MuseumCollection("wiki_maps", "Mapas del Mundo", "Cartografía", "filetype:bitmap world map vintage atlas geography", isProOnly = false),
    MuseumCollection("wiki_comics", "Cómics Clásicos", "Dominio Público", "filetype:bitmap comic book cover vintage golden age", isProOnly = false),
    MuseumCollection("wiki_animals", "Fauna Salvaje HD", "Naturaleza 16:9", "filetype:bitmap wildlife animal nature", isProOnly = true),
    MuseumCollection("wiki_ocean", "Océanos y Costas", "Panorámica 16:9", "filetype:bitmap ocean coast sunset waves", isProOnly = true),
    MuseumCollection("wiki_forests", "Bosques y Otoño", "Panorámica 16:9", "filetype:bitmap forest autumn trees mist", isProOnly = true),
    MuseumCollection("wiki_aurora", "Auroras y Cielos", "Panorámica 16:9", "filetype:bitmap aurora borealis milky way night sky", isProOnly = true),
    MuseumCollection("wiki_castles", "Castillos y Palacios", "Historia 16:9", "filetype:bitmap castle palace historic landscape", isProOnly = true),
    MuseumCollection("wiki_flowers", "Flores y Jardines", "Color 16:9", "filetype:bitmap flowers garden botanical colorful", isProOnly = true),
    MuseumCollection("wiki_art", "Pinturas Clásicas", "Arte 16:9", "filetype:bitmap landscape oil painting classic", isProOnly = true),
    MuseumCollection("wiki_japan", "Japón y Oriente", "Panorámica 16:9", "filetype:bitmap japan temple mount fuji sakura", isProOnly = true),
    MuseumCollection("wiki_vehicles", "Trenes, Barcos y Aviones", "Vintage 16:9", "filetype:bitmap vintage train sailing ship aircraft", isProOnly = true),
    MuseumCollection("wiki_fantasy", "Ilustraciones y Mapas", "Retro · Sin copyright", "filetype:bitmap vintage illustration map poster", isProOnly = true),
    MuseumCollection("wiki_deserts", "Desiertos y Cañones", "Panorámica 16:9", "filetype:bitmap desert canyon dunes sunset", isProOnly = true)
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
    DifficultyLevel("1000", "1000 piezas", 25, 40, "Museo · PC / Tablet", isProOnly = true)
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
        id = "walnut",
        name = "Madera de Nogal",
        backgroundColor = Color(0xFF2B1E16),
        boardSurfaceColor = Color(0xFF3B2A1F),
        frameColor = Color(0xFF8C6239),
        gridLineColor = Color(0x33D7B899),
        isDark = true
    ),
    BoardTheme(
        id = "felt",
        name = "Tapete Clásico",
        backgroundColor = Color(0xFF143627),
        boardSurfaceColor = Color(0xFF1B4734),
        frameColor = Color(0xFFA67C52),
        gridLineColor = Color(0x3399D5B8),
        isDark = true
    ),
    BoardTheme(
        id = "gallery",
        name = "Galería Oscura",
        backgroundColor = Color(0xFF121318),
        boardSurfaceColor = Color(0xFF1C1E26),
        frameColor = Color(0xFF4A4E5A),
        gridLineColor = Color(0x28FFFFFF),
        isDark = true
    ),
    BoardTheme(
        id = "canvas",
        name = "Lienzo Crema",
        backgroundColor = Color(0xFFEAE3D5),
        boardSurfaceColor = Color(0xFFF6F2EA),
        frameColor = Color(0xFFB39B7D),
        gridLineColor = Color(0x285A4B3C),
        isDark = false,
        isProOnly = true
    ),
    BoardTheme(
        id = "midnight",
        name = "Azul Noche",
        backgroundColor = Color(0xFF0E1729),
        boardSurfaceColor = Color(0xFF16233D),
        frameColor = Color(0xFF5D76A9),
        gridLineColor = Color(0x30A5C0F0),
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
    val boxIndex: Int = 0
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
