package com.example.puzzle

import com.example.puzzle.data.MuseumRepository
import com.example.puzzle.data.PaintingCatalog
import com.example.puzzle.i18n.AppLanguage
import com.example.puzzle.i18n.stringsFor
import com.example.puzzle.model.Painting
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class GalleryAndDailyTest {

    @Test
    fun dailyChallengeRotatesEverySingleDayWithoutRepeatsInCycle() {
        val poolSize = PaintingCatalog.dailyPool.size
        assertTrue(poolSize >= 30, "Daily pool should contain all non-kids artworks")

        val seenIds = mutableSetOf<String>()
        var prevId: String? = null
        // Check 36 consecutive days across Dec 2026 -> Jan 2027 (including year rollover)
        val dates = (1..31).map { "2026-12-${it.toString().padStart(2, '0')}" } +
            (1..5).map { "2027-01-${it.toString().padStart(2, '0')}" }

        for (dateKey in dates.take(poolSize)) {
            val painting = PaintingCatalog.dailyPaintingForDate(dateKey)
            assertFalse(painting.id.startsWith("kids_"), "Daily puzzle should not pick a kids artwork: ${painting.id}")
            assertTrue(painting.drawableRes != null, "Daily puzzle must always have a crisp local drawable")
            assertNotEquals(prevId, painting.id, "Consecutive days must never repeat the same daily background")
            assertTrue(seenIds.add(painting.id), "No repeat allowed inside a full $poolSize-day cycle (dup on $dateKey: ${painting.id})")
            prevId = painting.id
        }
        assertEquals(poolSize, seenIds.size)
    }

    @Test
    fun categoryFiltersBlockHomonymsAndKeepTrueMatches() {
        // Animals: block Leopard 2 tanks, allow real leopards & elephants
        assertFalse(MuseumRepository.isTitleAllowedForCollection("Leopard 2A6 Main Battle Tank", "wiki_animals"))
        assertTrue(MuseumRepository.isTitleAllowedForCollection("Panthera pardus in Serengeti", "wiki_animals"))

        // Aurora: block Russian cruiser Aurora & Aurora Colorado, allow real northern lights
        assertFalse(MuseumRepository.isTitleAllowedForCollection("Cruiser Aurora Saint Petersburg", "wiki_aurora"))
        assertFalse(MuseumRepository.isTitleAllowedForCollection("Aurora Colorado downtown skyline", "wiki_aurora"))
        assertTrue(MuseumRepository.isTitleAllowedForCollection("Aurora borealis over Iceland", "wiki_aurora"))

        // Castles: block Newcastle city & Himeji (belongs to Japan), allow Neuschwanstein
        assertFalse(MuseumRepository.isTitleAllowedForCollection("Newcastle upon Tyne bridge", "castles_palaces"))
        assertFalse(MuseumRepository.isTitleAllowedForCollection("Himeji Castle Japan autumn", "castles_palaces"))
        assertTrue(MuseumRepository.isTitleAllowedForCollection("Neuschwanstein Castle Bavaria", "castles_palaces"))
        assertTrue(MuseumRepository.isTitleAllowedForCollection("Himeji Castle Japan autumn", "wiki_japan"))

        // Ships: block Frigatebird, allow tall ship & lighthouse
        assertFalse(MuseumRepository.isTitleAllowedForCollection("Magnificent Frigatebird in flight", "wiki_ships"))
        assertTrue(MuseumRepository.isTitleAllowedForCollection("Landsort Lighthouse sunset", "wiki_ships"))

        // Mountains: block Bernina sewing machine, allow Matterhorn
        assertFalse(MuseumRepository.isTitleAllowedForCollection("Bernina sewing machine 1970", "wiki_mountains"))
        assertTrue(MuseumRepository.isTitleAllowedForCollection("Matterhorn reflection Riffelsee", "wiki_mountains"))

        // Beaches: block Strand London street, allow Maldives beach
        assertFalse(MuseumRepository.isTitleAllowedForCollection("The Strand London street view", "wiki_beaches"))
        assertTrue(MuseumRepository.isTitleAllowedForCollection("Maldives tropical beach lagoon", "wiki_beaches"))

        // Monuments vs Fountains cross-category exclusivity
        assertFalse(MuseumRepository.isTitleAllowedForCollection("Trevi Fountain Rome", "monuments_iconic"))
        assertTrue(MuseumRepository.isTitleAllowedForCollection("Trevi Fountain Rome", "fountains_iconic"))
    }

    @Test
    fun deduplicationBlocksSameSeriesClonesAndCrossCollectionDuplicates() {
        fun fakePainting(id: String, title: String, url: String) = Painting(
            id = id,
            title = title,
            artist = "Test",
            year = "2026",
            museum = "Test",
            style = "HD",
            description = "",
            thumbnailUrl = url,
            imageUrl = url
        )

        val raw = listOf(
            fakePainting("wiki_1", "Bugatti Veyron 16.4 Frontansicht 2012", "https://upload.wikimedia.org/a.jpg"),
            fakePainting("wiki_2", "Bugatti Veyron 16.4 Heckansicht 2014", "https://upload.wikimedia.org/b.jpg"),
            fakePainting("wiki_3", "Ferrari F40 at Monza", "https://upload.wikimedia.org/c.jpg"),
            fakePainting("wiki_4", "Ferrari F40 at Imola", "https://upload.wikimedia.org/d.jpg"),
            fakePainting("wiki_5", "Ferrari F40 at Silverstone", "https://upload.wikimedia.org/e.jpg"),
            fakePainting("wiki_6", "Porsche 911 GT3 RS", "https://upload.wikimedia.org/c.jpg") // duplicate URL!
        )

        val deduped = MuseumRepository.deduplicatePaintings(
            items = raw,
            collectionId = "test_col_a",
            maxPerSubjectStem = 2,
            enforceGlobalOwnership = true
        )
        // wiki_1 & wiki_2 collapse into 1 seriesKey ("bugatti veyron"); wiki_3 & wiki_4 allowed (cap 2 on "ferrari f40"), wiki_5 capped, wiki_6 duplicate URL!
        assertEquals(listOf("wiki_1", "wiki_3", "wiki_4"), deduped.map { it.id })

        // Cross-collection ownership: wiki_1 must NOT appear in a second collection
        val colB = MuseumRepository.deduplicatePaintings(
            items = listOf(
                fakePainting("wiki_1", "Bugatti Veyron 16.4 Frontansicht 2012", "https://upload.wikimedia.org/a.jpg"),
                fakePainting("wiki_99", "Ducati Panigale V4", "https://upload.wikimedia.org/z.jpg")
            ),
            collectionId = "test_col_b",
            maxPerSubjectStem = 2,
            enforceGlobalOwnership = true
        )
        assertEquals(listOf("wiki_99"), colB.map { it.id })
    }

    @Test
    fun allCollectionsHaveNonBlankSafeQueriesAndPassFilters() {
        assertEquals(27, com.example.puzzle.model.WorldCollections.size)
        for (col in com.example.puzzle.model.WorldCollections) {
            assertTrue(col.searchQuery.isNotBlank(), "Empty searchQuery for ${col.id}")
            assertTrue(
                col.searchQuery.length <= 210,
                "Query too long for Wikimedia CirrusSearch NFA (${col.id}: ${col.searchQuery.length} chars)"
            )
        }
        assertTrue(MuseumRepository.isTitleAllowedForCollection("Golden Gate Bridge sunset", "bridges_iconic"))
        assertTrue(MuseumRepository.isTitleAllowedForCollection("Aurora borealis Iceland", "wiki_aurora"))
        assertTrue(MuseumRepository.isTitleAllowedForCollection("Catedral de Burgos", "wiki_cathedrals"))
        assertTrue(MuseumRepository.isTitleAllowedForCollection("Ferrari 488 GTB", "wiki_cars"))
        assertTrue(MuseumRepository.isTitleAllowedForCollection("Orion Nebula Hubble", "nasa_space"))
    }

    @Test
    fun shareRateAndExitStringsExistInAllElevenLanguages() {
        assertEquals(11, AppLanguage.entries.size, "Expected all 11 supported languages")
        for (lang in AppLanguage.entries) {
            val s = stringsFor(lang)
            assertTrue(s.shareAppTitle.isNotBlank(), "shareAppTitle blank for $lang")
            assertTrue(s.shareAppSubtitle.isNotBlank(), "shareAppSubtitle blank for $lang")
            assertTrue(
                s.shareAppMessage.contains("com.edgefirst.puzzle"),
                "shareAppMessage missing package link for $lang: ${s.shareAppMessage}"
            )
            assertTrue(s.shareCopiedMsg.isNotBlank(), "shareCopiedMsg blank for $lang")
            assertTrue(s.rateAppTitle.isNotBlank(), "rateAppTitle blank for $lang")
            assertTrue(s.rateAppSubtitle.isNotBlank(), "rateAppSubtitle blank for $lang")
            assertTrue(s.ratePlayStoreBtn.isNotBlank(), "ratePlayStoreBtn blank for $lang")
            assertTrue(s.sendFeedbackBtn.isNotBlank(), "sendFeedbackBtn blank for $lang")
            assertTrue(s.feedbackPlaceholder.isNotBlank(), "feedbackPlaceholder blank for $lang")
            assertTrue(s.feedbackSentMsg.isNotBlank(), "feedbackSentMsg blank for $lang")
            assertTrue(s.exitPuzzleTitle.isNotBlank(), "exitPuzzleTitle blank for $lang")
            assertTrue(s.exitPuzzleBody.isNotBlank(), "exitPuzzleBody blank for $lang")
            assertTrue(s.stayPlayingBtn.isNotBlank(), "stayPlayingBtn blank for $lang")
            assertTrue(s.exitBtn.isNotBlank(), "exitBtn blank for $lang")
            assertTrue(s.exitAppTitle.isNotBlank(), "exitAppTitle blank for $lang")
            assertTrue(s.exitAppBody.isNotBlank(), "exitAppBody blank for $lang")
            assertTrue(s.cancelBtn.isNotBlank(), "cancelBtn blank for $lang")
        }
    }
}
