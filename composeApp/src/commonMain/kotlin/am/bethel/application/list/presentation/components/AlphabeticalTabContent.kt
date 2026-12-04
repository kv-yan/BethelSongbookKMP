package am.bethel.application.list.presentation.components

import am.bethel.application.common.domain.model.Song
import am.bethel.application.common.domain.model.getDisplayTitle
import am.bethel.application.common.presentation.components.ui.FontBold
import am.bethel.application.common.presentation.components.ui.FontRegular
import am.bethel.application.settings.domain.model.AppTheme
import am.bethel.application.common.presentation.components.ui.Shape16
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bethelsongbookkmp.composeapp.generated.resources.Res
import bethelsongbookkmp.composeapp.generated.resources.no_song_found
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

private val ARMENIAN_ALPHABET = listOf(
    'Ա', 'Բ', 'Գ', 'Դ', 'Ե', 'Զ', 'Է', 'Ը', 'Թ', 'Ժ', 'Ի', 'Լ', 'Խ', 'Ծ', 'Կ',
    'Հ', 'Ձ', 'Ղ', 'Ճ', 'Մ', 'Յ', 'Ն', 'Շ', 'Ո', 'Չ', 'Պ', 'Ջ', 'Ռ', 'Ս', 'Վ',
    'Տ', 'Ր', 'Ց', 'Փ', 'Ք', 'Օ', 'Ֆ',
)

@Composable
fun AlphabeticalTabContent(
    groups: List<Pair<Char, List<Song>>>,
    availableLetters: Set<Char>,
    isSearchActive: Boolean,
    appTheme: AppTheme,
    onSongClick: (Song) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val letterIndices = remember(groups) {
        var idx = 0
        buildMap {
            for ((letter, songs) in groups) {
                put(letter, idx)
                idx += 1 + songs.size
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (groups.isEmpty()) {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                text = stringResource(Res.string.no_song_found),
                style = TextStyle(
                    fontFamily = FontRegular(),
                    fontSize = 16.sp,
                    color = appTheme.secondaryTextColor,
                    textAlign = TextAlign.Center,
                ),
            )
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(end = if (isSearchActive) 0.dp else 28.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                for ((letter, songs) in groups) {
                    stickyHeader(key = "header_$letter") {
                        Text(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(appTheme.backgroundColor)
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            text = letter.toString(),
                            style = TextStyle(
                                fontFamily = FontBold(),
                                fontSize = 18.sp,
                                color = appTheme.primaryColor,
                            ),
                        )
                    }
                    items(songs, key = { it.id }) { song ->
                        AlphabeticalSongRow(
                            song = song,
                            appTheme = appTheme,
                            onClick = onSongClick,
                        )
                    }
                }
            }
        }

        if (!isSearchActive) {
            AlphabetRail(
                availableLetters = availableLetters,
                appTheme = appTheme,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .padding(end = 2.dp),
                onLetterClick = { letter ->
                    letterIndices[letter]?.let { idx ->
                        scope.launch { listState.animateScrollToItem(idx) }
                    }
                },
            )
        }
    }
}

@Composable
private fun AlphabeticalSongRow(
    song: Song,
    appTheme: AppTheme,
    onClick: (Song) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 3.dp)
            .background(appTheme.backgroundColor, Shape16)
            .border(0.5.dp, appTheme.unfocusedColor, Shape16)
            .clip(Shape16)
            .clickable { onClick(song) }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp),
            text = song.getDisplayTitle(),
            style = TextStyle(
                fontFamily = FontRegular(),
                fontSize = 17.sp,
                color = appTheme.primaryTextColor,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        Box(
            modifier = Modifier
                .background(appTheme.primaryColor, RoundedCornerShape(50))
                .padding(horizontal = 8.dp, vertical = 3.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = song.songNumber,
                style = TextStyle(
                    fontFamily = FontBold(),
                    fontSize = 12.sp,
                    color = Color.White,
                ),
            )
        }
    }
}

@Composable
private fun AlphabetRail(
    availableLetters: Set<Char>,
    appTheme: AppTheme,
    onLetterClick: (Char) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    Column(
        modifier = modifier
            .verticalScroll(scrollState)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ARMENIAN_ALPHABET.forEach { letter ->
            val hasData = letter in availableLetters
            Text(
                modifier = Modifier
                    .padding(horizontal = 4.dp, vertical = 1.dp)
                    .then(
                        if (hasData) {
                            Modifier
                                .clickable { onLetterClick(letter) }
                                .semantics { contentDescription = letter.toString() }
                        } else Modifier
                    ),
                text = letter.toString(),
                style = TextStyle(
                    fontFamily = FontBold(),
                    fontSize = 12.sp,
                    color = if (hasData) appTheme.primaryColor else appTheme.unfocusedColor.copy(alpha = 0.4f),
                    textAlign = TextAlign.Center,
                ),
            )
        }
    }
}