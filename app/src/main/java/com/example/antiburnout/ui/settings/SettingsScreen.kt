package com.example.antiburnout.ui.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.antiburnout.R
import com.example.antiburnout.data.UserPreferences
import com.example.antiburnout.ui.formatMinutes
import com.example.antiburnout.ui.theme.AntiBurnoutTheme
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    userPreferences: UserPreferences,
    nameInput: String,
    onNameChange: (String) -> Unit,
    onFocusMinutesChange: (Int) -> Unit,
    onBreakMinutesChange: (Int) -> Unit,
    onDailyLimitChange: (Int) -> Unit,
    onDarkModeChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.padding_medium)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        OutlinedTextField(
            value = nameInput,
            onValueChange = onNameChange,
            label = { Text(stringResource(R.string.your_name)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        MinutesSlider(
            title = R.string.focus_length,
            minutes = userPreferences.focusMinutes,
            range = 15..60,
            step = 5,
            onMinutesChange = onFocusMinutesChange
        )
        MinutesSlider(
            title = R.string.break_length,
            minutes = userPreferences.breakMinutes,
            range = 3..15,
            step = 1,
            onMinutesChange = onBreakMinutesChange
        )
        MinutesSlider(
            title = R.string.daily_limit,
            minutes = userPreferences.dailyLimitMinutes,
            range = 240..600,
            step = 30,
            onMinutesChange = onDailyLimitChange
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.dark_mode),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            Switch(checked = userPreferences.darkMode, onCheckedChange = onDarkModeChange)
        }
    }
}

@Composable
fun MinutesSlider(
    @StringRes title: Int,
    minutes: Int,
    range: IntRange,
    step: Int,
    onMinutesChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    // Moves with your finger, but only saves when you let go
    var sliderValue by remember(minutes) { mutableFloatStateOf(minutes.toFloat()) }

    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.setting_value, stringResource(title), formatMinutes(sliderValue.roundToInt())),
            style = MaterialTheme.typography.titleMedium
        )
        Slider(
            value = sliderValue,
            onValueChange = { sliderValue = it },
            onValueChangeFinished = { onMinutesChange(sliderValue.roundToInt()) },
            valueRange = range.first.toFloat()..range.last.toFloat(),
            // steps counts the stops between the two ends, not the ends themselves
            steps = (range.last - range.first) / step - 1
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    AntiBurnoutTheme {
        SettingsScreen(
            userPreferences = UserPreferences(name = "Roman"),
            nameInput = "Roman",
            onNameChange = {},
            onFocusMinutesChange = {},
            onBreakMinutesChange = {},
            onDailyLimitChange = {},
            onDarkModeChange = {}
        )
    }
}
