package am.bethel.application.list.presentation

import am.bethel.application.common.presentation.components.inputFeald.AppInputField
import am.bethel.application.list.presentation.components.AlphabeticalTabContent
import am.bethel.application.list.presentation.components.ByNumberTabContent
import am.bethel.application.list.presentation.components.ListTabSelector
import am.bethel.application.settings.domain.model.AppTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import bethelsongbookkmp.composeapp.generated.resources.Res
import bethelsongbookkmp.composeapp.generated.resources.enter_number
import bethelsongbookkmp.composeapp.generated.resources.search
import bethelsongbookkmp.composeapp.generated.resources.search_by_words
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@Composable
fun ListScreen(
    modifier: Modifier = Modifier,
    appTheme: AppTheme,
    viewModel: ListViewModel = koinInject(),
    navigateToDetails: (Int) -> Unit,
) {
    val selectedTab by viewModel.selectedTab.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val alphabeticalGroups by viewModel.alphabeticalGroups.collectAsState()
    val songsByNumber by viewModel.songsByNumber.collectAsState()
    val availableLetters by viewModel.availableLetters.collectAsState()
    val isSearchActive = searchQuery.isNotEmpty()
    val isNumberTab = selectedTab == 0

    val navigateToSong: (Int) -> Unit = { songNumber ->
        viewModel.setSearchQuery("")
        navigateToDetails(songNumber)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = appTheme.backgroundColor,
        contentWindowInsets = WindowInsets.statusBars,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(top = 8.dp),
        ) {
            AppInputField(
                modifier = Modifier.fillMaxWidth(),
                label = stringResource(if (isNumberTab) Res.string.enter_number else Res.string.search_by_words),
                searchQuery = searchQuery,
                appTheme = appTheme,
                onValueChange = viewModel::setSearchQuery,
                trailingIcon = if (isNumberTab) {
                    {
                        val validNumber = searchQuery.toIntOrNull()?.takeIf { it in 1..1000 }
                        TextButton(
                            enabled = validNumber != null,
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = if (validNumber != null) appTheme.primaryColor else appTheme.unfocusedColor,
                                disabledContentColor = appTheme.unfocusedColor,
                            ),
                            onClick = { validNumber?.let { navigateToSong(it) } },
                        ) {
                            Text(stringResource(Res.string.search))
                        }
                    }
                } else null,
                keyboardOptions = KeyboardOptions.Default.copy(
                    imeAction = if (isNumberTab) ImeAction.Go else ImeAction.Done,
                    keyboardType = if (isNumberTab) KeyboardType.Number else KeyboardType.Text,
                ),
                keyboardActions = KeyboardActions(
                    onGo = {
                        searchQuery.toIntOrNull()
                            ?.takeIf { it in 1..1000 }
                            ?.let { navigateToSong(it) }
                    },
                ),
            )

            ListTabSelector(
                selectedTab = selectedTab,
                onTabSelected = viewModel::selectTab,
                appTheme = appTheme,
            )

            when (selectedTab) {
                0 -> ByNumberTabContent(
                    songs = songsByNumber,
                    isSearchActive = isSearchActive,
                    appTheme = appTheme,
                    onSongClick = { song -> navigateToSong(song.songNumber.toInt()) },
                )
                else -> AlphabeticalTabContent(
                    groups = alphabeticalGroups,
                    availableLetters = availableLetters,
                    isSearchActive = isSearchActive,
                    appTheme = appTheme,
                    onSongClick = { song -> navigateToSong(song.songNumber.toInt()) },
                )
            }
        }
    }
}