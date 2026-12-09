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

val WorldMuseums = listOf(
    MuseumCollection("nasa_space", "NASA Universo 4K (16:9)", "Espacio · Dominio Público", "nebula galaxy earth", isProOnly = false),
    MuseumCollection("wiki_landscapes", "Paisajes Panorámicos HD (16:9)", "Wikimedia Commons", "filetype:bitmap landscape mountains sunset lake", isProOnly = false),
    MuseumCollection("wiki_cities", "Ciudades y Monumentos (16:9)", "Wikimedia Commons", "filetype:bitmap skyline panorama city architecture", isProOnly = false),
    MuseumCollection("wiki_animals", "Fauna Salvaje HD (16:9)", "Wikimedia Commons", "filetype:bitmap wildlife animal nature", isProOnly = true),
    MuseumCollection("wiki_ocean", "Océanos y Costas (16:9)", "Wikimedia Commons", "filetype:bitmap ocean coast sunset waves", isProOnly = true),
    MuseumCollection("wiki_comics", "Cómics Clásicos (Sin Copyright)", "Dominio Público", "filetype:bitmap comic book cover vintage golden age", isProOnly = false),
    MuseumCollection("prado", "Museo del Prado", "Madrid", "filetype:bitmap painting Museo del Prado", isProOnly = false),
    MuseumCollection("louvre", "Museo del Louvre", "París", "filetype:bitmap painting Louvre", isProOnly = false),
    MuseumCollection("artic", "Art Institute of Chicago", "Chicago", "painting", isProOnly = true),
    MuseumCollection("cleveland", "Cleveland Museum of Art", "Cleveland", "painting", isProOnly = true),
    MuseumCollection("orsay", "Museo de Orsay", "París", "filetype:bitmap painting Musée d'Orsay", isProOnly = true),
    MuseumCollection("rijksmuseum", "Rijksmuseum", "Ámsterdam", "filetype:bitmap painting Rijksmuseum", isProOnly = true),
    MuseumCollection("uffizi", "Galería Uffizi", "Florencia", "filetype:bitmap painting Uffizi", isProOnly = true),
    MuseumCollection("national_gallery", "National Gallery", "Londres", "filetype:bitmap painting National Gallery London", isProOnly = true),
    MuseumCollection("van_gogh", "Museo Van Gogh", "Ámsterdam", "filetype:bitmap Van Gogh Museum painting", isProOnly = true),
    MuseumCollection("met", "Metropolitan Museum (The Met)", "Nueva York", "filetype:bitmap painting Metropolitan Museum of Art", isProOnly = true),
    MuseumCollection("thyssen", "Museo Thyssen-Bornemisza", "Madrid", "filetype:bitmap painting Thyssen-Bornemisza", isProOnly = true),
    MuseumCollection("vatican", "Museos Vaticanos", "Roma", "filetype:bitmap painting Vatican Museums", isProOnly = true),
    MuseumCollection("belvedere", "Galería Belvedere", "Viena", "filetype:bitmap painting Belvedere Vienna", isProOnly = true),
    MuseumCollection("reina_sofia", "Museo Reina Sofía", "Madrid", "filetype:bitmap painting Reina Sofia Madrid", isProOnly = true)
)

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
