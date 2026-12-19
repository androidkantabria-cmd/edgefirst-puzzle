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
        city = "Torre Eiffel · Coliseo · Partenón",
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(Eiffel_Tower|Tour_Eiffel|Eiffelturm|Colosseo|Colosseum|Taj_Mahal|Parthenon|Sagrada_Familia|Statue_of_Liberty|Arc_de_Triomphe|Brandenburg_Gate|Big_Ben)/i",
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
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(Trevi_Fountain|Fontana_di_Trevi|Fontana_dei|Springbrunnen|Neptunbrunnen|Fuente_de_Cibeles|Fountain_of_)/i",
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
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(Golden_Gate_Bridge|Tower_Bridge|Brooklyn_Bridge|Rialto_Bridge|Charles_Bridge|Ponte_Vecchio|Puente_de_|Suspension_bridge|Stone_bridge)/i",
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
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(Machu_Picchu|Santorini|Oia_Santorini|Al-Khazneh|Petra_Jordan|Grand_Canal|Plaza_Mayor|Piazza_San_Marco|Angkor_Wat|Chichen_Itza)/i",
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
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(Neuschwanstein|Alhambra|Mont-Saint-Michel|Château_de_|Schloss_|Hohenzollern|Alcázar|Eilean_Donan|Chambord|Chenonceau|Edinburgh_Castle|Windsor_Castle)/i",
        isProOnly = false,
        badge = "HD",
        accentStart = 0xFF7C3AED,
        accentEnd = 0xFFDB2777,
        previewUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/a/a3/Neuschwanstein_Castle_2024.jpg/330px-Neuschwanstein_Castle_2024.jpg"
    ),
    MuseumCollection(
        id = "wiki_cathedrals",
        name = "Catedrales y Basílicas",
        city = "Asís · Notre-Dame · Duomo",
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(Cathedral_of_|Catedral_de_|Notre-Dame_de_Paris|Duomo_di_|Basilica_di_|Westminster_Abbey|Cologne_Cathedral|St._Peter's_Basilica)/i",
        isProOnly = false,
        badge = "NEW",
        accentStart = 0xFF4338CA,
        accentEnd = 0xFF7C3AED,
        previewUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/5/52/Rear_NW_Basilica_Francesco_Assisi_Sep23_A7C_07913.jpg/330px-Rear_NW_Basilica_Francesco_Assisi_Sep23_A7C_07913.jpg"
    ),
    MuseumCollection(
        id = "wiki_skyscrapers",
        name = "Rascacielos y Skylines",
        city = "Hong Kong · Manhattan · Dubai",
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(skyline|skyscraper|Manhattan_skyline|Hong_Kong_Night|Burj_Khalifa|Chicago_skyline|Singapore_skyline|Dubai_Marina)/i",
        isProOnly = false,
        badge = "HD",
        accentStart = 0xFF1D4ED8,
        accentEnd = 0xFF0EA5E9,
        previewUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/1/18/Hong_Kong_Night_Skyline.jpg/330px-Hong_Kong_Night_Skyline.jpg"
    ),
    MuseumCollection(
        id = "wiki_beaches",
        name = "Playas e Islas",
        city = "Maldivas · Costas · Lagunas",
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(beach|playa|lagoon|Maldives|Seychelles|Bora_Bora|tropical_beach|coastline)/i",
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
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(lighthouse|leuchtturm|sailboat|tall_ship|sailing_ship|windjammer|galleon|clipper)/i",
        isProOnly = false,
        badge = "HD",
        accentStart = 0xFF0369A1,
        accentEnd = 0xFF1E3A8A,
        previewUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/9/91/Landsort_lighthouse_2012b.jpg/330px-Landsort_lighthouse_2012b.jpg"
    ),
    MuseumCollection(
        id = "wiki_trains",
        name = "Trenes y Viaductos",
        city = "Locomotoras · Rutas HD",
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(steam_locomotive|locomotive|steam_train|Glenfinnan_Viaduct|Landwasser_Viaduct|railroad_train|express_train)/i",
        isProOnly = false,
        badge = "NEW",
        accentStart = 0xFF475569,
        accentEnd = 0xFF0F172A,
        previewUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/1/11/Jacobite_on_Glenfinnan_Viaduct_2_20211024.jpg/330px-Jacobite_on_Glenfinnan_Viaduct_2_20211024.jpg"
    ),
    MuseumCollection(
        id = "wiki_cars",
        name = "Coches y Motos",
        city = "Porsche · Ferrari · Bugatti",
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(Ferrari_|Porsche_911|Lamborghini_|Ducati_|Bugatti_|McLaren_|Aston_Martin_)/i",
        isProOnly = false,
        badge = "HD",
        accentStart = 0xFFDC2626,
        accentEnd = 0xFF991B1B,
        previewUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/c/cd/Bugatti_Veyron_16.4_%E2%80%93_Frontansicht_%282%29%2C_5._April_2012%2C_D%C3%BCsseldorf.jpg/330px-Bugatti_Veyron_16.4_%E2%80%93_Frontansicht_%282%29%2C_5._April_2012%2C_D%C3%BCsseldorf.jpg"
    ),
    MuseumCollection(
        id = "wiki_mountains",
        name = "Montañas y Valles",
        city = "Alpes · Dolomitas · Matterhorn",
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(Matterhorn|Dolomites|Mont_Blanc|Eiger|Jungfrau|Tre_Cime|Mount_Rainier|Patagonia|Banff_National_Park)/i",
        isProOnly = false,
        badge = "HD",
        accentStart = 0xFF15803D,
        accentEnd = 0xFF0F766E,
        previewUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/a/a7/Brenta_Dolomites%2C_view_from_Ritorto_lodge_02.jpg/330px-Brenta_Dolomites%2C_view_from_Ritorto_lodge_02.jpg"
    ),
    MuseumCollection(
        id = "wiki_waterfalls",
        name = "Cataratas y Ríos",
        city = "Krka · Islandia · Iguazú",
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(waterfall|wasserfall|cascada|Dettifoss|Skógafoss|Seljalandsfoss|Iguazu_Falls|Plitvice)/i",
        isProOnly = false,
        badge = "NEW",
        accentStart = 0xFF0284C7,
        accentEnd = 0xFF059669,
        previewUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/7/72/Skradinski_buk_waterfall_%E2%80%93_NP_Krka_%E2%80%93_2016.jpg/330px-Skradinski_buk_waterfall_%E2%80%93_NP_Krka_%E2%80%93_2016.jpg"
    ),
    MuseumCollection(
        id = "nasa_space",
        name = "Espacio y Nebulosas",
        city = "Nebulosas · Andrómeda 4K",
        searchQuery = "filetype:bitmap intitle:/(Orion_Nebula|Carina_Nebula|Andromeda_Galaxy|Crab_Nebula|Helix_Nebula|Eagle_Nebula|Whirlpool_Galaxy|Sombrero_Galaxy|Pillars_of_Creation|Horsehead_Nebula)/i",
        isProOnly = false,
        badge = "4K",
        accentStart = 0xFF312E81,
        accentEnd = 0xFF6D28D9,
        previewUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/e/ea/Carina_Nebula.jpg/330px-Carina_Nebula.jpg"
    ),
    MuseumCollection(
        id = "nasa_earth",
        name = "Glaciares y Volcanes",
        city = "Fiordos · Géiseres · Glaciares",
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(glacier|volcano|geyser|Geirangerfjord|Sognefjord|Perito_Moreno|Vatnajökull|iceberg)/i",
        isProOnly = false,
        badge = "HD",
        accentStart = 0xFF0F766E,
        accentEnd = 0xFF2563EB,
        previewUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/5/51/Yellowstone_National_Park_%28WY%2C_USA%29%2C_Old_Faithful_Geyser_--_2022_--_2599.jpg/330px-Yellowstone_National_Park_%28WY%2C_USA%29%2C_Old_Faithful_Geyser_--_2022_--_2599.jpg"
    ),
    MuseumCollection(
        id = "wiki_maps",
        name = "Mapas Históricos",
        city = "Ortelius · Mercator · Cartografía",
        searchQuery = "filetype:bitmap intitle:/(Ortelius|Mercator|Piri_Reis|World_Map|Theatrum_Orbis|Blaeu_Map)/i",
        isProOnly = false,
        badge = "RETRO",
        accentStart = 0xFFB45309,
        accentEnd = 0xFF78350F,
        previewUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/0/05/Piri_Reis_-_Oval_World_Map_-_Google_Art_Project.jpg/330px-Piri_Reis_-_Oval_World_Map_-_Google_Art_Project.jpg"
    ),
    MuseumCollection(
        id = "wiki_animals",
        name = "Fauna Salvaje HD",
        city = "Leones · Elefantes · Tigres",
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(Panthera_leo|African_lion|Panthera_tigris|Loxodonta|bald_eagle|Panthera_pardus|Snow_leopard|Acinonyx_jubatus|Ursus_arctos|Giraffa)/i",
        isProOnly = false,
        badge = "HD",
        accentStart = 0xFFD97706,
        accentEnd = 0xFF65A30D,
        previewUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/5/50/Desert_elephant_%28Loxodonta_africana%29_spraying_sand.jpg/330px-Desert_elephant_%28Loxodonta_africana%29_spraying_sand.jpg"
    ),
    MuseumCollection(
        id = "wiki_forests",
        name = "Bosques y Otoño",
        city = "Hayedos y Senderos",
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(redwoods|beech_forest|Waldweg|autumn_forest|pine_forest|birch_forest|forest_path|Herbstwald)/i",
        isProOnly = false,
        badge = "HD",
        accentStart = 0xFFB45309,
        accentEnd = 0xFF15803D,
        previewUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/e/ef/D%C3%BClmen%2C_B%C3%B6rnste%2C_Waldweg_--_2015_--_4649.jpg/330px-D%C3%BClmen%2C_B%C3%B6rnste%2C_Waldweg_--_2015_--_4649.jpg"
    ),
    MuseumCollection(
        id = "wiki_aurora",
        name = "Auroras y Cielos",
        city = "Islandia · Laponia · Boreales",
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(Aurora_borealis|Aurora_australis|Polarlicht|Northern_lights|Milky_Way_over)/i",
        isProOnly = false,
        badge = "HD",
        accentStart = 0xFF059669,
        accentEnd = 0xFF4338CA,
        previewUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/9/99/039_Northern_lights_over_M%C3%BDvatn_%28Iceland%29_Photo_by_Giles_Laurent.jpg/330px-039_Northern_lights_over_M%C3%BDvatn_%28Iceland%29_Photo_by_Giles_Laurent.jpg"
    ),
    MuseumCollection(
        id = "wiki_flowers",
        name = "Flores y Jardines",
        city = "Tulipanes · Girasoles · Jardines",
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(Tulipa|sunflower|water_lily|rose_garden|tulip_festival|lavender_field|cherry_blossom|Keukenhof)/i",
        isProOnly = false,
        badge = "HD",
        accentStart = 0xFFDB2777,
        accentEnd = 0xFFF43F5E,
        previewUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/b/b2/Triumph_Tulip_Tulipa_%27Prinses_Irene%27_Single_2859px.jpg/330px-Triumph_Tulip_Tulipa_%27Prinses_Irene%27_Single_2859px.jpg"
    ),
    MuseumCollection(
        id = "wiki_japan",
        name = "Japón y Oriente",
        city = "Kioto · Himeji · Monte Fuji",
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(Mount_Fuji|Kinkaku-ji|Fushimi_Inari|Himeji_Castle|Itsukushima|Arashiyama|Chureito_Pagoda|Sensoji)/i",
        isProOnly = false,
        badge = "HD",
        accentStart = 0xFFBE123C,
        accentEnd = 0xFF7C3AED,
        previewUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/6/65/Himeji_Castle%2C_November_2016_-02.jpg/330px-Himeji_Castle%2C_November_2016_-02.jpg"
    ),
    MuseumCollection(
        id = "wiki_deserts",
        name = "Desiertos y Cañones",
        city = "Dunas · Cañones · Wadi Rum",
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(Monument_Valley|sand_dunes|Wadi_Rum|Erg_Chebbi|Sahara_dunes|Namib_desert|Grand_Canyon|Antelope_Canyon)/i",
        isProOnly = false,
        badge = "HD",
        accentStart = 0xFFD97706,
        accentEnd = 0xFFEA580C,
        previewUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/6/60/Forrest_Gump_Point_Monument_Valley_November_2018_001.jpg/330px-Forrest_Gump_Point_Monument_Valley_November_2018_001.jpg"
    ),
    MuseumCollection(
        id = "kids_animals_cute",
        name = "Animales Adorables 3+",
        city = "Perritos · Gatitos · Pandas · Koalas",
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(puppy|kitten|koala|giant_panda|red_panda|bunny|rabbit|hedgehog|sea_otter|duckling)/i",
        isProOnly = false,
        badge = "3+",
        accentStart = 0xFFF59E0B,
        accentEnd = 0xFFEC4899,
        previewUrl = null
    ),
    MuseumCollection(
        id = "kids_dinos_ocean",
        name = "Dinosaurios y Mar 3+",
        city = "Delfines · Tortugas · Pingüinos",
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(dolphin|sea_turtle|clownfish|penguin|starfish|coral_reef|humpback_whale|seahorse)/i",
        isProOnly = false,
        badge = "3+",
        accentStart = 0xFF06B6D4,
        accentEnd = 0xFF10B981,
        previewUrl = null
    ),
    MuseumCollection(
        id = "kids_space_trains",
        name = "Cohetes y Globos 3+",
        city = "Globos · Cohetes · Barcos · Trenes",
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(hot_air_balloon|fire_engine|space_shuttle|rocket_launch|narrow_gauge_train|ferris_wheel)/i",
        isProOnly = false,
        badge = "3+",
        accentStart = 0xFF6366F1,
        accentEnd = 0xFF38BDF8,
        previewUrl = null
    ),
    MuseumCollection(
        id = "kids_nature_butterflies",
        name = "Mariposas y Arcoíris 3+",
        city = "Mariposas · Arcoíris · Mariquitas",
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(butterfly|rainbow|ladybird|ladybug|dragonfly|papilio|monarch_butterfly)/i",
        isProOnly = false,
        badge = "3+",
        accentStart = 0xFF10B981,
        accentEnd = 0xFFF59E0B,
        previewUrl = null
    ),
    MuseumCollection(
        id = "kids_castles_fairy",
        name = "Castillos y Cuentos 3+",
        city = "Carruseles · Molinos · Cuentos",
        searchQuery = "filetype:bitmap incategory:Quality_images intitle:/(carousel|merry-go-round|windmill|Kinderdijk|fairytale|storybook|wooden_mill)/i",
        isProOnly = false,
        badge = "3+",
        accentStart = 0xFFEC4899,
        accentEnd = 0xFF8B5CF6,
        previewUrl = null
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
    DifficultyLevel("4", "4 piezas", 2, 2, "Infantil 3+ · Muy fácil", isProOnly = false),
    DifficultyLevel("6", "6 piezas", 2, 3, "Infantil 3+ · Fácil", isProOnly = false),
    DifficultyLevel("9", "9 piezas", 3, 3, "Móvil · Fácil", isProOnly = false),
    DifficultyLevel("16", "16 piezas", 4, 4, "Móvil · Casual", isProOnly = false),
    DifficultyLevel("25", "25 piezas", 5, 5, "Móvil · Normal", isProOnly = false),
    DifficultyLevel("36", "36 piezas", 6, 6, "Móvil / Tablet", isProOnly = false),
    DifficultyLevel("64", "64 piezas", 8, 8, "Móvil / Tablet", isProOnly = false),
    DifficultyLevel("100", "100 piezas", 10, 10, "Tablet / PC", isProOnly = false),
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
        id = "midnight_slate",
        name = "Pizarra Nocturna",
        backgroundColor = Color(0xFF0B1220),
        boardSurfaceColor = Color(0xFF131D33),
        frameColor = Color(0xFF334155),
        gridLineColor = Color(0x2894A3B8),
        isDark = true,
        isProOnly = false
    ),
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
        isDark = false,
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
