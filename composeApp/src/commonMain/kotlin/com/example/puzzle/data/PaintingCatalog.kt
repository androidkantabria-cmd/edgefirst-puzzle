package com.example.puzzle.data

import com.example.puzzle.model.Painting
import org.jetbrains.compose.resources.DrawableResource
import puzzle.composeapp.generated.resources.Res
import puzzle.composeapp.generated.resources.kids_castle
import puzzle.composeapp.generated.resources.kids_dinosaurs
import puzzle.composeapp.generated.resources.kids_farm
import puzzle.composeapp.generated.resources.kids_fruits
import puzzle.composeapp.generated.resources.kids_jungle
import puzzle.composeapp.generated.resources.kids_ocean
import puzzle.composeapp.generated.resources.kids_pirates
import puzzle.composeapp.generated.resources.kids_space
import puzzle.composeapp.generated.resources.kids_vehicles
import puzzle.composeapp.generated.resources.kids_woodland
import puzzle.composeapp.generated.resources.off_animals
import puzzle.composeapp.generated.resources.off_aurora
import puzzle.composeapp.generated.resources.off_beaches
import puzzle.composeapp.generated.resources.off_bridges
import puzzle.composeapp.generated.resources.off_cars
import puzzle.composeapp.generated.resources.off_castles
import puzzle.composeapp.generated.resources.off_cathedrals
import puzzle.composeapp.generated.resources.off_deserts
import puzzle.composeapp.generated.resources.off_earth
import puzzle.composeapp.generated.resources.off_flowers
import puzzle.composeapp.generated.resources.off_forests
import puzzle.composeapp.generated.resources.off_fountains
import puzzle.composeapp.generated.resources.off_japan
import puzzle.composeapp.generated.resources.off_maps
import puzzle.composeapp.generated.resources.off_monuments
import puzzle.composeapp.generated.resources.off_mountains
import puzzle.composeapp.generated.resources.off_ships
import puzzle.composeapp.generated.resources.off_skyscrapers
import puzzle.composeapp.generated.resources.off_space
import puzzle.composeapp.generated.resources.off_trains
import puzzle.composeapp.generated.resources.off_waterfalls
import puzzle.composeapp.generated.resources.off_wonders
import puzzle.composeapp.generated.resources.painting_birth_venus
import puzzle.composeapp.generated.resources.painting_garden_delights
import puzzle.composeapp.generated.resources.painting_great_wave
import puzzle.composeapp.generated.resources.painting_las_meninas
import puzzle.composeapp.generated.resources.painting_mona_lisa
import puzzle.composeapp.generated.resources.painting_night_watch
import puzzle.composeapp.generated.resources.painting_pearl_earring
import puzzle.composeapp.generated.resources.painting_school_athens
import puzzle.composeapp.generated.resources.painting_starry_night
import puzzle.composeapp.generated.resources.painting_sunflowers
import puzzle.composeapp.generated.resources.painting_the_kiss
import puzzle.composeapp.generated.resources.painting_the_scream
import puzzle.composeapp.generated.resources.painting_wanderer
import puzzle.composeapp.generated.resources.painting_water_lilies

