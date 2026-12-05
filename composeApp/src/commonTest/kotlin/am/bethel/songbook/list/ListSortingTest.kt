package am.bethel.songbook.list

import am.bethel.application.common.domain.model.Song
import am.bethel.application.common.domain.model.getDisplayTitle
import am.bethel.application.common.domain.model.getTitleFirstLetter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ListSortingTest {

    private fun song(id: Int, number: String, words: String) =
        Song(id = id, songNumber = number, songWords = words)

    // ── getDisplayTitle ──────────────────────────────────────────────────────

    @Test
    fun getDisplayTitle_returnsTextAfterVerseMarker() {
        val s = song(1, "1", "1. First line title\nSecond line")
        assertEquals("First line title", s.getDisplayTitle())
    }

    @Test
    fun getDisplayTitle_stripsLeadingWhitespaceAroundMarker() {
        val s = song(2, "2", "  1.  Trimmed title  \nAnother line")
        assertEquals("Trimmed title", s.getDisplayTitle())
    }

    @Test
    fun getDisplayTitle_fallsBackToFirstNonEmptyLine_whenNoVerseMarker() {
        val words = "\n\nSong without verse marker"
        val s = song(3, "5", words)
        assertEquals("Song without verse marker", s.getDisplayTitle())
    }

    @Test
    fun getDisplayTitle_fallsBackToSongNumber_whenWordsBlank() {
        val s = song(4, "42", "   \n  \n  ")
        assertEquals("42", s.getDisplayTitle())
    }

    // ── Alphabetical sorting ─────────────────────────────────────────────────

    @Test
    fun songs_sortedAlphabetically_byDisplayTitle() {
        // Armenian Unicode: Ա=U+0531, Բ=U+0532, Փ=U+054A — ascending order Ա < Բ < Փ
        val songs = listOf(
            song(1, "10", "1. Պ song"),  // Փ
            song(2, "20", "1. Ա song"),  // Ա
            song(3, "30", "1. Բ song"),  // Բ
        )
        val sorted = songs.sortedBy { it.getDisplayTitle() }
        assertEquals("20", sorted[0].songNumber) // Ա first
        assertEquals("30", sorted[1].songNumber) // Բ second
        assertEquals("10", sorted[2].songNumber) // Փ last
    }

    // ── Letter grouping ──────────────────────────────────────────────────────

    @Test
    fun getTitleFirstLetter_returnsFirstLetterOfDisplayTitle() {
        val s = song(1, "1", "1. Աbc")  // Ա
        assertEquals('Ա', s.getTitleFirstLetter())
    }

    @Test
    fun getTitleFirstLetter_skipsLeadingNonLetters() {
        val s = song(1, "1", "1.  Աbc")  // spaces before Ա
        assertEquals('Ա', s.getTitleFirstLetter())
    }

    @Test
    fun songs_groupedByFirstLetter_producesCorrectGroups() {
        val songs = listOf(
            song(1, "1", "1. Ա first"),   // Ա
            song(2, "2", "1. Ա second"),  // Ա
            song(3, "3", "1. Բ third"),   // Բ
        )
        val grouped = songs.groupBy { it.getTitleFirstLetter() }
        assertEquals(2, grouped.size)
        assertEquals(2, grouped['Ա']?.size)
        assertEquals(1, grouped['Բ']?.size)
    }

    // ── Search filtering ─────────────────────────────────────────────────────

    private fun filter(songs: List<Song>, query: String): List<Song> {
        if (query.isBlank()) return songs
        return songs.filter { song ->
            song.songNumber.startsWith(query) ||
                    song.getDisplayTitle().contains(query, ignoreCase = true)
        }
    }

    @Test
    fun filter_returnsAll_whenQueryBlank() {
        val songs = listOf(song(1, "1", "First"), song(2, "2", "Second"))
        assertEquals(2, filter(songs, "").size)
    }

    @Test
    fun filter_matchesByNumberPrefix() {
        val songs = listOf(
            song(1, "15", "1. Alpha"),
            song(2, "150", "1. Beta"),
            song(3, "200", "1. Gamma"),
        )
        val result = filter(songs, "15")
        assertEquals(2, result.size)
        assertTrue(result.any { it.songNumber == "15" })
        assertTrue(result.any { it.songNumber == "150" })
    }

    @Test
    fun filter_matchesByTitleContains_caseInsensitive() {
        val songs = listOf(
            song(1, "1", "1. Hello World"),
            song(2, "2", "1. Goodbye"),
            song(3, "3", "1. HELLO again"),
        )
        val result = filter(songs, "hello")
        assertEquals(2, result.size)
    }

    @Test
    fun filter_noMatch_returnsEmpty() {
        val songs = listOf(song(1, "1", "1. Alpha"), song(2, "2", "1. Beta"))
        assertTrue(filter(songs, "xyz").isEmpty())
    }

    // ── Jump to nearest higher number ────────────────────────────────────────

    @Test
    fun jumpIndex_findsExactTargetNumber() {
        val songs = listOf(
            song(1, "100", "A"),
            song(2, "200", "B"),
            song(3, "300", "C"),
        )
        val idx = songs.indexOfFirst { (it.songNumber.toIntOrNull() ?: 0) >= 200 }
        assertEquals(1, idx)
    }

    @Test
    fun jumpIndex_findsNearestHigher_whenExactMissing() {
        val songs = listOf(
            song(1, "100", "A"),
            song(2, "201", "B"),
            song(3, "305", "C"),
        )
        val idx = songs.indexOfFirst { (it.songNumber.toIntOrNull() ?: 0) >= 200 }
        assertEquals(1, idx) // 201 is nearest >= 200
    }

    @Test
    fun jumpIndex_returnsMinusOne_whenNoSongMeetsTarget() {
        val songs = listOf(song(1, "100", "A"), song(2, "200", "B"))
        val idx = songs.indexOfFirst { (it.songNumber.toIntOrNull() ?: 0) >= 500 }
        assertEquals(-1, idx)
    }

    @Test
    fun songsByNumber_sortedAscending() {
        val songs = listOf(
            song(3, "300", "C"),
            song(1, "100", "A"),
            song(2, "200", "B"),
        )
        val sorted = songs.sortedBy { it.songNumber.toIntOrNull() ?: Int.MAX_VALUE }
        assertEquals(listOf("100", "200", "300"), sorted.map { it.songNumber })
    }
}