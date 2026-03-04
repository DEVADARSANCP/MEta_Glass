package com.metalens.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.metalens.app.R
import com.metalens.app.ui.components.FeatureActionCard
import com.metalens.app.ui.theme.BlackDeep
import com.metalens.app.ui.theme.PurpleGlow
import com.metalens.app.ui.theme.PurpleMedium
import com.metalens.app.ui.theme.PurpleDeep

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    isGlassesConnected: Boolean = false,
    isCapturingPhoto: Boolean = false,
    onStartConversation: () -> Unit = {},
    onStartStreaming: () -> Unit = {},
    onPictureAnalysis: () -> Unit = {},
) {
    // Animate the glow alpha: 0 when disconnected, 1 when connected
    // 1200ms ease-in simulates a light slowly turning on
    val glowAlpha by animateFloatAsState(
        targetValue = if (isGlassesConnected) 1f else 0f,
        animationSpec = tween(durationMillis = 1200),
        label = "glowAlpha",
    )

    Box(
        modifier = modifier.fillMaxSize(),
    ) {
        // ── Purple glow effect layer ──
        // Only visible when glasses are connected, fades in like a light
        if (glowAlpha > 0f) {
            // Main center glow — soft radial behind the glasses
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
                    .offset(y = (-20).dp)
                    .align(Alignment.TopCenter)
                    .alpha(glowAlpha)
                    .blur(120.dp)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                PurpleMedium.copy(alpha = 0.25f),
                                PurpleDeep.copy(alpha = 0.15f),
                                PurpleDeep.copy(alpha = 0.06f),
                                BlackDeep.copy(alpha = 0f),
                            ),
                            center = Offset.Unspecified,
                            radius = 900f,
                        ),
                    ),
            )
            // Downward light spread — vertical gradient that softly bleeds down
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(500.dp)
                    .align(Alignment.TopCenter)
                    .alpha(glowAlpha * 0.6f)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                BlackDeep.copy(alpha = 0f),
                                PurpleDeep.copy(alpha = 0.12f),
                                PurpleMedium.copy(alpha = 0.08f),
                                BlackDeep.copy(alpha = 0f),
                            ),
                        ),
                    ),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(PaddingValues(horizontal = 20.dp, vertical = 24.dp)),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Image(
                painter = painterResource(id = R.drawable.meta_glasses_photo),
                contentDescription = stringResource(R.string.home_glasses_icon_description),
                modifier = Modifier.size(180.dp),
                contentScale = ContentScale.Fit,
            )

            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = stringResource(R.string.home_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(28.dp))

            FeatureActionCard(
                title = stringResource(R.string.start_conversation),
                subtitle = stringResource(R.string.start_conversation_subtitle),
                icon = Icons.Filled.ChatBubble,
                enabled = isGlassesConnected,
                onClick = onStartConversation,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(12.dp))

            FeatureActionCard(
                title = stringResource(R.string.start_streaming),
                subtitle = stringResource(R.string.start_streaming_subtitle),
                icon = Icons.Filled.Videocam,
                enabled = isGlassesConnected,
                onClick = onStartStreaming,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(12.dp))

            FeatureActionCard(
                title =
                    if (isCapturingPhoto) {
                        stringResource(R.string.picture_analysis_capturing)
                    } else {
                        stringResource(R.string.picture_analysis)
                    },
                subtitle = stringResource(R.string.picture_analysis_subtitle),
                icon = Icons.Filled.CameraAlt,
                enabled = isGlassesConnected && !isCapturingPhoto,
                onClick = onPictureAnalysis,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    HomeScreen()
}