object PaintingCatalog {
    private val collectionFallbackMap: Map<String, DrawableResource> = mapOf(
        "monuments_iconic" to Res.drawable.off_monuments,
        "fountains_iconic" to Res.drawable.off_fountains,
        "bridges_iconic" to Res.drawable.off_bridges,
        "wonders_plazas" to Res.drawable.off_wonders,
        "castles_palaces" to Res.drawable.off_castles,
        "wiki_cathedrals" to Res.drawable.off_cathedrals,
        "wiki_skyscrapers" to Res.drawable.off_skyscrapers,
        "wiki_beaches" to Res.drawable.off_beaches,
        "wiki_ships" to Res.drawable.off_ships,
        "wiki_trains" to Res.drawable.off_trains,
        "wiki_cars" to Res.drawable.off_cars,
        "wiki_mountains" to Res.drawable.off_mountains,
        "wiki_waterfalls" to Res.drawable.off_waterfalls,
        "nasa_space" to Res.drawable.off_space,
        "nasa_earth" to Res.drawable.off_earth,
        "wiki_maps" to Res.drawable.off_maps,
        "wiki_animals" to Res.drawable.off_animals,
        "wiki_forests" to Res.drawable.off_forests,
        "wiki_aurora" to Res.drawable.off_aurora,
        "wiki_flowers" to Res.drawable.off_flowers,
        "wiki_japan" to Res.drawable.off_japan,
        "wiki_deserts" to Res.drawable.off_deserts,
        "kids_animals_cute" to Res.drawable.kids_jungle,
        "kids_dinos_ocean" to Res.drawable.kids_dinosaurs,
        "kids_space_trains" to Res.drawable.kids_space,
        "kids_nature_butterflies" to Res.drawable.kids_farm,
        "kids_castles_fairy" to Res.drawable.kids_castle
    )

    fun collectionFallbackDrawable(collectionId: String): DrawableResource? =
        collectionFallbackMap[collectionId]

