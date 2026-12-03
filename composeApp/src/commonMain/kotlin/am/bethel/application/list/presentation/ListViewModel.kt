package am.bethel.application.list.presentation

import am.bethel.application.common.domain.model.Song
import am.bethel.application.common.domain.model.getDisplayTitle
import am.bethel.application.common.domain.model.getTitleFirstLetter
import am.bethel.application.common.domain.repository.SettingsRepository
import am.bethel.application.common.domain.repository.SongRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent

class ListViewModel(
    private val songRepository: SongRepository,
    private val settingsRepository: SettingsRepository,
) : KoinComponent {

    private val scope = CoroutineScope(Dispatchers.IO)

    private val _selectedTab = MutableStateFlow(0)
    val selectedTab = _selectedTab.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _alphabeticalGroups = MutableStateFlow<List<Pair<Char, List<Song>>>>(emptyList())
    val alphabeticalGroups = _alphabeticalGroups.asStateFlow()

    private val _songsByNumber = MutableStateFlow<List<Song>>(emptyList())
    val songsByNumber = _songsByNumber.asStateFlow()

    private val _availableLetters = MutableStateFlow<Set<Char>>(emptySet())
    val availableLetters = _availableLetters.asStateFlow()

    init {
        settingsRepository.selectedTabIndexFlow
            .onEach { _selectedTab.value = it }
            .launchIn(scope)

        combine(songRepository.getAll(), _searchQuery) { songs, query ->
            Pair(songs, query)
        }
            .onEach { (songs, query) -> updateLists(songs, query) }
            .launchIn(scope)
    }

    private fun updateLists(songs: List<Song>, query: String) {
        val filtered = if (query.isBlank()) {
            songs
        } else {
            val q = query.trim()
            songs.filter { song ->
                song.songNumber.startsWith(q) ||
                        song.getDisplayTitle().contains(q, ignoreCase = true)
            }
        }

        _songsByNumber.value = filtered.sortedBy { it.songNumber.toIntOrNull() ?: Int.MAX_VALUE }

        val grouped = filtered
            .sortedBy { it.getDisplayTitle() }
            .groupBy { it.getTitleFirstLetter() }

        _alphabeticalGroups.value = grouped.entries
            .sortedBy { it.key }
            .map { it.key to it.value }

        _availableLetters.value = grouped.keys
    }

    fun setSearchQuery(value: String) {
        _searchQuery.value = value
    }

    fun selectTab(index: Int) {
        _selectedTab.value = index
        scope.launch { settingsRepository.setSelectedTabIndex(index) }
    }
}