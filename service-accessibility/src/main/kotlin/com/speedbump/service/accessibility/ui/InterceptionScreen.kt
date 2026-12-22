package com.speedbump.service.accessibility.ui

import android.provider.Settings
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.InfiniteRepeatableSpec
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.speedbump.core.ui.theme.SpeedbumpCountdownStyle
import com.speedbump.core.ui.theme.SpeedbumpTheme
import com.speedbump.service.accessibility.R

/**
 * The screen the whole product is about.
 *
 * Two design rules drive every choice here:
 *
 * 1. Leaving must be the easy action. "Not now" is the large, primary, always
 *    available control; continuing is a small text button that does not even
 *    exist until the wait has been served. Most blockers do this backwards.
 * 2. Nothing may feel like punishment. No red, no shame copy, no counter of
 *    failures. The breathing circle is there to give the impulse somewhere to
 *    go for ten seconds, because that is usually all it needs.
 */
private val SHORT_SCREEN_HEIGHT = 480.dp
private val MAX_CIRCLE_SIZE = 240.dp
private const val CIRCLE_HEIGHT_FRACTION = 0.35f
private const val NUMERAL_FRACTION = 0.6f

@Composable
fun InterceptionScreen(
    state: InterceptionUiState,
    onAbandon: () -> Unit,
    onProceed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SpeedbumpTheme(darkTheme = true) {
        val colors = MaterialTheme.colorScheme

        BoxWithConstraints(
            modifier = modifier
                .fillMaxSize()
                // Fully opaque on purpose. A nearly-opaque scrim leaves a video
                // perfectly watchable underneath it - which makes the speedbump
                // a frame around the dopamine rather than an interruption of it.
                .background(
                    Brush.verticalGradient(
                        listOf(
                            colors.surfaceContainerLow,
                            Color.Black,
                        )
                    )
                )
                .systemBarsPadding(),
        ) {
            // Landscape phones and large fonts leave very little height, so the
            // circle shrinks with the screen and the column scrolls if it must.
            val isShort = maxHeight < SHORT_SCREEN_HEIGHT
            val circleSize = minOf(MAX_CIRCLE_SIZE, maxHeight * CIRCLE_HEIGHT_FRACTION)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
                    .padding(horizontal = 28.dp, vertical = if (isShort) 12.dp else 32.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = state.appLabel,
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = escalationCopy(state.escalationIndex),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                    )
                }

                BreathingCountdown(
                    remainingSeconds = state.remainingSeconds,
                    circleSize = circleSize,
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Button(
                        onClick = onAbandon,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 60.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primary,
                            contentColor = colors.onPrimary,
                        ),
                        contentPadding = PaddingValues(vertical = 18.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.overlay_not_now),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }

                    // Reserves the height of the escape hatch so nothing jumps
                    // when it appears.
                    Box(
                        modifier = Modifier.heightIn(min = 48.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        // The escape hatch is real, but it has to be earned and it
                        // is deliberately the quietest thing on the screen.
                        androidx.compose.animation.AnimatedVisibility(
                            visible = state.canProceed,
                            enter = fadeIn(tween(400)) + slideInVertically(tween(400)) { it / 3 },
                        ) {
                            TextButton(onClick = onProceed) {
                                Text(
                                    text = stringResource(R.string.overlay_open_anyway, state.appLabel),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BreathingCountdown(
    remainingSeconds: Int,
    circleSize: Dp,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val seconds = remainingSeconds.coerceAtLeast(0)
    val spoken = pluralStringResource(R.plurals.overlay_seconds_left, seconds, seconds)
    val resolver = LocalContext.current.contentResolver
    val animationsOff = remember(resolver) {
        Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }

    // The numeral never outgrows its circle, whatever the font scale.
    val numeralSize = with(LocalDensity.current) {
        minOf(SpeedbumpCountdownStyle.fontSize.toDp(), circleSize * NUMERAL_FRACTION).toSp()
    }

    Box(contentAlignment = Alignment.Center, modifier = modifier) {
        Box(
            modifier = Modifier
                .size(circleSize)
                .scale(if (animationsOff) 1f else breathScale())
                .background(
                    brush = Brush.radialGradient(
                        listOf(
                            colors.primary.copy(alpha = 0.16f),
                            colors.primary.copy(alpha = 0.02f),
                        )
                    ),
                    shape = CircleShape,
                )
        )
        Text(
            text = seconds.toString(),
            style = SpeedbumpCountdownStyle.copy(fontSize = numeralSize, lineHeight = numeralSize),
            color = colors.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.clearAndSetSemantics {
                liveRegion = LiveRegionMode.Polite
                contentDescription = spoken
            },
        )
    }
}

/** ~4s in, ~4s out. Slow enough to actually slow a person down. */
@Composable
private fun breathScale(): Float {
    val transition = rememberInfiniteTransition(label = "breath")
    val scale by transition.animateFloat(
        initialValue = 0.86f,
        targetValue = 1.04f,
        animationSpec = InfiniteRepeatableSpec(
            animation = tween(durationMillis = 4000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breathScale",
    )
    return scale
}

@Composable
private fun escalationCopy(escalationIndex: Int): String = when (escalationIndex) {
    0 -> stringResource(R.string.overlay_first_time)
    1 -> stringResource(R.string.overlay_second_time)
    2 -> stringResource(R.string.overlay_third_time)
    else -> pluralStringResource(
        R.plurals.overlay_times,
        escalationIndex + 1,
        escalationIndex + 1,
    )
}
