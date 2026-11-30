package com.example.antiburnout.ui.breaks

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.antiburnout.R
import com.example.antiburnout.ui.formatClock
import com.example.antiburnout.ui.theme.AntiBurnoutTheme

@Composable
fun BreakTimerScreen(
    breakTimer: BreakTimer,
    isRunning: Boolean,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val breakIdea = breakTimer.breakIdea
    // The timer ticks once a second. Animating the ring makes it move smoothly between ticks
    val progress by animateFloatAsState(
        targetValue = breakTimer.progressFactor,
        animationSpec = tween(durationMillis = 1000, easing = LinearEasing),
        label = "break progress"
    )

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.padding_medium)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        AsyncImage(
            model = ImageRequest.Builder(context = LocalContext.current)
                .data(breakIdea.imgSrc)
                .crossfade(true)
                .build(),
            error = painterResource(R.drawable.ic_broken_image),
            placeholder = painterResource(R.drawable.loading_img),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(MaterialTheme.shapes.large)
        )
        Text(text = breakIdea.title, style = MaterialTheme.typography.headlineSmall)
        Text(
            text = breakIdea.description,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 480.dp)
        )
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(220.dp)) {
            CircularProgressIndicator(
                progress = { progress },
                strokeWidth = 12.dp,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxSize()
            )
            Text(
                text = formatClock(breakTimer.secondsLeft),
                style = MaterialTheme.typography.displayMedium
            )
        }
        AnimatedVisibility(visible = breakTimer.isFinished) {
            Text(
                text = stringResource(R.string.break_done),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))) {
            Button(onClick = if (isRunning) onPause else onStart) {
                Text(stringResource(if (isRunning) R.string.pause else R.string.start))
            }
            OutlinedButton(onClick = onReset) {
                Text(stringResource(R.string.reset))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BreakTimerScreenPreview() {
    AntiBurnoutTheme {
        BreakTimerScreen(
            breakTimer = BreakTimer(previewBreakIdeas.first()),
            isRunning = false,
            onStart = {},
            onPause = {},
            onReset = {},
            modifier = Modifier.fillMaxWidth()
        )
    }
}
