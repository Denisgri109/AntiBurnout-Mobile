package com.example.antiburnout.ui.planner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.example.antiburnout.R
import com.example.antiburnout.data.UserPreferences
import com.example.antiburnout.ui.formatMinutes
import com.example.antiburnout.ui.theme.AntiBurnoutTheme
import com.example.antiburnout.ui.toTimeLabel
import java.time.LocalDateTime
import kotlin.math.roundToInt

@Composable
fun PlannerScreen(userPreferences: UserPreferences, modifier: Modifier = Modifier) {
    var hoursInput by rememberSaveable { mutableStateOf("") }

    val workMinutes = ((hoursInput.toDoubleOrNull() ?: 0.0) * 60).roundToInt()
    val dayPlan = planDay(workMinutes, userPreferences.focusMinutes, userPreferences.breakMinutes)
    val finishTime = LocalDateTime.now().plusMinutes(dayPlan.totalMinutes.toLong())

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.padding_medium)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        Text(text = stringResource(R.string.plan_your_day), style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(
            value = hoursInput,
            onValueChange = { hoursInput = it },
            label = { Text(stringResource(R.string.hours_of_work)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        if (dayPlan.focusSessions > 0) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium)),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
                ) {
                    Text(
                        text = stringResource(
                            R.string.focus_sessions,
                            dayPlan.focusSessions,
                            formatMinutes(userPreferences.focusMinutes)
                        ),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = stringResource(
                            R.string.breaks_count,
                            dayPlan.breaks,
                            formatMinutes(userPreferences.breakMinutes)
                        ),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = stringResource(R.string.finish_around, finishTime.toTimeLabel()),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
        if (workMinutes > userPreferences.dailyLimitMinutes) {
            Text(
                text = stringResource(R.string.over_limit, formatMinutes(userPreferences.dailyLimitMinutes)),
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PlannerScreenPreview() {
    AntiBurnoutTheme {
        PlannerScreen(userPreferences = UserPreferences())
    }
}
