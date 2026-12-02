package com.example.antiburnout.ui.home

import androidx.annotation.StringRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.antiburnout.R
import com.example.antiburnout.model.CheckIn
import com.example.antiburnout.model.Session
import com.example.antiburnout.ui.day
import com.example.antiburnout.ui.formatMinutes
import com.example.antiburnout.ui.journal.moodIcons
import com.example.antiburnout.ui.sessions.RiskPill
import com.example.antiburnout.ui.sessions.burnoutScore
import com.example.antiburnout.ui.sessions.previewSessions
import com.example.antiburnout.ui.sessions.riskLevel
import com.example.antiburnout.ui.theme.AntiBurnoutTheme
import com.example.antiburnout.ui.toDayLabel
import java.time.LocalDate
import java.time.LocalTime

/** Picks the greeting for the hour of the day. It's a plain function so it can be tested. */
@StringRes
fun greetingFor(hour: Int): Int = when (hour) {
    in 5..11 -> R.string.good_morning
    in 12..17 -> R.string.good_afternoon
    else -> R.string.good_evening
}

@Composable
fun HomeScreen(
    name: String,
    sessions: List<Session>,
    dailyLimitMinutes: Int,
    latestCheckIn: CheckIn?,
    onTakeBreak: () -> Unit,
    onCheckIn: () -> Unit,
    modifier: Modifier = Modifier
) {
    val greeting = stringResource(greetingFor(LocalTime.now().hour))
    // The most recent day in the desk data
    val latestDay = sessions.groupBy { it.day }.maxByOrNull { it.key }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.padding_medium)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        Column {
            Text(
                text = if (name.isBlank()) greeting
                else stringResource(R.string.greeting_with_name, greeting, name),
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = stringResource(R.string.welcome_tagline),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        if (latestDay == null) {
            Text(text = stringResource(R.string.no_desk_data), style = MaterialTheme.typography.bodyLarge)
        } else {
            DeskTimeCard(
                day = latestDay.key,
                daySessions = latestDay.value,
                dailyLimitMinutes = dailyLimitMinutes
            )
        }
        latestCheckIn?.let { checkIn -> LatestCheckInCard(checkIn = checkIn) }
        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
            Button(onClick = onTakeBreak, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.take_a_break))
            }
            OutlinedButton(onClick = onCheckIn, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.new_check_in))
            }
        }
    }
}

/** A ring that fills up to show the day's desk time against your daily limit. */
@Composable
fun DeskTimeCard(
    day: LocalDate,
    daySessions: List<Session>,
    dailyLimitMinutes: Int,
    modifier: Modifier = Modifier
) {
    val deskMinutes = daySessions.sumOf { it.durationMinutes }
    // Starts empty and fills up when Home opens
    val progress = remember { Animatable(0f) }
    LaunchedEffect(deskMinutes, dailyLimitMinutes) {
        progress.animateTo(
            targetValue = (deskMinutes.toFloat() / dailyLimitMinutes).coerceAtMost(1f),
            animationSpec = tween(durationMillis = 1000)
        )
    }

    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = { progress.value },
                    strokeWidth = 8.dp,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(96.dp)
                )
                Text(text = formatMinutes(deskMinutes), style = MaterialTheme.typography.titleMedium)
            }
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_medium)))
            Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                Text(text = day.toDayLabel(), style = MaterialTheme.typography.titleLarge)
                Text(
                    text = stringResource(R.string.of_your_limit, formatMinutes(dailyLimitMinutes)),
                    style = MaterialTheme.typography.bodyMedium
                )
                RiskPill(level = riskLevel(burnoutScore(daySessions, dailyLimitMinutes)))
            }
        }
    }
}

@Composable
fun LatestCheckInCard(checkIn: CheckIn, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = moodIcons[checkIn.mood - 1],
                contentDescription = stringResource(R.string.mood_score, checkIn.mood),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_medium)))
            Column {
                Text(text = stringResource(R.string.latest_check_in), style = MaterialTheme.typography.titleMedium)
                Text(
                    text = stringResource(R.string.energy_and_stress, checkIn.energy, checkIn.stress),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    AntiBurnoutTheme {
        HomeScreen(
            name = "Denis",
            sessions = previewSessions,
            dailyLimitMinutes = 480,
            latestCheckIn = CheckIn(mood = 4, energy = 3, stress = 2),
            onTakeBreak = {},
            onCheckIn = {},
            modifier = Modifier.fillMaxSize()
        )
    }
}
