package com.example.antiburnout.ui.journal

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.antiburnout.R
import com.example.antiburnout.model.CheckIn
import com.example.antiburnout.ui.theme.AntiBurnoutTheme
import kotlin.math.roundToInt

@Composable
fun NewCheckInScreen(
    checkIn: CheckIn,
    onCheckInChange: (CheckIn) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.padding_medium)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        Text(text = stringResource(R.string.how_do_you_feel), style = MaterialTheme.typography.titleLarge)
        MoodPicker(mood = checkIn.mood, onMoodChange = { onCheckInChange(checkIn.copy(mood = it)) })
        LevelSlider(
            label = R.string.energy,
            value = checkIn.energy,
            onValueChange = { onCheckInChange(checkIn.copy(energy = it)) }
        )
        LevelSlider(
            label = R.string.stress,
            value = checkIn.stress,
            onValueChange = { onCheckInChange(checkIn.copy(stress = it)) }
        )
        OutlinedTextField(
            value = checkIn.note,
            onValueChange = { onCheckInChange(checkIn.copy(note = it)) },
            label = { Text(stringResource(R.string.note)) },
            modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = onSave, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.save))
        }
    }
}

@Composable
fun MoodPicker(mood: Int, onMoodChange: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        moodIcons.forEachIndexed { index, icon ->
            val score = index + 1
            IconButton(onClick = { onMoodChange(score) }) {
                Icon(
                    imageVector = icon,
                    contentDescription = stringResource(R.string.mood_score, score),
                    // The picked face is green, the others are grey
                    tint = if (score == mood) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(36.dp)
                )
            }
        }
    }
}

@Composable
fun LevelSlider(
    @StringRes label: Int,
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.level, stringResource(label), value),
            style = MaterialTheme.typography.titleMedium
        )
        // steps = 3 gives five stops: 1, 2, 3, 4 and 5
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.roundToInt()) },
            valueRange = 1f..5f,
            steps = 3
        )
    }
}

@Preview(showBackground = true)
@Composable
fun NewCheckInScreenPreview() {
    AntiBurnoutTheme {
        NewCheckInScreen(
            checkIn = CheckIn(mood = 4, note = "Felt good after a walk"),
            onCheckInChange = {},
            onSave = {}
        )
    }
}
