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
    val isProOnly: Boolean = false,
    val badge: String = "HD",
    val accentStart: Long = 0xFF0284C7,
    val accentEnd: Long = 0xFF0D9488
)

val WorldCollections = listOf(
    MuseumCollection("monuments_iconic", "Monumentos Icónicos", "Torre Eiffel · Coliseo · Taj Mahal", "filetype:bitmap incategory:\"Quality images\" (\"Eiffel Tower\" OR Colosseum OR \"Taj Mahal\" OR Acropolis OR \"Big Ben\" OR \"Statue of Liberty\" OR \"Sagrada Familia\")", isProOnly = false, badge = "TOP", accentStart = 0xFF2563EB, accentEnd = 0xFF7C3AED),
    MuseumCollection("fountains_iconic", "Fuentes Monumentales", "Trevi · Versalles · Cibeles", "filetype:bitmap incategory:\"Quality images\" (\"Trevi Fountain\" OR Versailles OR Fontana) fountain", isProOnly = false, badge = "NEW", accentStart = 0xFF0284C7, accentEnd = 0xFF06B6D4),
    MuseumCollection("bridges_iconic", "Puentes Famosos", "Golden Gate · Tower · Rialto", "filetype:bitmap incategory:\"Quality images\" (\"Golden Gate Bridge\" OR \"Tower Bridge\" OR \"Brooklyn Bridge\" OR \"Rialto Bridge\" OR \"Charles Bridge\")", isProOnly = false, badge = "TOP", accentStart = 0xFFEA580C, accentEnd = 0xFFDC2626),
    MuseumCollection("wonders_plazas", "Maravillas y Plazas", "Machu Picchu · Venecia · Petra", "filetype:bitmap incategory:\"Quality images\" (\"Machu Picchu\" OR Santorini OR \"Grand Canal\" OR Petra OR \"Plaza Mayor\" OR \"Angkor Wat\")", isProOnly = false, badge = "HD", accentStart = 0xFF0D9488, accentEnd = 0xFF059669),
    MuseumCollection("castles_palaces", "Castillos y Palacios", "Alhambra · Neuschwanstein", "filetype:bitmap incategory:\"Quality images\" (Neuschwanstein OR Alhambra OR \"Mont-Saint-Michel\" OR castle OR palace)", isProOnly = false, badge = "HD", accentStart = 0xFF7C3AED, accentEnd = 0xFFDB2777),
    MuseumCollection("wiki_skyscrapers", "Rascacielos y Skylines", "Quality HD 16:9", "filetype:bitmap incategory:\"Quality images\" (skyscraper OR skyline)", isProOnly = false, badge = "HD", accentStart = 0xFF1D4ED8, accentEnd = 0xFF0EA5E9),
    MuseumCollection("wiki_beaches", "Playas e Islas", "Quality HD 16:9", "filetype:bitmap incategory:\"Quality images\" (beach OR lagoon OR coastline OR island)", isProOnly = false, badge = "HD", accentStart = 0xFF0891B2, accentEnd = 0xFF14B8A6),
    MuseumCollection("wiki_ships", "Barcos y Faros", "Quality HD 16:9", "filetype:bitmap incategory:\"Quality images\" (sailboat OR \"sailing ship\" OR yacht OR lighthouse)", isProOnly = false, badge = "HD", accentStart = 0xFF0369A1, accentEnd = 0xFF1E3A8A),
    MuseumCollection("wiki_cars", "Coches y Motos", "Quality HD 16:9", "filetype:bitmap incategory:\"Quality images\" (\"sports car\" OR Ferrari OR Porsche OR motorcycle)", isProOnly = false, badge = "HD", accentStart = 0xFFDC2626, accentEnd = 0xFF991B1B),
    MuseumCollection("wiki_mountains", "Montañas y Valles", "Quality HD 16:9", "filetype:bitmap incategory:\"Quality images\" (alps OR canyon OR waterfall OR valley)", isProOnly = false, badge = "HD", accentStart = 0xFF15803D, accentEnd = 0xFF0F766E),
    MuseumCollection("nasa_space", "Espacio y Nebulosas", "Hubble / Webb", "filetype:bitmap (Hubble OR \"James Webb\" OR ESO) (nebula OR galaxy)", isProOnly = false, badge = "4K", accentStart = 0xFF312E81, accentEnd = 0xFF6D28D9),
    MuseumCollection("nasa_earth", "Glaciares y Volcanes", "Quality HD 16:9", "filetype:bitmap incategory:\"Quality images\" (aurora OR glacier OR volcano OR fjord)", isProOnly = false, badge = "HD", accentStart = 0xFF0F766E, accentEnd = 0xFF2563EB),
    MuseumCollection("wiki_maps", "Mapas del Mundo", "Cartografía HD", "filetype:bitmap (\"world map\" OR \"atlas map\") vintage", isProOnly = false, badge = "RETRO", accentStart = 0xFFB45309, accentEnd = 0xFF78350F),
    MuseumCollection("wiki_comics", "Cómics Clásicos", "Dominio Público", "filetype:bitmap \"comic book\" cover vintage", isProOnly = false, badge = "RETRO", accentStart = 0xFFE11D48, accentEnd = 0xFFF59E0B),
    MuseumCollection("wiki_animals", "Fauna Salvaje HD", "Quality HD 16:9", "filetype:bitmap incategory:\"Quality images\" (wildlife OR lion OR eagle OR tiger OR elephant)", isProOnly = true, badge = "PRO", accentStart = 0xFFD97706, accentEnd = 0xFF65A30D),
    MuseumCollection("wiki_forests", "Bosques y Otoño", "Quality HD 16:9", "filetype:bitmap incategory:\"Quality images\" (forest OR autumn OR woods)", isProOnly = true, badge = "PRO", accentStart = 0xFFB45309, accentEnd = 0xFF15803D),
    MuseumCollection("wiki_aurora", "Auroras y Cielos", "Quality HD 16:9", "filetype:bitmap incategory:\"Quality images\" (aurora OR \"milky way\" OR \"northern lights\")", isProOnly = true, badge = "PRO", accentStart = 0xFF059669, accentEnd = 0xFF4338CA),
    MuseumCollection("wiki_flowers", "Flores y Jardines", "Quality HD 16:9", "filetype:bitmap incategory:\"Quality images\" (flower OR garden OR tulip OR rose)", isProOnly = true, badge = "PRO", accentStart = 0xFFDB2777, accentEnd = 0xFFF43F5E),
    MuseumCollection("wiki_japan", "Japón y Oriente", "Quality HD 16:9", "filetype:bitmap incategory:\"Quality images\" (Japan OR Tokyo OR Kyoto OR \"Mount Fuji\")", isProOnly = true, badge = "PRO", accentStart = 0xFFBE123C, accentEnd = 0xFF7C3AED),
    MuseumCollection("wiki_deserts", "Desiertos y Cañones", "Quality HD 16:9", "filetype:bitmap incategory:\"Quality images\" (desert OR dunes OR canyon)", isProOnly = true, badge = "PRO", accentStart = 0xFFD97706, accentEnd = 0xFFEA580C)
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

enum class CutStyle(
    val id: String,
    val label: String,
    val subtitle: String
) {
    CLASSIC("classic", "Clásico", "Corte tradicional uniforme"),
    ASYMMETRIC("asymmetric", "Vintage irregular", "Pestañas descentradas únicas"),
    EXPERT("expert", "Experto", "Sin guía ni cuadrícula");

    companion object {
        fun fromId(id: String?): CutStyle =
            entries.firstOrNull { it.id == id } ?: CLASSIC
    }
}