    val paintings: List<Painting> = listOf(
        Painting(
            id = "kids_dinosaurs",
            title = "Valle de Dinosaurios Amigables",
            artist = "Zona Infantil 3+",
            year = "3+ años",
            museum = "Zona Infantil 3+",
            style = "Infantil 3+",
            description = "Dinosaurios sonrientes en un valle soleado con cascadas y palmeras.",
            story = "¡Un puzzle colorido y muy fácil pensado para niñas y niños desde 3 años!",
            drawableRes = Res.drawable.kids_dinosaurs,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "kids_space",
            title = "Cohete Espacial y Perrito Astronauta",
            artist = "Zona Infantil 3+",
            year = "3+ años",
            museum = "Zona Infantil 3+",
            style = "Infantil 3+",
            description = "Un cohete feliz viajando entre planetas de colores y estrellas sonrientes.",
            story = "Explora el espacio sin girar piezas y con fichas grandes desde 4 piezas.",
            drawableRes = Res.drawable.kids_space,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "kids_farm",
            title = "La Granja Feliz",
            artist = "Zona Infantil 3+",
            year = "3+ años",
            museum = "Zona Infantil 3+",
            style = "Infantil 3+",
            description = "Vaca, ovejas, cerdito, poni y patitos bajo un brillante arcoíris.",
            story = "Aprende los animales de la granja encajando cada ficha con facilidad.",
            drawableRes = Res.drawable.kids_farm,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "kids_ocean",
            title = "Aventura Bajo el Mar",
            artist = "Zona Infantil 3+",
            year = "3+ años",
            museum = "Zona Infantil 3+",
            style = "Infantil 3+",
            description = "Tortuga marina, delfines, pez payaso, pulpo simpático y tesoro.",
            story = "Sumérgete en un arrecife luminoso lleno de amigos marinos.",
            drawableRes = Res.drawable.kids_ocean,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "kids_castle",
            title = "Castillo Mágico y Dragón",
            artist = "Zona Infantil 3+",
            year = "3+ años",
            museum = "Zona Infantil 3+",
            style = "Infantil 3+",
            description = "Un castillo de cuento con torres de colores y un dragón simpático.",
            story = "Un puente arcoíris da la bienvenida al jardín encantado.",
            drawableRes = Res.drawable.kids_castle,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "kids_vehicles",
            title = "Ciudad de Trenes y Vehículos",
            artist = "Zona Infantil 3+",
            year = "3+ años",
            museum = "Zona Infantil 3+",
            style = "Infantil 3+",
            description = "Camión de bomberos, autobús escolar, tren de vapor y avión arcoíris.",
            story = "Vehículos alegres y coloridos ideales para primeras partidas desde 3 años.",
            drawableRes = Res.drawable.kids_vehicles,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "kids_jungle",
            title = "Amigos de la Selva",
            artist = "Zona Infantil 3+",
            year = "3+ años",
            museum = "Zona Infantil 3+",
            style = "Infantil 3+",
            description = "Elefantito, jirafa, leoncito, mono y guacamayos en el río.",
            story = "Colores vivos y figuras grandes pensadas para manos pequeñas.",
            drawableRes = Res.drawable.kids_jungle,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "kids_fruits",
            title = "Picnic de Frutas Sonrientes",
            artist = "Zona Infantil 3+",
            year = "3+ años",
            museum = "Zona Infantil 3+",
            style = "Infantil 3+",
            description = "Fresa, plátano, naranja, sandía, uvas y mariposas felices.",
            story = "Un divertido picnic saludable lleno de colores y sonrisas.",
            drawableRes = Res.drawable.kids_fruits,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "kids_pirates",
            title = "Barco Pirata del Cachorro",
            artist = "Zona Infantil 3+",
            year = "3+ años",
            museum = "Zona Infantil 3+",
            style = "Infantil 3+",
            description = "Perrito capitán y gatito marinero rumbo a la isla del tesoro.",
            story = "Navega en aguas tranquilas bajo el arcoíris con fichas grandes.",
            drawableRes = Res.drawable.kids_pirates,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "kids_woodland",
            title = "Casita Seta del Bosque",
            artist = "Zona Infantil 3+",
            year = "3+ años",
            museum = "Zona Infantil 3+",
            style = "Infantil 3+",
            description = "Zorrito, conejito, cervatillo y erizo en una pradera con flores.",
            story = "Encuentra a todos los animalitos del bosque alrededor de la seta roja.",
            drawableRes = Res.drawable.kids_woodland,
            isUnlockedByDefault = true
        )
    ) + extraKidsStoryPaintings + listOf(
        Painting(
            id = "off_monuments",
            title = "Colosseum of Rome (Panorama)",
            artist = "Wikimedia Commons",
            year = "Iconic Monuments",
            museum = "Offline HD Pack",
            style = "Iconic Monuments",
            description = "Panoramic dusk view of the Roman Colosseum under warm golden light.",
            story = "The Flavian Amphitheatre in Rome, completed in 80 AD, remains one of architecture's greatest landmarks.",
            drawableRes = Res.drawable.off_monuments,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "off_fountains",
            title = "Sculpted Water Fountain",
            artist = "Wikimedia Commons",
            year = "Monumental Fountains",
            museum = "Offline HD Pack",
            style = "Monumental Fountains",
            description = "Sunlit fountain jets framed by classical urban stonework.",
            story = "Ornamental waterworks combine hydraulic engineering with public sculpture across historic cities.",
            drawableRes = Res.drawable.off_fountains,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "off_bridges",
            title = "Puente de San Martín, Toledo",
            artist = "Wikimedia Commons",
            year = "Famous Bridges",
            museum = "Offline HD Pack",
            style = "Famous Bridges",
            description = "Medieval stone arch bridge spanning the Tagus River gorge in Toledo, Spain.",
            story = "Built in the late 14th century, Puente de San Martín connected the western ramparts of imperial Toledo.",
            drawableRes = Res.drawable.off_bridges,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "off_wonders",
            title = "Three Blue Domes of Oia, Santorini",
            artist = "Giles Laurent",
            year = "Wonders & Squares",
            museum = "Offline HD Pack",
            style = "Wonders & Squares",
            description = "Whitewashed cliffside churches overlooking the deep blue Aegean caldera.",
            story = "Oia's cobalt-blue church domes sit high on the volcanic rim of Santorini island in the Cyclades.",
            drawableRes = Res.drawable.off_wonders,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "off_castles",
            title = "Neuschwanstein Castle, Bavaria",
            artist = "Wikimedia Commons",
            year = "Castles & Palaces",
            museum = "Offline HD Pack",
            style = "Castles & Palaces",
            description = "19th-century alpine fairy-tale castle perched above Hohenschwangau.",
            story = "Commissioned by King Ludwig II of Bavaria in 1869 atop a rugged Alpine crag.",
            drawableRes = Res.drawable.off_castles,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "off_cathedrals",
            title = "Basilica of Saint Francis of Assisi",
            artist = "Wikimedia Commons",
            year = "Cathedrals & Basilicas",
            museum = "Offline HD Pack",
            style = "Cathedrals & Basilicas",
            description = "Illuminated Umbrian hillside facade of Assisi's UNESCO Basilica.",
            story = "Dedicated in 1253, the double church rises directly out of the limestone slopes of Mount Subasio.",
            drawableRes = Res.drawable.off_cathedrals,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "off_skyscrapers",
            title = "Hong Kong Night Skyline",
            artist = "Wikimedia Commons",
            year = "Skyscrapers & Skylines",
            museum = "Offline HD Pack",
            style = "Skyscrapers & Skylines",
            description = "Neon-lit Victoria Harbour skyscrapers reflected across evening waters.",
            story = "Hong Kong's skyline features one of the densest concentrations of skyscrapers anywhere on Earth.",
            drawableRes = Res.drawable.off_skyscrapers,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "off_beaches",
            title = "Maldives Overwater Lagoon",
            artist = "Wikimedia Commons",
            year = "Beaches & Islands",
            museum = "Offline HD Pack",
            style = "Beaches & Islands",
            description = "Turquoise coral atoll and overwater bungalows in the Indian Ocean.",
            story = "Crystal-clear ring reefs protect sunlit coral lagoons across the Ari Atoll.",
            drawableRes = Res.drawable.off_beaches,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "off_ships",
            title = "Landsort Historic Lighthouse",
            artist = "Wikimedia Commons",
            year = "Ships & Lighthouses",
            museum = "Offline HD Pack",
            style = "Ships & Lighthouses",
            description = "Sweden's oldest lighthouse standing sentinel over rocky Baltic shoals.",
            story = "First lit in the 17th century at the southern tip of the Stockholm archipelago.",
            drawableRes = Res.drawable.off_ships,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "off_trains",
            title = "Jacobite Steam Train on Glenfinnan Viaduct",
            artist = "Wikimedia Commons",
            year = "Trains & Viaducts",
            museum = "Offline HD Pack",
            style = "Trains & Viaducts",
            description = "Classic steam locomotive crossing the 21-arch curve through the Scottish Highlands.",
            story = "Built in 1901, the Glenfinnan Viaduct spans 380 meters across Loch Shiel's lush valley.",
            drawableRes = Res.drawable.off_trains,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "off_cars",
            title = "Bugatti Veyron 16.4",
            artist = "Wikimedia Commons",
            year = "Cars & Motorcycles",
            museum = "Offline HD Pack",
            style = "Cars & Motorcycles",
            description = "Quad-turbocharged W16 hypercar finished in metallic two-tone bodywork.",
            story = "The Veyron shattered production speed records when introduced with 1,001 horsepower.",
            drawableRes = Res.drawable.off_cars,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "off_mountains",
            title = "Brenta Dolomites Alpine Peaks",
            artist = "Wikimedia Commons",
            year = "Mountains & Valleys",
            museum = "Offline HD Pack",
            style = "Mountains & Valleys",
            description = "Jagged limestone spires catching afternoon sun across Italy's Brenta massif.",
            story = "Part of the UNESCO Dolomites, glowing pale rose and gold at dusk.",
            drawableRes = Res.drawable.off_mountains,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "off_waterfalls",
            title = "Skradinski Buk Waterfalls, Krka",
            artist = "Wikimedia Commons",
            year = "Waterfalls & Rivers",
            museum = "Offline HD Pack",
            style = "Waterfalls & Rivers",
            description = "Emerald travertine cascades winding through lush Croatian forest pools.",
            story = "Seventeen terraced waterfalls form the longest barrier system along the Krka River.",
            drawableRes = Res.drawable.off_waterfalls,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "off_space",
            title = "Carina Nebula Cosmic Cliffs",
            artist = "ESO / Hubble",
            year = "Space & Nebulae",
            museum = "Offline HD Pack",
            style = "Space & Nebulae",
            description = "Glowing pillars of interstellar gas and young stars 8,500 light-years away.",
            story = "One of the largest and brightest star-forming nebulae visible in the southern sky.",
            drawableRes = Res.drawable.off_space,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "off_earth",
            title = "Old Faithful Geyser, Yellowstone",
            artist = "Wikimedia Commons",
            year = "Glaciers & Volcanoes",
            museum = "Offline HD Pack",
            style = "Glaciers & Volcanoes",
            description = "Steaming geothermal plume rising over sunlit mineral sinter plains.",
            story = "Old Faithful erupts roughly every 90 minutes above Wyoming's supervolcanic caldera.",
            drawableRes = Res.drawable.off_earth,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "off_maps",
            title = "Piri Reis Oval World Map",
            artist = "Classical Cartography",
            year = "World Maps",
            museum = "Offline HD Pack",
            style = "World Maps",
            description = "Ornate Renaissance maritime world atlas rich with wind roses and coastlines.",
            story = "Historic portolan cartography detailing oceans, trade winds, and early continents.",
            drawableRes = Res.drawable.off_maps,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "off_animals",
            title = "African Elephant Spraying Sand",
            artist = "Wikimedia Commons",
            year = "Wild Animals HD",
            museum = "Offline HD Pack",
            style = "Wild Animals HD",
            description = "Desert elephant dusting itself in golden savanna sunlight.",
            story = "Savanna elephants cool off and protect their skin from insects with golden dust baths.",
            drawableRes = Res.drawable.off_animals,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "off_forests",
            title = "Sunlit Forest Trail, Dülmen",
            artist = "Wikimedia Commons",
            year = "Forests & Autumn",
            museum = "Offline HD Pack",
            style = "Forests & Autumn",
            description = "Green woodland corridor bordered by tall European beech trees.",
            story = "A serene forest path ideal for sorting dappled greens and mossy earth tones.",
            drawableRes = Res.drawable.off_forests,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "off_aurora",
            title = "Northern Lights over Mývatn, Iceland",
            artist = "Giles Laurent",
            year = "Auroras & Skies",
            museum = "Offline HD Pack",
            style = "Auroras & Skies",
            description = "Vibrant emerald aurora ribbons dancing above snowy Icelandic volcanic peaks.",
            story = "Solar wind particles collide with Earth's magnetic field near Lake Mývatn in Arctic Iceland.",
            drawableRes = Res.drawable.off_aurora,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "off_flowers",
            title = "Tulipa Prinses Irene Blossom",
            artist = "Wikimedia Commons",
            year = "Flowers & Gardens",
            museum = "Offline HD Pack",
            style = "Flowers & Gardens",
            description = "Flamed orange and violet heirloom Dutch tulip petals in crisp macro focus.",
            story = "Named for Princess Irene of the Netherlands, celebrated for its rich stained-glass petals.",
            drawableRes = Res.drawable.off_flowers,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "off_japan",
            title = "Himeji White Heron Castle, Japan",
            artist = "Wikimedia Commons",
            year = "Japan & East",
            museum = "Offline HD Pack",
            style = "Japan & East",
            description = "Multi-tiered white feudal keep framed by autumn foliage and stone ramparts.",
            story = "Dating back to 1609, Himeji is Japan's finest surviving hilltop castle complex.",
            drawableRes = Res.drawable.off_japan,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "off_deserts",
            title = "Monument Valley Crimson Buttes",
            artist = "Wikimedia Commons",
            year = "Deserts & Canyons",
            museum = "Offline HD Pack",
            style = "Deserts & Canyons",
            description = "Iconic desert highway leading straight toward towering red sandstone mesas.",
            story = "Carved by wind and rain across the Navajo Nation border of Arizona and Utah.",
            drawableRes = Res.drawable.off_deserts,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "starry_night_rhone",
            title = "Noche estrellada sobre el Ródano",
            artist = "Vincent van Gogh",
            year = "1888",
            museum = "Museo de Orsay, París",
            style = "Postimpresionismo",
            description = "Reflejos dorados de las luces de gas sobre el río Ródano bajo un cielo estrellado profundo.",
            story = "Van Gogh pintó esta escena al aire libre en septiembre de 1888, a pocos pasos de la Casa Amarilla de Arlés. Fascinado por los nuevos faroles de gas que iluminaban el muelle, utilizó pinceladas gruesas y contrastes de azul cobalto y amarillo para capturar la quietud nocturna antes de sufrir su crisis de diciembre. En primer plano aparece una pareja paseando bajo la Osa Mayor.",
            drawableRes = Res.drawable.painting_starry_night,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "mona_lisa",
            title = "La Gioconda (Mona Lisa)",
            artist = "Leonardo da Vinci",
            year = "1503",
            museum = "Museo del Louvre, París",
            style = "Renacimiento",
            description = "El retrato más célebre de la historia, famoso por su enigmática sonrisa y el sfumato.",
            story = "Leonardo comenzó el retrato de Lisa Gherardini hacia 1503 en Florencia y lo llevó consigo hasta Francia, retocándolo durante años con finísimas capas de óleo (sfumato) sin contornos duros. Su fama mundial se disparó en 1911 cuando Vincenzo Peruggia la robó del Louvre y la mantuvo oculta dos años creyendo devolverla a Italia.",
            drawableRes = Res.drawable.painting_mona_lisa,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "great_wave",
            title = "La gran ola de Kanagawa",
            artist = "Katsushika Hokusai",
            year = "1831",
            museum = "Colección Ukiyo-e",
            style = "Ukiyo-e japonés",
            description = "Icónica estampa japonesa donde una ola gigante amenaza barcas con el monte Fuji al fondo.",
            story = "Creada por Hokusai a los 70 años como primera estampa de la serie 'Treinta y seis vistas del monte Fuji', fue una de las primeras obras japonesas en usar el recién importado azul de Prusia. Su composición de garras de espuma influyó profundamente en impresionistas europeos como Monet, Van Gogh y Debussy.",
            drawableRes = Res.drawable.painting_great_wave,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "pearl_earring",
            title = "La joven de la perla",
            artist = "Johannes Vermeer",
            year = "1665",
            museum = "Mauritshuis, La Haya",
            style = "Barroco holandés",
            description = "Conocida como la 'Mona Lisa del Norte' por el brillo de la perla y su mirada directa.",
            story = "Más que un retrato concreto, es un 'tronie': un estudio de expresión y vestimenta exótica con turbante azul y amarillo. Vermeer logró la ilusión de una enorme perla con apenas dos pinceladas de blanco plomo sobre un fondo oscuro. En 1881 fue vendida en una subasta por apenas dos florines antes de ser redescubierta como obra maestra.",
            drawableRes = Res.drawable.painting_pearl_earring,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "water_lilies",
            title = "Los nenúfares",
            artist = "Claude Monet",
            year = "1906",
            museum = "Art Institute of Chicago",
            style = "Impresionismo",
            description = "Estudio luminoso del estanque de Giverny donde el agua y el cielo se funden en color.",
            story = "Durante los últimos treinta años de su vida, Monet convirtió su jardín acuático de Giverny en su único gran tema, pintando más de 250 lienzos de nenúfares. Eliminó la línea del horizonte para sumergir al espectador en los reflejos del cielo y las nubes sobre el agua, anticipando el arte abstracto moderno.",
            drawableRes = Res.drawable.painting_water_lilies,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "the_scream",
            title = "El grito",
            artist = "Edvard Munch",
            year = "1893",
            museum = "Museo Nacional de Noruega",
            style = "Expresionismo",
            description = "Obra maestra expresionista con cielo ondulante naranja y rojo sobre el fiordo de Oslo.",
            story = "Munch escribió en su diario que paseaba al atardecer con dos amigos cuando el cielo se tiñó de rojo sangre y sintió 'un grito infinito que atravesaba la naturaleza'. Algunos científicos relacionan aquel cielo ardiente sobre Oslo con las cenizas de la erupción del volcán Krakatoa en 1883.",
            drawableRes = Res.drawable.painting_the_scream,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "sunflowers",
            title = "Los girasoles",
            artist = "Vincent van Gogh",
            year = "1889",
            museum = "Museo Van Gogh, Ámsterdam",
            style = "Postimpresionismo",
            description = "Ramo vibrante en tonos amarillos y ocres que simboliza la luz del sur de Francia.",
            story = "Van Gogh pintó esta serie de girasoles en Arlés para decorar la habitación de su amigo Paul Gauguin en la Casa Amarilla. Utilizó prácticamente toda la gama de amarillos disponibles en su época —incluido el amarillo de cromo— para transmitir gratitud, amistad y vitalidad.",
            drawableRes = Res.drawable.painting_sunflowers,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "birth_of_venus",
            title = "El nacimiento de Venus",
            artist = "Sandro Botticelli",
            year = "1485",
            museum = "Galería Uffizi, Florencia",
            style = "Renacimiento temprano",
            description = "La diosa Venus emerge del mar sobre una concha impulsada por los vientos.",
            story = "Encargada probablemente por la familia Médici, fue una de las primeras pinturas mitológicas de gran formato del Renacimiento sobre lienzo en lugar de tabla. Botticelli priorizó la gracia lineal y la armonía poética sobre la anatomía estricta para representar la belleza ideal.",
            drawableRes = Res.drawable.painting_birth_venus,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "night_watch",
            title = "La ronda de noche",
            artist = "Rembrandt van Rijn",
            year = "1642",
            museum = "Rijksmuseum, Ámsterdam",
            style = "Barroco holandés",
            description = "Retrato grupal lleno de movimiento y claroscuro de la milicia cívica de Ámsterdam.",
            story = "Lejos de ser una escena nocturna, el título nació siglos después cuando el barniz oscurecido ocultaba la luz diurna original. Rembrandt revolucionó los retratos de grupo al mostrar a los arcabuceros en plena acción en lugar de posando en fila, destacando a la misteriosa niña iluminada en dorado.",
            drawableRes = Res.drawable.painting_night_watch,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "wanderer_sea_fog",
            title = "El caminante sobre el mar de nubes",
            artist = "Caspar David Friedrich",
            year = "1818",
            museum = "Kunsthalle de Hamburgo",
            style = "Romanticismo",
            description = "Un viajero solitario contempla desde la cima un paisaje envuelto en niebla.",
            story = "Icono absoluto del Romanticismo alemán, muestra a un hombre de espaldas frente a las montañas de la Suiza sajona. Al ocultar su rostro, Friedrich invita al espectador a ocupar su lugar y sentir la inmensidad sublime de la naturaleza.",
            drawableRes = Res.drawable.painting_wanderer,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "school_of_athens",
            title = "La escuela de Atenas",
            artist = "Rafael Sanzio",
            year = "1511",
            museum = "Museos Vaticanos, Roma",
            style = "Alto Renacimiento",
            description = "Reunión monumental de los grandes filósofos de la Antigüedad bajo bóvedas clásicas.",
            story = "Pintado al fresco en la Stanza della Segnatura del Vaticano, reúne a Platón (con el rostro de Leonardo da Vinci) señalando el cielo y a Aristóteles señalando la tierra. Rafael incluyó su propio autorretrato discretamente entre los sabios del lado derecho.",
            drawableRes = Res.drawable.painting_school_athens,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "garden_of_earthly_delights",
            title = "El jardín de las delicias",
            artist = "El Bosco (Hieronymus Bosch)",
            year = "1505",
            museum = "Museo del Prado, Madrid",
            style = "Renacimiento flamenco",
            description = "Tríptico onírico repleto de figuras fantásticas, frutas gigantes y simbolismo moral.",
            story = "Adquirido por Felipe II y conservado en el Prado, este célebre tríptico recorre el Paraíso, la lujuria humana en el panel central y el Infierno musical a la derecha. Cinco siglos después, su desbordante imaginación sigue inspirando a historiadores y artistas surrealistas.",
            drawableRes = Res.drawable.painting_garden_delights,
            isUnlockedByDefault = true
        ),
        Painting(
            id = "the_kiss",
            title = "El beso",
            artist = "Gustav Klimt",
            year = "1908",
            museum = "Palacio Belvedere, Viena",
            style = "Modernismo / Art Nouveau",
            description = "Célebre obra dorada de la época de oro de Klimt con motivos geométricos y pan de oro.",
            story = "Pintada en el apogeo del 'periodo dorado' de Klimt tras su viaje a los mosaicos bizantinos de Rávena, la obra combina óleo con auténticas láminas de pan de oro, plata y platino. El Estado austríaco la compró antes incluso de terminar la exposición de 1908 por una cifra récord para la época.",
            drawableRes = Res.drawable.painting_the_kiss,
            isUnlockedByDefault = false
        ),
        Painting(
            id = "las_meninas",
            title = "Las meninas",
            artist = "Diego Velázquez",
            year = "1656",
            museum = "Museo del Prado, Madrid",
            style = "Barroco español",
            description = "Composición magistral de luz, perspectiva y espejos en la corte de Felipe IV.",
            story = "Velázquez pintó esta escena en su taller del Alcázar de Madrid retratando a la infanta Margarita rodeada de sus damas de honor (meninas), mientras los reyes Felipe IV y Mariana de Austria aparecen reflejados en el espejo del fondo. La cruz de la Orden de Santiago en el pecho del pintor se añadió tras su muerte por orden del rey.",
            drawableRes = Res.drawable.painting_las_meninas,
            isUnlockedByDefault = false
        )
    )

