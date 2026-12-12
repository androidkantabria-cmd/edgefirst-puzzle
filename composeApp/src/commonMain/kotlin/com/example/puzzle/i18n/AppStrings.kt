package com.example.puzzle.i18n

import androidx.compose.runtime.compositionLocalOf
import com.example.puzzle.model.CutStyle

enum class AppLanguage(val code: String, val nativeName: String, val shortTag: String) {
    ES("es", "Español", "ES"),
    EN("en", "English", "EN"),
    FR("fr", "Français", "FR"),
    DE("de", "Deutsch", "DE"),
    PT("pt", "Português", "PT"),
    IT("it", "Italiano", "IT");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code?.trim(), ignoreCase = true) } ?: EN
    }
}

data class AppStrings(
    val appTitle: String,
    val proEdition: String,
    val freeEdition: String,
    val proBadge: String,
    val goPro: String,
    val tabOffline: String,
    val tabGalleryHd: String,
    val dailyBtn: String,
    val onlineBtn: String,
    val codeBtn: String,
    val photoBtn: String,
    val settingsBtn: String,
    val searchHint: String,
    val exploreCollectionsTitle: String,
    val backToCollections: String,
    val dailyHeroTitle: String,
    val dailyHeroSubtitle: String,
    val playDailyNow: String,
    val rankingBtn: String,
    val streakLabel: String,
    val savedGameTitle: String,
    val continueBtn: String,
    val discardBtn: String,
    val loadingGallery: String,
    val retryBtn: String,
    val loadMoreBtn: String,
    val loadingMoreBtn: String,
    val settingsTitle: String,
    val languageSectionTitle: String,
    val soundSectionTitle: String,
    val soundSectionSubtitle: String,
    val playerNameLabel: String,
    val closeBtn: String,
    val difficultyTitle: String,
    val cutStyleTitle: String,
    val boardThemeTitle: String,
    val ghostGuideTitle: String,
    val ghostGuideSubtitle: String,
    val rotationTitle: String,
    val rotationSubtitle: String,
    val shareCodeBtn: String,
    val shareCodeCopiedPrefix: String,
    val playPiecesBtn: String,
    val backBtn: String,
    val edgesLabel: String,
    val viewAllLabel: String,
    val boxesLabel: String,
    val groupLabel: String,
    val dragGroupLabel: String,
    val sortColorLabel: String,
    val lidLabel: String,
    val magnifierLabel: String,
    val scatterToBoardLabel: String,
    val closeBoxDesc: String,
    val emptyBoxHint: String,
    val dropHereHint: String,
    val dropInEdges: String,
    val dropInBox: String,
    val sortedByColorMsg: String,
    val completedTitle: String,
    val chooseAnotherBtn: String,
    val playAgainBtn: String,
    val watchTimelapseBtn: String,
    val onlineTitle: String,
    val versusTab: String,
    val coopTab: String,
    val yourNameLabel: String,
    val findRivalBtn: String,
    val createPrivateRoomBtn: String,
    val createCoopRoomBtn: String,
    val joinBtn: String,
    val enterCodeTitle: String,
    val openPuzzleBtn: String,
    val waitingPlayersLabel: String,
    val openLidHint: String,
    val boxOpenQuestionTitle: String,
    val boxOpenQuestionBody: String,
    val dumpAllBtn: String,
    val oneByOneBtn: String,
    val dragBoxHint: String,
    val doneBadge: String,
    val pendingBadge: String,
    val allFilterLabel: String,
    val pendingFilterLabel: String,
    val doneFilterLabel: String,
    val kidsSectionTitle: String,
    val kidsFilterLabel: String,
    val kidsAgeTag: String
) {
    fun collectionName(id: String, fallback: String): String = when (langCode) {
        "en" -> when (id) {
            "monuments_iconic" -> "Iconic Monuments"
            "fountains_iconic" -> "Monumental Fountains"
            "bridges_iconic" -> "Famous Bridges"
            "wonders_plazas" -> "Wonders & Squares"
            "castles_palaces" -> "Castles & Palaces"
            "wiki_cathedrals" -> "Cathedrals & Basilicas"
            "wiki_skyscrapers" -> "Skyscrapers & Skylines"
            "wiki_beaches" -> "Beaches & Islands"
            "wiki_ships" -> "Ships & Lighthouses"
            "wiki_trains" -> "Trains & Viaducts"
            "wiki_cars" -> "Cars & Motorcycles"
            "wiki_mountains" -> "Mountains & Valleys"
            "wiki_waterfalls" -> "Waterfalls & Rivers"
            "nasa_space" -> "Space & Nebulae"
            "nasa_earth" -> "Glaciers & Volcanoes"
            "wiki_maps" -> "World Maps"
            "wiki_animals" -> "Wild Animals HD"
            "wiki_forests" -> "Forests & Autumn"
            "wiki_aurora" -> "Auroras & Skies"
            "wiki_flowers" -> "Flowers & Gardens"
            "wiki_japan" -> "Japan & East"
            "wiki_deserts" -> "Deserts & Canyons"
            "kids_animals_cute" -> "Cute Animals 3+"
            "kids_dinos_ocean" -> "Dinos & Ocean 3+"
            "kids_space_trains" -> "Rockets & Trains 3+"
            "kids_nature_butterflies" -> "Butterflies & Rainbows 3+"
            "kids_castles_fairy" -> "Castles & Fairy Tales 3+"
            else -> fallback
        }
        "fr" -> when (id) {
            "monuments_iconic" -> "Monuments Iconiques"
            "fountains_iconic" -> "Fontaines Monumentales"
            "bridges_iconic" -> "Ponts Célèbres"
            "wonders_plazas" -> "Merveilles & Places"
            "castles_palaces" -> "Châteaux & Palais"
            "wiki_cathedrals" -> "Cathédrales & Basiliques"
            "wiki_skyscrapers" -> "Gratte-ciel & Horizons"
            "wiki_beaches" -> "Plages & Îles"
            "wiki_ships" -> "Navires & Phares"
            "wiki_trains" -> "Trains & Viaducs"
            "wiki_cars" -> "Voitures & Motos"
            "wiki_mountains" -> "Montagnes & Vallées"
            "wiki_waterfalls" -> "Cascades & Rivières"
            "nasa_space" -> "Espace & Nébuleuses"
            "nasa_earth" -> "Glaciers & Volcans"
            "wiki_maps" -> "Cartes du Monde"
            "kids_animals_cute" -> "Animaux Mignons 3+"
            "kids_dinos_ocean" -> "Dinos & Océan 3+"
            "kids_space_trains" -> "Fusées & Trains 3+"
            "kids_nature_butterflies" -> "Papillons & Arcs-en-ciel 3+"
            "kids_castles_fairy" -> "Châteaux & Contes 3+"
            else -> fallback
        }
        "de" -> when (id) {
            "monuments_iconic" -> "Ikonische Monumente"
            "fountains_iconic" -> "Monumentale Brunnen"
            "bridges_iconic" -> "Berühmte Brücken"
            "wonders_plazas" -> "Wunder & Plätze"
            "castles_palaces" -> "Schlösser & Paläste"
            "wiki_cathedrals" -> "Kathedralen & Basiliken"
            "wiki_skyscrapers" -> "Wolkenkratzer & Skylines"
            "wiki_beaches" -> "Strände & Inseln"
            "wiki_ships" -> "Schiffe & Leuchttürme"
            "wiki_trains" -> "Züge & Viadukte"
            "wiki_cars" -> "Autos & Motorräder"
            "wiki_mountains" -> "Berge & Täler"
            "wiki_waterfalls" -> "Wasserfälle & Flüsse"
            "nasa_space" -> "Weltraum & Nebel"
            "kids_animals_cute" -> "Süße Tiere 3+"
            "kids_dinos_ocean" -> "Dinos & Meer 3+"
            "kids_space_trains" -> "Raketen & Züge 3+"
            "kids_nature_butterflies" -> "Schmetterlinge & Buntes 3+"
            "kids_castles_fairy" -> "Märchenschlösser 3+"
            else -> fallback
        }
        "pt" -> when (id) {
            "monuments_iconic" -> "Monumentos Icónicos"
            "fountains_iconic" -> "Fontes Monumentais"
            "bridges_iconic" -> "Pontes Famosas"
            "wonders_plazas" -> "Maravilhas e Praças"
            "castles_palaces" -> "Castelos e Palácios"
            "wiki_cathedrals" -> "Catedrais e Basílicas"
            "wiki_skyscrapers" -> "Arranha-céus"
            "wiki_beaches" -> "Praias e Ilhas"
            "wiki_ships" -> "Navios e Faróis"
            "wiki_trains" -> "Comboios e Viadutos"
            "wiki_cars" -> "Carros e Motas"
            "wiki_mountains" -> "Montanhas e Vales"
            "wiki_waterfalls" -> "Cascatas e Rios"
            "nasa_space" -> "Espaço e Nebulosas"
            "kids_animals_cute" -> "Animais Fofos 3+"
            "kids_dinos_ocean" -> "Dinossauros e Mar 3+"
            "kids_space_trains" -> "Foguetes e Comboios 3+"
            "kids_nature_butterflies" -> "Borboletas e Arco-íris 3+"
            "kids_castles_fairy" -> "Castelos e Contos 3+"
            else -> fallback
        }
        "it" -> when (id) {
            "monuments_iconic" -> "Monumenti Iconici"
            "fountains_iconic" -> "Fontane Monumentali"
            "bridges_iconic" -> "Ponti Famosi"
            "wonders_plazas" -> "Meraviglie e Piazze"
            "castles_palaces" -> "Castelli e Palazzi"
            "wiki_cathedrals" -> "Cattedrali e Basiliche"
            "wiki_skyscrapers" -> "Grattacieli e Skyline"
            "wiki_beaches" -> "Spiagge e Isole"
            "wiki_ships" -> "Navi e Fari"
            "wiki_trains" -> "Treni e Viadotti"
            "wiki_cars" -> "Auto e Moto"
            "wiki_mountains" -> "Montagne e Valli"
            "wiki_waterfalls" -> "Cascate e Fiumi"
            "nasa_space" -> "Spazio e Nebulose"
            "kids_animals_cute" -> "Animali Teneri 3+"
            "kids_dinos_ocean" -> "Dinosauri e Mare 3+"
            "kids_space_trains" -> "Razzi e Treni 3+"
            "kids_nature_butterflies" -> "Farfalle e Arcobaleni 3+"
            "kids_castles_fairy" -> "Castelli e Fiabe 3+"
            else -> fallback
        }
        else -> fallback
    }

    fun cutStyleLabel(style: CutStyle): String = when (langCode) {
        "en" -> when (style) {
            CutStyle.CLASSIC -> "Classic"
            CutStyle.ASYMMETRIC -> "Vintage Irregular"
            CutStyle.EXPERT -> "Expert (No guide)"
        }
        "fr" -> when (style) {
            CutStyle.CLASSIC -> "Classique"
            CutStyle.ASYMMETRIC -> "Vintage Irrégulier"
            CutStyle.EXPERT -> "Expert (Sans guide)"
        }
        "de" -> when (style) {
            CutStyle.CLASSIC -> "Klassisch"
            CutStyle.ASYMMETRIC -> "Vintage Asymmetrisch"
            CutStyle.EXPERT -> "Experte (Ohne Hilfe)"
        }
        "pt" -> when (style) {
            CutStyle.CLASSIC -> "Clássico"
            CutStyle.ASYMMETRIC -> "Vintage Irregular"
            CutStyle.EXPERT -> "Perito (Sem guia)"
        }
        "it" -> when (style) {
            CutStyle.CLASSIC -> "Classico"
            CutStyle.ASYMMETRIC -> "Vintage Irregolare"
            CutStyle.EXPERT -> "Esperto (Senza guida)"
        }
        else -> style.label
    }

    var langCode: String = "en"
}

