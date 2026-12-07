package am.bethel.application.list.presentation.components

import am.bethel.application.common.domain.model.Song
import am.bethel.application.common.domain.model.getDisplayTitle
import am.bethel.application.common.presentation.components.ui.FontBold
import am.bethel.application.common.presentation.components.ui.FontRegular
import am.bethel.application.common.presentation.components.ui.Shape16
import am.bethel.application.settings.domain.model.AppTheme
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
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

    val letterIndices = remember(groups) {
        var idx = 0
        buildMap {
            for ((letter, songs) in groups) {
                put(letter, idx)
                idx += 1 + songs.size
            }
        }
    }
    val currentLetter by remember(letterIndices) {
        derivedStateOf {
            val first = listState.firstVisibleItemIndex
            letterIndices.entries.lastOrNull { it.value <= first }?.key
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
                        val enterFromBottom = remember { isScrollingDown }
                        val visible = remember { MutableTransitionState(false).apply { targetState = true } }
                        AnimatedVisibility(
                            visibleState = visible,
                            enter = fadeIn(tween(250)) + slideInVertically(tween(250)) {
                                if (enterFromBottom) it / 3 else -it / 3
                            },
                            exit = ExitTransition.None,
                        ) {
                            AlphabeticalSongRow(
                                song = song,
                                appTheme = appTheme,
                                onClick = onSongClick,
                            )
                        }
                    }
                }
            }
        }

        if (!isSearchActive) {
            AlphabetRail(
                availableLetters = availableLetters,
                appTheme = appTheme,
                currentLetter = currentLetter,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight(),
                onLetterSelected = { letter ->
                    letterIndices[letter]?.let { idx ->
                        scope.launch { listState.scrollToItem(idx) }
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
    currentLetter: Char?,
    onLetterSelected: (Char) -> Unit,
    modifier: Modifier = Modifier,
    onScrubbingChange: (Boolean) -> Unit = {},
) {
    val haptics = LocalHapticFeedback.current
    var activeLetter by remember { mutableStateOf<Char?>(null) }
    var shownLetter by remember { mutableStateOf(ARMENIAN_ALPHABET.first()) }

    val currentAvailable by rememberUpdatedState(availableLetters)
    val currentOnSelected by rememberUpdatedState(onLetterSelected)
    val currentOnScrubbing by rememberUpdatedState(onScrubbingChange)

    BoxWithConstraints(
        modifier = modifier
            .width(RailWidth)                 // fixed width: the rail can't move or resize anymore
            .padding(vertical = 8.dp),        // outside the gesture, so touch area == letters area
    ) {
        val slotHeight = maxHeight / ARMENIAN_ALPHABET.size
        val bubbleY by animateDpAsState(
            targetValue = slotHeight * (ARMENIAN_ALPHABET.indexOf(shownLetter) + 0.5f) - RailBubbleSize / 2,
            animationSpec = tween(80),
            label = "bubbleY",
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .railScrub(
                    itemCount = ARMENIAN_ALPHABET.size,
                    onIndexChange = { i ->
                        val letter = ARMENIAN_ALPHABET[i]
                        if (letter in currentAvailable) {
                            activeLetter = letter
                            shownLetter = letter
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            currentOnSelected(letter)
                        }
                    },
                    onScrubbingChange = {
                        if (!it) activeLetter = null
                        currentOnScrubbing(it)
                    },
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val circleSize = minOf(slotHeight, RailWidth) - 0.dp
            val baseFontSize = (circleSize.value * 0.62f).coerceIn(8f, 11f).sp

            ARMENIAN_ALPHABET.forEach { letter ->
                val hasData = letter in availableLetters
                val isActive = letter == activeLetter
                val isCurrent = !isActive && letter == currentLetter

                val bgColor by animateColorAsState(
                    targetValue = when {
                        isActive -> appTheme.primaryColor
                        isCurrent -> appTheme.primaryColor.copy(alpha = 0.22f)
                        else -> Color.Transparent
                    },
                    animationSpec = tween(100),
                    label = "letterBg",
                )
                val scale by animateFloatAsState(
                    targetValue = if (isCurrent) 1.15f else 1f,
                    animationSpec = tween(100),
                    label = "letterScale",
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .semantics { contentDescription = letter.toString() },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(circleSize)                      // square, so CircleShape is a real circle
                            .graphicsLayer { scaleX = scale; scaleY = scale }
                            .background(bgColor, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = letter.toString(),
                            style = TextStyle(
                                fontFamily = FontBold(),
                                fontSize = baseFontSize,
                                lineHeight = baseFontSize,         // stops tall Armenian glyph metrics from pushing the text off-center
                                lineHeightStyle = LineHeightStyle(
                                    alignment = LineHeightStyle.Alignment.Center,
                                    trim = LineHeightStyle.Trim.Both,
                                ),
                                color = when {
                                    isActive -> Color.White
                                    hasData -> appTheme.primaryColor
                                    else -> appTheme.unfocusedColor.copy(alpha = 0.4f)
                                },
                                textAlign = TextAlign.Center,
                            ),
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = activeLetter != null,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = -(RailBubbleSize + RailBubbleGap), y = bubbleY)
                .noLayoutSize(),              // the bubble no longer affects the rail's size
            enter = fadeIn(tween(100)) + scaleIn(tween(100), initialScale = 0.7f),
            exit = fadeOut(tween(150)) + scaleOut(tween(150), targetScale = 0.7f),
        ) {
            Box(
                modifier = Modifier
                    .size(RailBubbleSize)
                    .shadow(6.dp, CircleShape)
                    .background(appTheme.primaryColor, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = shownLetter.toString(),
                    style = TextStyle(
                        fontFamily = FontBold(),
                        fontSize = 26.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                    ),
                )
            }
        }
    }
}