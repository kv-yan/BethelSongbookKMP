package am.bethel.application.list.presentation

import am.bethel.application.common.domain.model.Song
import am.bethel.application.common.domain.model.getDisplayTitle
import am.bethel.application.common.domain.model.getTitleFirstLetter
import am.bethel.application.common.domain.repository.SettingsRepository
import am.bethel.application.common.domain.repository.SongRepository
import am.bethel.application.search.domain.usecase.SearchSongByTextUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class ListViewModel(
    private val songRepository: SongRepository,
    private val settingsRepository: SettingsRepository,
    private val searchSongByTextUseCase: SearchSongByTextUseCase
) : KoinComponent {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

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

        combine(_searchQuery, _selectedTab) { query, tab -> query.trim() to tab }
            .distinctUntilChanged()
            .flatMapLatest { (query, tab) ->
                when {
                    query.isEmpty() -> songRepository.getAll()
                    tab == 0 -> songRepository.getAll().map { songs ->
                        songs.filter { it.songNumber.startsWith(query) }
                    }
                    else -> if (query.all { it.isDigit() })
                                songRepository.getAll().map { songs -> songs.filter { it.songNumber.startsWith(query) } }
                            else searchSongByTextUseCase(query)
                }
            }
            .onEach { songs -> updateLists(songs) }
            .launchIn(scope)
    }

    private fun updateLists(songs: List<Song>) {
        _songsByNumber.value = songs.sortedBy { it.songNumber.toIntOrNull() ?: Int.MAX_VALUE }

        val grouped = songs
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
        _searchQuery.value = ""
        _selectedTab.value = index
        scope.launch { settingsRepository.setSelectedTabIndex(index) }
    }
}