fun stringsFor(lang: AppLanguage): AppStrings = when (lang) {
    AppLanguage.ES -> AppStrings(
        appTitle = "EdgeFirst Puzzle",
        proEdition = "Edición Pro · Sin anuncios",
        freeEdition = "Versión Free · Con anuncios",
        proBadge = "PRO",
        goPro = "Hazte Pro",
        tabOffline = "Pack Offline",
        tabGalleryHd = "Galería HD (+1000)",
        dailyBtn = "Reto",
        onlineBtn = "Online",
        codeBtn = "Código",
        photoBtn = "Foto",
        settingsBtn = "Ajustes",
        searchHint = "Buscar monumentos, fuentes, puentes, playas...",
        exploreCollectionsTitle = "Explorar colecciones icónicas",
        backToCollections = "Colecciones",
        dailyHeroTitle = "Reto Diario Mundial",
        dailyHeroSubtitle = "Mismo puzzle para todos cada día",
        playDailyNow = "Jugar hoy",
        rankingBtn = "Ranking",
        streakLabel = "Racha",
        savedGameTitle = "Partida guardada",
        continueBtn = "Continuar",
        discardBtn = "Descartar",
        loadingGallery = "Cargando galería HD...",
        retryBtn = "Reintentar",
        loadMoreBtn = "Cargar más imágenes (+50)",
        loadingMoreBtn = "Cargando más imágenes...",
        settingsTitle = "Ajustes de EdgeFirst",
        languageSectionTitle = "Idioma de la aplicación",
        soundSectionTitle = "Sonidos táctiles ASMR",
        soundSectionSubtitle = "Clic suave al coger, guardar en caja y encajar",
        playerNameLabel = "Tu nombre para retos y multijugador",
        closeBtn = "Cerrar",
        difficultyTitle = "Dificultad",
        cutStyleTitle = "Estilo de corte",
        boardThemeTitle = "Fondo del tablero",
        ghostGuideTitle = "Guía visual de fondo",
        ghostGuideSubtitle = "Muestra la imagen tenue como referencia",
        rotationTitle = "Rotación de piezas (90°)",
        rotationSubtitle = "Toca una pieza en el tablero para girarla",
        shareCodeBtn = "Compartir código",
        shareCodeCopiedPrefix = "Código copiado:",
        playPiecesBtn = "Jugar",
        backBtn = "Volver",
        edgesLabel = "Bordes",
        viewAllLabel = "Ver",
        boxesLabel = "Cajas",
        groupLabel = "Grupo",
        dragGroupLabel = "Arrastra grupo",
        sortColorLabel = "Color",
        lidLabel = "Tapa",
        magnifierLabel = "Lupa",
        scatterToBoardLabel = "Echar al tablero",
        closeBoxDesc = "Cerrar caja",
        emptyBoxHint = "Caja vacía — arrastra fichas aquí para guardarlas",
        dropHereHint = "Suelta aquí para guardar",
        dropInEdges = "Soltar en Bordes",
        dropInBox = "Soltar en Caja",
        sortedByColorMsg = "5 cajas ordenadas por color",
        completedTitle = "¡Puzzle completado!",
        chooseAnotherBtn = "Elegir otro puzzle",
        playAgainBtn = "Jugar de nuevo",
        watchTimelapseBtn = "Ver Time-Lapse",
        onlineTitle = "Multijugador Online",
        versusTab = "1 vs 1",
        coopTab = "Cooperativo (2-4)",
        yourNameLabel = "Tu nombre",
        findRivalBtn = "Buscar rival automático",
        createPrivateRoomBtn = "Crear sala privada 1v1",
        createCoopRoomBtn = "Crear sala cooperativa",
        joinBtn = "Unirse",
        enterCodeTitle = "Abrir puzzle por código",
        openPuzzleBtn = "Abrir puzzle",
        waitingPlayersLabel = "Esperando jugadores...",
        openLidHint = "Arrastra la tapa",
        boxOpenQuestionTitle = "¿Tirar todas las fichas?",
        boxOpenQuestionBody = "La caja está abierta. ¿Quieres echar todas sus fichas al tablero ahora o prefieres soltarlas de una en una?",
        dumpAllBtn = "Tirar todas",
        oneByOneBtn = "De una en una",
        dragBoxHint = "Arrastra la caja",
        doneBadge = "Hecho",
        pendingBadge = "Pendiente",
        allFilterLabel = "Todos",
        pendingFilterLabel = "Pendientes",
        doneFilterLabel = "Hechos",
        kidsSectionTitle = "Zona Infantil · Desde 3 años",
        kidsFilterLabel = "Niños 3+",
        kidsAgeTag = "3+ años · 4–9 piezas"
    ).apply { langCode = "es" }

    AppLanguage.EN -> AppStrings(
        appTitle = "EdgeFirst Puzzle",
        proEdition = "Pro Edition · Ad-free",
        freeEdition = "Free Edition · With ads",
        proBadge = "PRO",
        goPro = "Go Pro",
        tabOffline = "Offline Pack",
        tabGalleryHd = "HD Gallery (+1000)",
        dailyBtn = "Daily",
        onlineBtn = "Online",
        codeBtn = "Code",
        photoBtn = "Photo",
        settingsBtn = "Settings",
        searchHint = "Search monuments, fountains, bridges, beaches...",
        exploreCollectionsTitle = "Explore iconic collections",
        backToCollections = "Collections",
        dailyHeroTitle = "World Daily Challenge",
        dailyHeroSubtitle = "Same puzzle & seed for everyone today",
        playDailyNow = "Play today",
        rankingBtn = "Leaderboard",
        streakLabel = "Streak",
        savedGameTitle = "Saved game",
        continueBtn = "Resume",
        discardBtn = "Discard",
        loadingGallery = "Loading HD gallery...",
        retryBtn = "Retry",
        loadMoreBtn = "Load more images (+50)",
        loadingMoreBtn = "Loading more images...",
        settingsTitle = "EdgeFirst Settings",
        languageSectionTitle = "App Language",
        soundSectionTitle = "ASMR Tactile Sounds",
        soundSectionSubtitle = "Subtle audio feedback on pick, box drop & snap",
        playerNameLabel = "Your name for challenges & multiplayer",
        closeBtn = "Close",
        difficultyTitle = "Difficulty",
        cutStyleTitle = "Cut style",
        boardThemeTitle = "Board surface",
        ghostGuideTitle = "Background guide",
        ghostGuideSubtitle = "Show faint image reference behind pieces",
        rotationTitle = "Piece rotation (90°)",
        rotationSubtitle = "Tap a piece on the board to rotate",
        shareCodeBtn = "Share code",
        shareCodeCopiedPrefix = "Code copied:",
        playPiecesBtn = "Play",
        backBtn = "Back",
        edgesLabel = "Edges",
        viewAllLabel = "View",
        boxesLabel = "Boxes",
        groupLabel = "Group",
        dragGroupLabel = "Drag group",
        sortColorLabel = "Color",
        lidLabel = "Box Lid",
        magnifierLabel = "Loupe",
        scatterToBoardLabel = "Scatter to board",
        closeBoxDesc = "Close box",
        emptyBoxHint = "Empty box — drag pieces here to store them",
        dropHereHint = "Drop here to store",
        dropInEdges = "Drop in Edges",
        dropInBox = "Drop in Box",
        sortedByColorMsg = "5 boxes sorted by color",
        completedTitle = "Puzzle Completed!",
        chooseAnotherBtn = "Choose another",
        playAgainBtn = "Play again",
        watchTimelapseBtn = "Watch Time-Lapse",
        onlineTitle = "Online Multiplayer",
        versusTab = "1 vs 1",
        coopTab = "Co-op (2-4)",
        yourNameLabel = "Your name",
        findRivalBtn = "Auto-match rival",
        createPrivateRoomBtn = "Create 1v1 room",
        createCoopRoomBtn = "Create Co-op room",
        joinBtn = "Join",
        enterCodeTitle = "Open puzzle by code",
        openPuzzleBtn = "Open puzzle",
        waitingPlayersLabel = "Waiting for players...",
        openLidHint = "Drag box lid",
        boxOpenQuestionTitle = "Scatter all pieces?",
        boxOpenQuestionBody = "The box is open. Would you like to scatter all its pieces onto the board or pull them out one by one?",
        dumpAllBtn = "Scatter all",
        oneByOneBtn = "One by one",
        dragBoxHint = "Drag box",
        doneBadge = "Done",
        pendingBadge = "Pending",
        allFilterLabel = "All",
        pendingFilterLabel = "Pending",
        doneFilterLabel = "Done",
        kidsSectionTitle = "Kids Zone · Ages 3+",
        kidsFilterLabel = "Kids 3+",
        kidsAgeTag = "Ages 3+ · 4–9 pcs"
    ).apply { langCode = "en" }

    AppLanguage.FR -> AppStrings(
        appTitle = "EdgeFirst Puzzle",
        proEdition = "Édition Pro · Sans pub",
        freeEdition = "Version Gratuite",
        proBadge = "PRO",
        goPro = "Passer Pro",
        tabOffline = "Pack Hors-ligne",
        tabGalleryHd = "Galerie HD (+1000)",
        dailyBtn = "Défi",
        onlineBtn = "En ligne",
        codeBtn = "Code",
        photoBtn = "Photo",
        settingsBtn = "Paramètres",
        searchHint = "Rechercher monuments, fontaines, ponts, plages...",
        exploreCollectionsTitle = "Explorer les collections",
        backToCollections = "Collections",
        dailyHeroTitle = "Défi Quotidien Mondial",
        dailyHeroSubtitle = "Même puzzle pour tous chaque jour",
        playDailyNow = "Jouer",
        rankingBtn = "Classement",
        streakLabel = "Série",
        savedGameTitle = "Partie sauvegardée",
        continueBtn = "Continuer",
        discardBtn = "Supprimer",
        loadingGallery = "Chargement de la galerie HD...",
        retryBtn = "Réessayer",
        loadMoreBtn = "Charger plus (+50)",
        loadingMoreBtn = "Chargement...",
        settingsTitle = "Paramètres",
        languageSectionTitle = "Langue de l'application",
        soundSectionTitle = "Sons tactiles ASMR",
        soundSectionSubtitle = "Effets audio doux pour pièces et boîtes",
        playerNameLabel = "Votre pseudo",
        closeBtn = "Fermer",
        difficultyTitle = "Difficulté",
        cutStyleTitle = "Style de découpe",
        boardThemeTitle = "Fond du plateau",
        ghostGuideTitle = "Guide visuel",
        ghostGuideSubtitle = "Afficher l'image en filigrane",
        rotationTitle = "Rotation des pièces (90°)",
        rotationSubtitle = "Touchez une pièce pour la pivoter",
        shareCodeBtn = "Partager code",
        shareCodeCopiedPrefix = "Code copié :",
        playPiecesBtn = "Jouer",
        backBtn = "Retour",
        edgesLabel = "Bords",
        viewAllLabel = "Voir",
        boxesLabel = "Boîtes",
        groupLabel = "Groupe",
        dragGroupLabel = "Glisser groupe",
        sortColorLabel = "Couleur",
        lidLabel = "Modèle",
        magnifierLabel = "Loupe",
        scatterToBoardLabel = "Poser sur plateau",
        closeBoxDesc = "Fermer la boîte",
        emptyBoxHint = "Boîte vide — glissez des pièces ici",
        dropHereHint = "Déposer ici",
        dropInEdges = "Déposer dans Bords",
        dropInBox = "Déposer dans Boîte",
        sortedByColorMsg = "5 boîtes triées par couleur",
        completedTitle = "Puzzle terminé !",
        chooseAnotherBtn = "Autre puzzle",
        playAgainBtn = "Rejouer",
        watchTimelapseBtn = "Voir Time-Lapse",
        onlineTitle = "Multijoueur en ligne",
        versusTab = "1 vs 1",
        coopTab = "Coopératif (2-4)",
        yourNameLabel = "Votre nom",
        findRivalBtn = "Trouver un adversaire",
        createPrivateRoomBtn = "Créer salle 1v1",
        createCoopRoomBtn = "Créer salle coop",
        joinBtn = "Rejoindre",
        enterCodeTitle = "Ouvrir par code",
        openPuzzleBtn = "Ouvrir",
        waitingPlayersLabel = "En attente de joueurs...",
        openLidHint = "Déplacer",
        boxOpenQuestionTitle = "Tout vider sur le plateau ?",
        boxOpenQuestionBody = "La boîte est ouverte. Voulez-vous déposer toutes ses pièces maintenant ou les sortir une par une ?",
        dumpAllBtn = "Tout vider",
        oneByOneBtn = "Une par une",
        dragBoxHint = "Déplacer la boîte",
        doneBadge = "Fait",
        pendingBadge = "À faire",
        allFilterLabel = "Tous",
        pendingFilterLabel = "À faire",
        doneFilterLabel = "Faits",
        kidsSectionTitle = "Espace Enfants · Dès 3 ans",
        kidsFilterLabel = "Enfants 3+",
        kidsAgeTag = "3+ ans · 4–9 pièces"
    ).apply { langCode = "fr" }

    AppLanguage.DE -> AppStrings(
        appTitle = "EdgeFirst Puzzle",
        proEdition = "Pro-Edition · Werbefrei",
        freeEdition = "Free-Version",
        proBadge = "PRO",
        goPro = "Pro holen",
        tabOffline = "Offline-Paket",
        tabGalleryHd = "HD-Galerie (+1000)",
        dailyBtn = "Täglich",
        onlineBtn = "Online",
        codeBtn = "Code",
        photoBtn = "Foto",
        settingsBtn = "Einstellungen",
        searchHint = "Monumente, Brunnen, Brücken, Strände suchen...",
        exploreCollectionsTitle = "Ikonische Sammlungen",
        backToCollections = "Sammlungen",
        dailyHeroTitle = "Welt-Tagesrätsel",
        dailyHeroSubtitle = "Jeden Tag dasselbe Puzzle für alle",
        playDailyNow = "Heute spielen",
        rankingBtn = "Rangliste",
        streakLabel = "Serie",
        savedGameTitle = "Gespeichertes Spiel",
        continueBtn = "Fortsetzen",
        discardBtn = "Verwerfen",
        loadingGallery = "HD-Galerie wird geladen...",
        retryBtn = "Erneut versuchen",
        loadMoreBtn = "Mehr laden (+50)",
        loadingMoreBtn = "Lädt...",
        settingsTitle = "Einstellungen",
        languageSectionTitle = "Sprache",
        soundSectionTitle = "ASMR-Soundeffekte",
        soundSectionSubtitle = "Sanfte Töne beim Greifen & Einrasten",
        playerNameLabel = "Dein Spielername",
        closeBtn = "Schließen",
        difficultyTitle = "Schwierigkeit",
        cutStyleTitle = "Schnittstil",
        boardThemeTitle = "Hintergrund",
        ghostGuideTitle = "Hintergrundbild",
        ghostGuideSubtitle = "Schwache Vorlage anzeigen",
        rotationTitle = "Drehung (90°)",
        rotationSubtitle = "Tippe auf ein Teil zum Drehen",
        shareCodeBtn = "Code teilen",
        shareCodeCopiedPrefix = "Code kopiert:",
        playPiecesBtn = "Spielen",
        backBtn = "Zurück",
        edgesLabel = "Ränder",
        viewAllLabel = "Ansehen",
        boxesLabel = "Boxen",
        groupLabel = "Gruppe",
        dragGroupLabel = "Gruppe ziehen",
        sortColorLabel = "Farbe",
        lidLabel = "Vorlage",
        magnifierLabel = "Lupe",
        scatterToBoardLabel = "Aufs Feld legen",
        closeBoxDesc = "Box schließen",
        emptyBoxHint = "Leere Box — Teile hierher ziehen",
        dropHereHint = "Hier ablegen",
        dropInEdges = "In Ränder ablegen",
        dropInBox = "In Box ablegen",
        sortedByColorMsg = "5 Boxen nach Farbe sortiert",
        completedTitle = "Puzzle gelöst!",
        chooseAnotherBtn = "Anderes Puzzle",
        playAgainBtn = "Nochmal",
        watchTimelapseBtn = "Time-Lapse ansehen",
        onlineTitle = "Online-Mehrspieler",
        versusTab = "1 vs 1",
        coopTab = "Koop (2-4)",
        yourNameLabel = "Dein Name",
        findRivalBtn = "Gegner suchen",
        createPrivateRoomBtn = "1v1-Raum erstellen",
        createCoopRoomBtn = "Koop-Raum erstellen",
        joinBtn = "Beitreten",
        enterCodeTitle = "Puzzle per Code öffnen",
        openPuzzleBtn = "Öffnen",
        waitingPlayersLabel = "Warte auf Spieler...",
        openLidHint = "Verschieben",
        boxOpenQuestionTitle = "Alle Teile ausleeren?",
        boxOpenQuestionBody = "Die Box ist offen. Möchtest du alle Teile aufs Brett legen oder sie einzeln herausziehen?",
        dumpAllBtn = "Alle ausleeren",
        oneByOneBtn = "Einzeln",
        dragBoxHint = "Box verschieben",
        doneBadge = "Fertig",
        pendingBadge = "Offen",
        allFilterLabel = "Alle",
        pendingFilterLabel = "Offen",
        doneFilterLabel = "Fertig",
        kidsSectionTitle = "Kinderzone · Ab 3 Jahren",
        kidsFilterLabel = "Kinder 3+",
        kidsAgeTag = "Ab 3 J. · 4–9 Teile"
    ).apply { langCode = "de" }

    AppLanguage.PT -> AppStrings(
        appTitle = "EdgeFirst Puzzle",
        proEdition = "Edição Pro · Sem anúncios",
        freeEdition = "Versão Gratuita",
        proBadge = "PRO",
        goPro = "Ser Pro",
        tabOffline = "Pack Offline",
        tabGalleryHd = "Galeria HD (+1000)",
        dailyBtn = "Desafio",
        onlineBtn = "Online",
        codeBtn = "Código",
        photoBtn = "Foto",
        settingsBtn = "Ajustes",
        searchHint = "Procurar monumentos, fontes, pontes, praias...",
        exploreCollectionsTitle = "Explorar coleções icónicas",
        backToCollections = "Coleções",
        dailyHeroTitle = "Desafio Diário Mundial",
        dailyHeroSubtitle = "Mesmo puzzle para todos todos os dias",
        playDailyNow = "Jogar hoje",
        rankingBtn = "Ranking",
        streakLabel = "Série",
        savedGameTitle = "Jogo guardado",
        continueBtn = "Continuar",
        discardBtn = "Descartar",
        loadingGallery = "A carregar galeria HD...",
        retryBtn = "Tentar novamente",
        loadMoreBtn = "Carregar mais (+50)",
        loadingMoreBtn = "A carregar...",
        settingsTitle = "Ajustes",
        languageSectionTitle = "Idioma da aplicação",
        soundSectionTitle = "Sons táteis ASMR",
        soundSectionSubtitle = "Toque suave ao pegar, guardar e encaixar",
        playerNameLabel = "O teu nome",
        closeBtn = "Fechar",
        difficultyTitle = "Dificuldade",
        cutStyleTitle = "Estilo de corte",
        boardThemeTitle = "Fundo do tabuleiro",
        ghostGuideTitle = "Guia visual",
        ghostGuideSubtitle = "Mostra imagem ténue de fundo",
        rotationTitle = "Rotação de peças (90°)",
        rotationSubtitle = "Toca numa peça para rodar",
        shareCodeBtn = "Partilhar código",
        shareCodeCopiedPrefix = "Código copiado:",
        playPiecesBtn = "Jogar",
        backBtn = "Voltar",
        edgesLabel = "Bordas",
        viewAllLabel = "Ver",
        boxesLabel = "Caixas",
        groupLabel = "Grupo",
        dragGroupLabel = "Arrastar grupo",
        sortColorLabel = "Cor",
        lidLabel = "Tampa",
        magnifierLabel = "Lupa",
        scatterToBoardLabel = "Pôr no tabuleiro",
        closeBoxDesc = "Fechar caixa",
        emptyBoxHint = "Caixa vazia — arrasta peças para aqui",
        dropHereHint = "Soltar aqui",
        dropInEdges = "Soltar em Bordas",
        dropInBox = "Soltar na Caixa",
        sortedByColorMsg = "5 caixas ordenadas por cor",
        completedTitle = "Puzzle concluído!",
        chooseAnotherBtn = "Escolher outro",
        playAgainBtn = "Jogar de novo",
        watchTimelapseBtn = "Ver Time-Lapse",
        onlineTitle = "Multijogador Online",
        versusTab = "1 vs 1",
        coopTab = "Cooperativo (2-4)",
        yourNameLabel = "O teu nome",
        findRivalBtn = "Procurar rival",
        createPrivateRoomBtn = "Criar sala 1v1",
        createCoopRoomBtn = "Criar sala coop",
        joinBtn = "Entrar",
        enterCodeTitle = "Abrir por código",
        openPuzzleBtn = "Abrir",
        waitingPlayersLabel = "À espera de jogadores...",
        openLidHint = "Arrastar tampa",
        boxOpenQuestionTitle = "Deitar todas as peças?",
        boxOpenQuestionBody = "A caixa está aberta. Queres deitar todas as peças no tabuleiro ou tirá-las uma a uma?",
        dumpAllBtn = "Deitar todas",
        oneByOneBtn = "Uma a uma",
        dragBoxHint = "Arrastar caixa",
        doneBadge = "Feito",
        pendingBadge = "Pendente",
        allFilterLabel = "Todos",
        pendingFilterLabel = "Pendentes",
        doneFilterLabel = "Feitos",
        kidsSectionTitle = "Zona Infantil · 3+ anos",
        kidsFilterLabel = "Crianças 3+",
        kidsAgeTag = "3+ anos · 4–9 peças"
    ).apply { langCode = "pt" }

    AppLanguage.IT -> AppStrings(
        appTitle = "EdgeFirst Puzzle",
        proEdition = "Edizione Pro · Senza pubblicità",
        freeEdition = "Versione Gratuita",
        proBadge = "PRO",
        goPro = "Passa a Pro",
        tabOffline = "Pack Offline",
        tabGalleryHd = "Galleria HD (+1000)",
        dailyBtn = "Sfida",
        onlineBtn = "Online",
        codeBtn = "Codice",
        photoBtn = "Foto",
        settingsBtn = "Impostazioni",
        searchHint = "Cerca monumenti, fontane, ponti, spiagge...",
        exploreCollectionsTitle = "Esplora collezioni iconiche",
        backToCollections = "Collezioni",
        dailyHeroTitle = "Sfida Quotidiana Mondiale",
        dailyHeroSubtitle = "Lo stesso puzzle per tutti ogni giorno",
        playDailyNow = "Gioca oggi",
        rankingBtn = "Classifica",
        streakLabel = "Serie",
        savedGameTitle = "Partita salvata",
        continueBtn = "Continua",
        discardBtn = "Elimina",
        loadingGallery = "Caricamento galleria HD...",
        retryBtn = "Riprova",
        loadMoreBtn = "Carica altre (+50)",
        loadingMoreBtn = "Caricamento...",
        settingsTitle = "Impostazioni",
        languageSectionTitle = "Lingua dell'app",
        soundSectionTitle = "Suoni tattili ASMR",
        soundSectionSubtitle = "Feedback audio morbido su presa e incastro",
        playerNameLabel = "Il tuo nome",
        closeBtn = "Chiudi",
        difficultyTitle = "Difficoltà",
        cutStyleTitle = "Stile di taglio",
        boardThemeTitle = "Sfondo tavolo",
        ghostGuideTitle = "Guida visiva",
        ghostGuideSubtitle = "Mostra immagine tenue sullo sfondo",
        rotationTitle = "Rotazione pezzi (90°)",
        rotationSubtitle = "Tocca un pezzo per ruotarlo",
        shareCodeBtn = "Condividi codice",
        shareCodeCopiedPrefix = "Codice copiato:",
        playPiecesBtn = "Gioca",
        backBtn = "Indietro",
        edgesLabel = "Bordi",
        viewAllLabel = "Vedi",
        boxesLabel = "Scatole",
        groupLabel = "Gruppo",
        dragGroupLabel = "Trascina gruppo",
        sortColorLabel = "Colore",
        lidLabel = "Coperchio",
        magnifierLabel = "Lente",
        scatterToBoardLabel = "Metti sul tavolo",
        closeBoxDesc = "Chiudi scatola",
        emptyBoxHint = "Scatola vuota — trascina i pezzi qui",
        dropHereHint = "Rilascia qui",
        dropInEdges = "Rilascia in Bordi",
        dropInBox = "Rilascia in Scatola",
        sortedByColorMsg = "5 scatole ordinate per colore",
        completedTitle = "Puzzle completato!",
        chooseAnotherBtn = "Altro puzzle",
        playAgainBtn = "Gioca ancora",
        watchTimelapseBtn = "Guarda Time-Lapse",
        onlineTitle = "Multigiocatore Online",
        versusTab = "1 vs 1",
        coopTab = "Cooperativo (2-4)",
        yourNameLabel = "Il tuo nome",
        findRivalBtn = "Trova avversario",
        createPrivateRoomBtn = "Crea stanza 1v1",
        createCoopRoomBtn = "Crea stanza coop",
        joinBtn = "Entra",
        enterCodeTitle = "Apri con codice",
        openPuzzleBtn = "Apri",
        waitingPlayersLabel = "In attesa di giocatori...",
        openLidHint = "Sposta",
        boxOpenQuestionTitle = "Svuotare tutti i pezzi?",
        boxOpenQuestionBody = "La scatola è aperta. Vuoi mettere tutti i pezzi sul tavolo o estrarli uno alla volta?",
        dumpAllBtn = "Metti tutti",
        oneByOneBtn = "Uno alla volta",
        dragBoxHint = "Sposta scatola",
        doneBadge = "Fatto",
        pendingBadge = "Da fare",
        allFilterLabel = "Tutti",
        pendingFilterLabel = "Da fare",
        doneFilterLabel = "Fatti",
        kidsSectionTitle = "Area Bambini · Dai 3 anni",
        kidsFilterLabel = "Bambini 3+",
        kidsAgeTag = "3+ anni · 4–9 pezzi"
    ).apply { langCode = "it" }
}

val LocalAppLanguage = compositionLocalOf { AppLanguage.EN }
val LocalAppStrings = compositionLocalOf { stringsFor(AppLanguage.EN) }