    val dailyPool: List<Painting> by lazy {
        paintings.filter { !it.id.startsWith("kids_") && it.drawableRes != null }
    }

    /**
     * Exact civil date (YYYY-MM-DD) -> days since 1970-01-01 (Howard Hinnant algorithm).
     * Guarantees consecutive calendar days ALWAYS produce consecutive integer values.
     */
    fun epochDayFromDateKey(dateKey: String): Int {
        val parts = dateKey.trim().split("-")
        if (parts.size != 3) return 0
        val y0 = parts[0].toIntOrNull() ?: return 0
        val m0 = parts[1].toIntOrNull() ?: return 0
        val d = parts[2].toIntOrNull() ?: return 0
        val y = if (m0 <= 2) y0 - 1 else y0
        val era = if (y >= 0) y / 400 else (y - 399) / 400
        val yoe = y - era * 400
        val mp = if (m0 > 2) m0 - 3 else m0 + 9
        val doy = (153 * mp + 2) / 5 + d - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return era * 146097 + doe - 719468
    }

    private fun gcd(a: Int, b: Int): Int {
        var x = kotlin.math.abs(a)
        var y = kotlin.math.abs(b)
        while (y != 0) {
            val t = x % y
            x = y
            y = t
        }
        return x.coerceAtLeast(1)
    }

    /**
     * Deterministic daily painting rotation: changes every single calendar day across all
     * 36 non-kids HD artworks with zero repeats across an entire 36-day cycle.
     */
    fun dailyPaintingForDate(dateKey: String): Painting {
        val pool = dailyPool.ifEmpty { paintings }
        val size = pool.size
        if (size <= 1) return pool.first()
        var stride = 7
        while (gcd(stride, size) != 1) {
            stride += 2
        }
        val dayNum = epochDayFromDateKey(dateKey)
        val idx = (((dayNum * stride + 5) % size) + size) % size
        return pool[idx]
    }

    fun dailySeedForDate(dateKey: String): Int {
        val dayNum = epochDayFromDateKey(dateKey)
        val mixed = (dayNum * 2654435761L).toInt() and 0x7FFFFFFF
        return (mixed % 900_000) + 100_000
    }
}
