package am.bethel.application.list.presentation.components

import am.bethel.application.common.domain.model.Song
import am.bethel.application.common.domain.model.getDisplayTitle
import am.bethel.application.common.presentation.components.ui.FontBold
import am.bethel.application.common.presentation.components.ui.FontRegular
import am.bethel.application.common.presentation.components.ui.RailShape
import am.bethel.application.common.presentation.components.ui.Shape16
import am.bethel.application.settings.domain.model.AppTheme
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bethelsongbookkmp.composeapp.generated.resources.Res
import bethelsongbookkmp.composeapp.generated.resources.no_song_found
import bethelsongbookkmp.composeapp.generated.resources.scroll_to_top
import kotlinx.coroutines.delay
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

    var isScrollingDown by remember { mutableStateOf(true) }
    LaunchedEffect(listState) {
        var prevIndex = listState.firstVisibleItemIndex
        snapshotFlow { listState.firstVisibleItemIndex }.collect { index ->
            if (index != prevIndex) {
                isScrollingDown = index > prevIndex
                prevIndex = index
            }
        }
    }

    var isJumping by remember { mutableStateOf(false) }
    var railVisible by remember { mutableStateOf(true) }
    val shouldHide = listState.isScrollInProgress && !isJumping
    val jumpIndices = remember(songs) {
        buildMap {
            if (songs.isNotEmpty()) put(0, 0)
            JUMP_TARGETS.forEach { target ->
                val idx = songs.indexOfFirst { (it.songNumber.toIntOrNull() ?: 0) >= target }
                if (idx >= 0) put(target, idx)
            }
        }
    }

    LaunchedEffect(shouldHide) {
        if (shouldHide) {
            railVisible = false // hide immediately when scrolling starts
        } else {
            delay(150) // small debounce after scroll ends
            railVisible = true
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
                    .padding(end = if (isSearchActive) 0.dp else /*44*/ 0.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                items(songs, key = { it.id }) { song ->
                    val enterFromBottom = remember { isScrollingDown }
                    val visible = remember { MutableTransitionState(false).apply { targetState = true } }
                    AnimatedVisibility(
                        visibleState = visible,
                        enter = fadeIn(tween(250)) + slideInVertically(tween(250)) {
                            if (enterFromBottom) it / 3 else -it / 3
                        },
                        exit = ExitTransition.None,
                    ) {
                        NumberSongRow(
                            song = song,
                            appTheme = appTheme,
                            onClick = onSongClick,
                        )
                    }
                }
            }
        }

        if (!isSearchActive) {
            AnimatedVisibility(
                modifier = Modifier.align(Alignment.CenterEnd),
                visible = railVisible,
                enter = slideInHorizontally(tween(250)) { it },   // slides in from the right
                exit = slideOutHorizontally(tween(250)) { it },   // slides out to the right
            ) {
                NumberJumpRail(
                    jumpIndices = jumpIndices,
                    appTheme = appTheme,
                    modifier = Modifier.padding(12.dp),
                    onJump = { target ->
                        val idx = jumpIndices[target] ?: 0
                        scope.launch {
                            listState.animateScrollToItem(idx)
                        }
                    },
                )
            }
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
            .width(IntrinsicSize.Max)
            .clip(RailShape)
            .border(0.5.dp, appTheme.unfocusedColor.copy(alpha = 0.6f), RailShape)
            .background(appTheme.backgroundColor.copy(alpha = 0.95f), RailShape)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        RailItem(
            text = topLabel,
            fontSize = 14.sp,
            enabled = jumpIndices.containsKey(0),
            description = topLabel,
            appTheme = appTheme,
            onClick = { onJump(0) },
        )

        JUMP_TARGETS.forEach { target ->
            RailItem(
                text = target.toString(),
                fontSize = 16.sp,
                enabled = jumpIndices.containsKey(target),
                description = target.toString(),
                appTheme = appTheme,
                onClick = { onJump(target) },
            )
        }
    }
}

@Composable
private fun RailItem(
    text: String,
    fontSize: TextUnit,
    enabled: Boolean,
    description: String,
    appTheme: AppTheme,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 40.dp)
            .then(
                if (enabled) Modifier
                    .clickable(onClick = onClick)
                    .semantics { contentDescription = description }
                else Modifier
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = TextStyle(
                fontFamily = FontBold(),
                fontSize = fontSize,
                color = if (enabled) appTheme.primaryColor else appTheme.unfocusedColor,
                textAlign = TextAlign.Center,
            ),
        )
    }
}