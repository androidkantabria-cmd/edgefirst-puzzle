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
    val accentEnd: Long = 0xFF0D9488,
    val previewUrl: String? = null
)

val WorldCollections = listOf(
    MuseumCollection(
        id = "monuments_iconic",
        name = "Monumentos Icónicos",
        city = "Torre Eiffel · Coliseo · Taj Mahal",
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(Eiffel_Tower|Tour_Eiffel|Eiffelturm|Colosseo|Colosseum|Taj_Mahal|Parthenon|Sagrada_Familia|Statue_of_Liberty)/i -moth -bird -fly -insect",
        isProOnly = false,
        badge = "TOP",
        accentStart = 0xFF2563EB,
        accentEnd = 0xFF7C3AED,
        previewUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/a/ab/Colosseo_di_Roma_panoramic.jpg/330px-Colosseo_di_Roma_panoramic.jpg"
    ),
    MuseumCollection(
        id = "fountains_iconic",
        name = "Fuentes Monumentales",
        city = "Trevi · Neptuno · Palacios",
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(Trevi_fountain|Fontana|Springbrunnen|Neptunbrunnen|fountain)/i -pen -writing -bird -fungus -sprinkler",
        isProOnly = false,
        badge = "TOP",
        accentStart = 0xFF0284C7,
        accentEnd = 0xFF06B6D4,
        previewUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/5/56/Water_fountain_near_the_art_museum_in_Milwaukee%2C_Wisconsin_6178.jpg/330px-Water_fountain_near_the_art_museum_in_Milwaukee%2C_Wisconsin_6178.jpg"
    ),
    MuseumCollection(
        id = "bridges_iconic",
        name = "Puentes Famosos",
        city = "Golden Gate · Tower · Toledo",
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(Golden_Gate_Bridge|Tower_Bridge|Brooklyn_Bridge|Rialto_Bridge|Charles_Bridge|bridge|puente|brücke)/i -ponticus -moth -bird -beetle -spider",
        isProOnly = false,
        badge = "TOP",
        accentStart = 0xFFEA580C,
        accentEnd = 0xFFDC2626,
        previewUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/d/d4/Puente_de_San_Mart%C3%ADn._Toledo%2C_Spain.jpg/330px-Puente_de_San_Mart%C3%ADn._Toledo%2C_Spain.jpg"
    ),
    MuseumCollection(
        id = "wonders_plazas",
        name = "Maravillas y Plazas",
        city = "Santorini · Petra · Venecia",
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(Machu_Picchu|Santorini|Petra|Grand_Canal|Plaza_Mayor|Venezia|Venice|Angkor)/i -macaque -monkey -bird -lizard",
        isProOnly = false,
        badge = "HD",
        accentStart = 0xFF0D9488,
        accentEnd = 0xFF059669,
        previewUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/2/27/1000_Three_domes_of_Oia_in_Santorini_Photo_by_Giles_Laurent.jpg/330px-1000_Three_domes_of_Oia_in_Santorini_Photo_by_Giles_Laurent.jpg"
    ),
    MuseumCollection(
        id = "castles_palaces",
        name = "Castillos y Palacios",
        city = "Neuschwanstein · Alhambra",
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(Neuschwanstein|Alhambra|Mont-Saint-Michel|Château|Schloss|Castle)/i -Japan -Himeji -moth -bird",
        isProOnly = false,
        badge = "HD",
        accentStart = 0xFF7C3AED,
        accentEnd = 0xFFDB2777,
        previewUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/a/a3/Neuschwanstein_Castle_2024.jpg/330px-Neuschwanstein_Castle_2024.jpg"
    ),
    MuseumCollection(
        id = "wiki_skyscrapers",
        name = "Rascacielos y Skylines",
        city = "Skylines HD 16:9",
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(skyline|skyscraper|Burj_Khalifa|Manhattan)/i -bird -insect -moth",
        isProOnly = false,
        badge = "HD",
        accentStart = 0xFF1D4ED8,
        accentEnd = 0xFF0EA5E9,
        previewUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/1/18/Hong_Kong_Night_Skyline.jpg/330px-Hong_Kong_Night_Skyline.jpg"
    ),
    MuseumCollection(
        id = "wiki_beaches",
        name = "Playas e Islas",
        city = "Costas y Lagunas HD",
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(beach|playa|strand|lagoon)/i -Chlosyne -moth -butterfly -insect -beetle",
        isProOnly = false,
        badge = "HD",
        accentStart = 0xFF0891B2,
        accentEnd = 0xFF14B8A6,
        previewUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/2/22/Diamonds_Thudufushi_Beach_and_Water_Villas%2C_May_2017_-09.jpg/330px-Diamonds_Thudufushi_Beach_and_Water_Villas%2C_May_2017_-09.jpg"
    ),
    MuseumCollection(
        id = "wiki_ships",
        name = "Barcos y Faros",
        city = "Veleros y Faros HD",
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(lighthouse|faro|leuchtturm|sailboat|Schooner|Frigate)/i -Championships -table -tennis -submarine",
        isProOnly = false,
        badge = "HD",
        accentStart = 0xFF0369A1,
        accentEnd = 0xFF1E3A8A,
        previewUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/9/91/Landsort_lighthouse_2012b.jpg/330px-Landsort_lighthouse_2012b.jpg"
    ),
    MuseumCollection(
        id = "wiki_cars",
        name = "Coches y Motos",
        city = "Motor Deportivo HD",
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(Ferrari|Porsche|Lamborghini|Ducati|Bugatti|Mustang|Porsche_911|sports_car)/i -corvette -ship -museum -building",
        isProOnly = false,
        badge = "HD",
        accentStart = 0xFFDC2626,
        accentEnd = 0xFF991B1B,
        previewUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/c/cd/Bugatti_Veyron_16.4_%E2%80%93_Frontansicht_%282%29%2C_5._April_2012%2C_D%C3%BCsseldorf.jpg/330px-Bugatti_Veyron_16.4_%E2%80%93_Frontansicht_%282%29%2C_5._April_2012%2C_D%C3%BCsseldorf.jpg"
    ),
    MuseumCollection(
        id = "wiki_mountains",
        name = "Montañas y Valles",
        city = "Cumbres y Cascadas",
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(Matterhorn|Dolomites|waterfall|Alps|Mont_Blanc)/i -hummingbird -moth -butterfly -beetle",
        isProOnly = false,
        badge = "HD",
        accentStart = 0xFF15803D,
        accentEnd = 0xFF0F766E,
        previewUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/a/a7/Brenta_Dolomites%2C_view_from_Ritorto_lodge_02.jpg/330px-Brenta_Dolomites%2C_view_from_Ritorto_lodge_02.jpg"
    ),
    MuseumCollection(
        id = "nasa_space",
        name = "Espacio y Nebulosas",
        city = "Hubble · Webb · Galaxias",
        searchQuery = "filetype:bitmap \"Orion Nebula\" OR \"Carina Nebula\" OR \"Andromeda Galaxy\" OR \"Crab Nebula\" OR \"Helix Nebula\"",
        isProOnly = false,
        badge = "4K",
        accentStart = 0xFF312E81,
        accentEnd = 0xFF6D28D9,
        previewUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/e/ea/Carina_Nebula.jpg/330px-Carina_Nebula.jpg"
    ),
    MuseumCollection(
        id = "nasa_earth",
        name = "Glaciares y Volcanes",
        city = "Naturaleza Extrema",
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(glacier|volcano|geyser|fjord)/i -hummingbird -bird -moth -beetle",
        isProOnly = false,
        badge = "HD",
        accentStart = 0xFF0F766E,
        accentEnd = 0xFF2563EB,
        previewUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/5/51/Yellowstone_National_Park_%28WY%2C_USA%29%2C_Old_Faithful_Geyser_--_2022_--_2599.jpg/330px-Yellowstone_National_Park_%28WY%2C_USA%29%2C_Old_Faithful_Geyser_--_2022_--_2599.jpg"
    ),
    MuseumCollection(
        id = "wiki_maps",
        name = "Mapas Históricos",
        city = "Cartografía Clásica",
        searchQuery = "filetype:bitmap incategory:Old_maps_of_the_world intitle:/(world_map|mappa|orbis|theatrum)/i -chart -nobel -distribution -linguistic",
        isProOnly = false,
        badge = "RETRO",
        accentStart = 0xFFB45309,
        accentEnd = 0xFF78350F,
        previewUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/0/05/Piri_Reis_-_Oval_World_Map_-_Google_Art_Project.jpg/330px-Piri_Reis_-_Oval_World_Map_-_Google_Art_Project.jpg"
    ),
    MuseumCollection(
        id = "wiki_animals",
        name = "Fauna Salvaje HD",
        city = "Naturaleza y Fauna",
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(lion|tiger|bald_eagle|elephant|leopard|cheetah|bear|fox)/i -lionfish -moth -snail",
        isProOnly = true,
        badge = "PRO",
        accentStart = 0xFFD97706,
        accentEnd = 0xFF65A30D,
        previewUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/5/50/Desert_elephant_%28Loxodonta_africana%29_spraying_sand.jpg/330px-Desert_elephant_%28Loxodonta_africana%29_spraying_sand.jpg"
    ),
    MuseumCollection(
        id = "wiki_forests",
        name = "Bosques y Otoño",
        city = "Hayedos y Senderos",
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(redwood|woodland|Waldweg|autumn|beech_forest)/i -chimpanzee -flycatcher -cuckoo -bird -moth -butterfly -beetle",
        isProOnly = true,
        badge = "PRO",
        accentStart = 0xFFB45309,
        accentEnd = 0xFF15803D,
        previewUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/e/ef/D%C3%BClmen%2C_B%C3%B6rnste%2C_Waldweg_--_2015_--_4649.jpg/330px-D%C3%BClmen%2C_B%C3%B6rnste%2C_Waldweg_--_2015_--_4649.jpg"
    ),
    MuseumCollection(
        id = "wiki_aurora",
        name = "Auroras y Cielos",
        city = "Islandia · Laponia",
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(Northern_lights|Aurora_borealis|Aurora|Milky_Way)/i -bird -insect -moth",
        isProOnly = true,
        badge = "PRO",
        accentStart = 0xFF059669,
        accentEnd = 0xFF4338CA,
        previewUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/9/99/039_Northern_lights_over_M%C3%BDvatn_%28Iceland%29_Photo_by_Giles_Laurent.jpg/330px-039_Northern_lights_over_M%C3%BDvatn_%28Iceland%29_Photo_by_Giles_Laurent.jpg"
    ),
    MuseumCollection(
        id = "wiki_flowers",
        name = "Flores y Jardines",
        city = "Jardines y Tulipanes",
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(tulip|sunflower|sakura|water_lily|rose_garden)/i -moth -bee -fly -butterfly",
        isProOnly = true,
        badge = "PRO",
        accentStart = 0xFFDB2777,
        accentEnd = 0xFFF43F5E,
        previewUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/b/b2/Triumph_Tulip_Tulipa_%27Prinses_Irene%27_Single_2859px.jpg/330px-Triumph_Tulip_Tulipa_%27Prinses_Irene%27_Single_2859px.jpg"
    ),
    MuseumCollection(
        id = "wiki_japan",
        name = "Japón y Oriente",
        city = "Tokio · Kioto · Himeji",
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(Tokyo|Kyoto|Mount_Fuji|Himeji|Shinkansen)/i -bird -moth",
        isProOnly = true,
        badge = "PRO",
        accentStart = 0xFFBE123C,
        accentEnd = 0xFF7C3AED,
        previewUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/6/65/Himeji_Castle%2C_November_2016_-02.jpg/330px-Himeji_Castle%2C_November_2016_-02.jpg"
    ),
    MuseumCollection(
        id = "wiki_deserts",
        name = "Desiertos y Cañones",
        city = "Sáhara · Monument Valley",
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(Sahara|Monument_Valley|sand_dunes|Atacama|Wadi_Rum)/i -bird -moth -lizard -snake",
        isProOnly = true,
        badge = "PRO",
        accentStart = 0xFFD97706,
        accentEnd = 0xFFEA580C,
        previewUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/6/60/Forrest_Gump_Point_Monument_Valley_November_2018_001.jpg/330px-Forrest_Gump_Point_Monument_Valley_November_2018_001.jpg"
    )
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
