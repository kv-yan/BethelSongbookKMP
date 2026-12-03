package am.bethel.application.list.presentation.components

import am.bethel.application.common.domain.model.Song
import am.bethel.application.common.domain.model.getDisplayTitle
import am.bethel.application.common.presentation.components.ui.FontBold
import am.bethel.application.common.presentation.components.ui.FontRegular
import am.bethel.application.settings.domain.model.AppTheme
import am.betel.songbook.common.presentation.ui.theme.Shape10
import am.betel.songbook.common.presentation.ui.theme.Shape16
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bethelsongbookkmp.composeapp.generated.resources.Res
import bethelsongbookkmp.composeapp.generated.resources.no_song_found
import bethelsongbookkmp.composeapp.generated.resources.scroll_to_top
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

private val JUMP_TARGETS = listOf(100, 200, 300, 400, 500, 600, 700, 800, 900, 1000)

@Composable
fun ByNumberTabContent(
    songs: List<Song>,
    isSearchActive: Boolean,
    appTheme: AppTheme,
    onSongClick: (Song) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val jumpIndices = remember(songs) {
        buildMap<Int, Int> {
            if (songs.isNotEmpty()) put(0, 0)
            JUMP_TARGETS.forEach { target ->
                val idx = songs.indexOfFirst { (it.songNumber.toIntOrNull() ?: 0) >= target }
                if (idx >= 0) put(target, idx)
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (songs.isEmpty()) {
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
                    .padding(end = if (isSearchActive) 0.dp else 44.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                items(songs, key = { it.id }) { song ->
                    NumberSongRow(
                        song = song,
                        appTheme = appTheme,
                        onClick = onSongClick,
                    )
                }
            }
        }

        if (!isSearchActive) {
            NumberJumpRail(
                jumpIndices = jumpIndices,
                appTheme = appTheme,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 4.dp),
                onJump = { target ->
                    val idx = jumpIndices[target] ?: 0
                    scope.launch { listState.animateScrollToItem(idx) }
                },
            )
        }
    }
}

@Composable
private fun NumberSongRow(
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
            .clickable { onClick(song) }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "${song.songNumber}. ",
            style = TextStyle(
                fontFamily = FontBold(),
                fontSize = 15.sp,
                color = appTheme.primaryColor,
            ),
        )
        Text(
            modifier = Modifier.weight(1f),
            text = song.getDisplayTitle(),
            style = TextStyle(
                fontFamily = FontRegular(),
                fontSize = 15.sp,
                color = appTheme.primaryTextColor,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun NumberJumpRail(
    jumpIndices: Map<Int, Int>,
    appTheme: AppTheme,
    onJump: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val topLabel = stringResource(Res.string.scroll_to_top)
    Column(
        modifier = modifier
            .background(appTheme.backgroundColor.copy(alpha = 0.95f), Shape10)
            .border(0.5.dp, appTheme.unfocusedColor, Shape10)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        val hasTop = jumpIndices.containsKey(0)
        Text(
            modifier = Modifier
                .padding(vertical = 2.dp)
                .then(
                    if (hasTop) Modifier
                        .clickable { onJump(0) }
                        .semantics { contentDescription = topLabel }
                    else Modifier
                ),
            text = topLabel,
            style = TextStyle(
                fontFamily = FontBold(),
                fontSize = 10.sp,
                color = if (hasTop) appTheme.primaryColor else appTheme.unfocusedColor,
                textAlign = TextAlign.Center,
            ),
        )

        JUMP_TARGETS.forEach { target ->
            val hasData = jumpIndices.containsKey(target)
            Text(
                modifier = Modifier
                    .padding(vertical = 2.dp)
                    .then(
                        if (hasData) Modifier
                            .clickable { onJump(target) }
                            .semantics { contentDescription = target.toString() }
                        else Modifier
                    ),
                text = target.toString(),
                style = TextStyle(
                    fontFamily = FontBold(),
                    fontSize = 11.sp,
                    color = if (hasData) appTheme.primaryColor else appTheme.unfocusedColor,
                    textAlign = TextAlign.Center,
                ),
            )
        }
    }
}