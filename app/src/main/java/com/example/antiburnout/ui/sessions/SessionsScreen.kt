package com.example.antiburnout.ui.sessions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.antiburnout.R
import com.example.antiburnout.model.Alert
import com.example.antiburnout.model.Session
import com.example.antiburnout.ui.ErrorScreen
import com.example.antiburnout.ui.LoadingScreen
import com.example.antiburnout.ui.day
import com.example.antiburnout.ui.end
import com.example.antiburnout.ui.formatMinutes
import com.example.antiburnout.ui.isActive
import com.example.antiburnout.ui.start
import com.example.antiburnout.ui.theme.AntiBurnoutTheme
import com.example.antiburnout.ui.toDayLabel
import com.example.antiburnout.ui.toTimeLabel
import java.time.LocalDate
import kotlin.math.roundToInt

@Composable
fun SessionsScreen(
    sessionsUiState: SessionsUiState,
    retryAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (sessionsUiState) {
        is SessionsUiState.Loading -> LoadingScreen(modifier.fillMaxSize())
        is SessionsUiState.Success -> SessionsList(
            sessions = sessionsUiState.sessions,
            modifier = modifier
        )
        is SessionsUiState.Error -> ErrorScreen(retryAction, modifier.fillMaxSize())
    }
}

@Composable
fun SessionsList(sessions: List<Session>, modifier: Modifier = Modifier) {
    val sessionsByDay = sessions.groupBy { it.day }
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(dimensionResource(R.dimen.padding_medium)),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        sessionsByDay.forEach { (day, daySessions) ->
            item(key = day.toString()) {
                DayHeader(day = day, totalMinutes = daySessions.sumOf { it.durationMinutes })
            }
            items(items = daySessions, key = { session -> session.id }) { session ->
                SessionCard(session = session, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
fun DayHeader(day: LocalDate, totalMinutes: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = dimensionResource(R.dimen.padding_small)),
        verticalAlignment = Alignment.Bottom
    ) {
        Text(
            text = day.toDayLabel(),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = stringResource(R.string.day_total, formatMinutes(totalMinutes)),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun SessionCard(session: Session, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium))) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(
                        R.string.time_range,
                        session.start.toTimeLabel(),
                        session.end?.toTimeLabel() ?: stringResource(R.string.now)
                    ),
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.weight(1f))
                StatusPill(isActive = session.isActive)
            }
            Text(
                text = stringResource(R.string.at_desk_for, formatMinutes(session.durationMinutes)),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            PresenceBar(presenceRatio = session.presenceRatio)
            if (session.alerts.isNotEmpty()) {
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))
                AlertCount(count = session.alerts.size)
            }
        }
    }
}

@Composable
fun StatusPill(isActive: Boolean, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = if (isActive) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.secondaryContainer
    ) {
        Text(
            text = stringResource(if (isActive) R.string.status_active else R.string.status_completed),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun PresenceBar(presenceRatio: Double, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.presence_percent, (presenceRatio * 100).roundToInt()),
            style = MaterialTheme.typography.labelLarge
        )
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { presenceRatio.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
        )
    }
}

@Composable
fun AlertCount(count: Int, modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Filled.NotificationsActive,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = pluralStringResource(R.plurals.alert_count, count, count),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.tertiary
        )
    }
}

val previewSessions = listOf(
    Session(
        id = 2, userId = 1, startTime = "2026-12-04T14:00:00", endTime = null,
        durationMinutes = 40, presenceRatio = 0.97, status = "active"
    ),
    Session(
        id = 1, userId = 1, startTime = "2026-12-04T09:00:00", endTime = "2026-12-04T10:35:00",
        durationMinutes = 95, presenceRatio = 0.81, status = "completed",
        alerts = listOf(
            Alert(1, 1, "2026-12-04T09:50:00", "break_reminder", "led", true),
            Alert(2, 1, "2026-12-04T10:30:00", "long_sitting", "buzzer", false)
        )
    )
)

@Preview(showBackground = true)
@Composable
fun SessionsListPreview() {
    AntiBurnoutTheme {
        SessionsList(sessions = previewSessions, modifier = Modifier.fillMaxSize())
    }
}
