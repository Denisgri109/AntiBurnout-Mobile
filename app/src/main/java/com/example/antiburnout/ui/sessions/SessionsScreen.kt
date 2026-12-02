package com.example.antiburnout.ui.sessions

import androidx.compose.animation.animateContentSize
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
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import com.example.antiburnout.ui.time
import com.example.antiburnout.ui.toDayLabel
import com.example.antiburnout.ui.toTimeLabel
import com.example.antiburnout.ui.typeLabel
import java.time.LocalDate
import kotlin.math.roundToInt

@Composable
fun SessionsScreen(
    sessionsUiState: SessionsUiState,
    dailyLimitMinutes: Int,
    onSessionClick: (Session) -> Unit,
    retryAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (sessionsUiState) {
        is SessionsUiState.Loading -> LoadingScreen(modifier.fillMaxSize())
        is SessionsUiState.Success -> SessionsList(
            sessions = sessionsUiState.sessions,
            dailyLimitMinutes = dailyLimitMinutes,
            onSessionClick = onSessionClick,
            modifier = modifier
        )
        is SessionsUiState.Error -> ErrorScreen(retryAction, modifier.fillMaxSize())
    }
}

@Composable
fun SessionsList(
    sessions: List<Session>,
    dailyLimitMinutes: Int,
    onSessionClick: (Session) -> Unit,
    modifier: Modifier = Modifier
) {
    val sessionsByDay = sessions.groupBy { it.day }
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(dimensionResource(R.dimen.padding_medium)),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        sessionsByDay.forEach { (day, daySessions) ->
            item(key = day.toString()) {
                DayHeader(
                    day = day,
                    totalMinutes = daySessions.sumOf { it.durationMinutes },
                    riskLevel = riskLevel(burnoutScore(daySessions, dailyLimitMinutes))
                )
            }
            items(items = daySessions, key = { session -> session.id }) { session ->
                SessionCard(
                    session = session,
                    onClick = { onSessionClick(session) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun DayHeader(day: LocalDate, totalMinutes: Int, riskLevel: RiskLevel, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = dimensionResource(R.dimen.padding_small)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = day.toDayLabel(),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = stringResource(R.string.day_total, formatMinutes(totalMinutes)),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        RiskPill(level = riskLevel)
    }
}

@Composable
fun SessionCard(session: Session, onClick: () -> Unit, modifier: Modifier = Modifier) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    Card(onClick = onClick, modifier = modifier) {
        Column(
            modifier = Modifier
                // Grows and shrinks smoothly when the alerts open or close (Woof codelab)
                .animateContentSize()
                .padding(dimensionResource(R.dimen.padding_medium))
        ) {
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AlertCount(count = session.alerts.size)
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(onClick = { expanded = !expanded }) {
                        Icon(
                            imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = stringResource(R.string.show_alerts)
                        )
                    }
                }
                if (expanded) {
                    session.alerts.forEach { alert -> AlertRow(alert = alert) }
                }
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
fun RiskPill(level: RiskLevel, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = when (level) {
            RiskLevel.Low -> MaterialTheme.colorScheme.primaryContainer
            RiskLevel.Medium -> MaterialTheme.colorScheme.tertiaryContainer
            RiskLevel.High -> MaterialTheme.colorScheme.errorContainer
        }
    ) {
        Text(
            text = stringResource(R.string.risk_level, level.name),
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

/** One alert: when it went off, what kind it was, and whether you took the break. */
@Composable
fun AlertRow(alert: Alert, modifier: Modifier = Modifier) {
    Row(modifier = modifier.padding(vertical = 4.dp)) {
        Text(
            text = alert.time.toTimeLabel(),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.width(56.dp)
        )
        Text(
            text = alert.typeLabel,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = stringResource(if (alert.acknowledged) R.string.alert_taken else R.string.alert_ignored),
            style = MaterialTheme.typography.labelLarge,
            color = if (alert.acknowledged) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.error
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
        SessionsList(
            sessions = previewSessions,
            dailyLimitMinutes = 480,
            onSessionClick = {},
            modifier = Modifier.fillMaxSize()
        )
    }
}
