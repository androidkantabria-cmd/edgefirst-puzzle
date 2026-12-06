package com.example.puzzle.data

import com.example.puzzle.model.Painting
import puzzle.composeapp.generated.resources.Res
import puzzle.composeapp.generated.resources.painting_great_wave
import puzzle.composeapp.generated.resources.painting_las_meninas
import puzzle.composeapp.generated.resources.painting_mona_lisa
import puzzle.composeapp.generated.resources.painting_pearl_earring
import puzzle.composeapp.generated.resources.painting_starry_night
import puzzle.composeapp.generated.resources.painting_the_kiss
import puzzle.composeapp.generated.resources.painting_the_scream
import puzzle.composeapp.generated.resources.painting_water_lilies

object PaintingCatalog {
    val paintings: List<Painting> = listOf(
        Painting(
            id = "starry_night_rhone",
            title = "Noche estrellada sobre el Ródano",
            artist = "Vincent van Gogh",
            year = "1888",
            museum = "Museo de Orsay, París",
            style = "Postimpresionismo",
            description = "Reflejos dorados de las luces de gas sobre el río Ródano bajo un cielo estrellado profundo.",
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
            drawableRes = Res.drawable.painting_the_scream,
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
            drawableRes = Res.drawable.painting_las_meninas,
            isUnlockedByDefault = false
        )
    )
}
