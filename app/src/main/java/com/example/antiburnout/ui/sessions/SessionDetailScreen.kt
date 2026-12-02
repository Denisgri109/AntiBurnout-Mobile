package com.example.antiburnout.ui.sessions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.antiburnout.R
import com.example.antiburnout.model.Session
import com.example.antiburnout.ui.day
import com.example.antiburnout.ui.end
import com.example.antiburnout.ui.formatMinutes
import com.example.antiburnout.ui.start
import com.example.antiburnout.ui.theme.AntiBurnoutTheme
import com.example.antiburnout.ui.toDayLabel
import com.example.antiburnout.ui.toTimeLabel
import kotlin.math.roundToInt

/** Everything about one session, plus the burnout risk for that whole day. */
@Composable
fun SessionDetailScreen(
    session: Session,
    daySessions: List<Session>,
    dailyLimitMinutes: Int,
    modifier: Modifier = Modifier
) {
    val score = burnoutScore(daySessions, dailyLimitMinutes)

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.padding_medium)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        Text(text = session.day.toDayLabel(), style = MaterialTheme.typography.headlineSmall)
        Text(
            text = stringResource(
                R.string.time_range,
                session.start.toTimeLabel(),
                session.end?.toTimeLabel() ?: stringResource(R.string.now)
            ),
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = stringResource(R.string.at_desk_for, formatMinutes(session.durationMinutes)),
            style = MaterialTheme.typography.bodyLarge
        )
        Text(
            text = stringResource(R.string.presence_percent, (session.presenceRatio * 100).roundToInt()),
            style = MaterialTheme.typography.bodyLarge
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.day_risk_score, score),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            RiskPill(level = riskLevel(score))
        }
        Text(
            text = stringResource(R.string.alerts_in_session),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = dimensionResource(R.dimen.padding_medium))
        )
        if (session.alerts.isEmpty()) {
            Text(text = stringResource(R.string.no_alerts), style = MaterialTheme.typography.bodyMedium)
        }
        session.alerts.forEach { alert -> AlertRow(alert = alert) }
    }
}

@Preview(showBackground = true)
@Composable
fun SessionDetailScreenPreview() {
    AntiBurnoutTheme {
        SessionDetailScreen(
            session = previewSessions[1],
            daySessions = previewSessions,
            dailyLimitMinutes = 480,
            modifier = Modifier.fillMaxSize()
        )
    }
}
