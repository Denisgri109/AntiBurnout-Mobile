package com.example.antiburnout.ui.journal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.SentimentDissatisfied
import androidx.compose.material.icons.filled.SentimentNeutral
import androidx.compose.material.icons.filled.SentimentSatisfied
import androidx.compose.material.icons.filled.SentimentVeryDissatisfied
import androidx.compose.material.icons.filled.SentimentVerySatisfied
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.antiburnout.R
import com.example.antiburnout.model.CheckIn
import com.example.antiburnout.ui.dateTime
import com.example.antiburnout.ui.theme.AntiBurnoutTheme
import com.example.antiburnout.ui.toDayLabel
import com.example.antiburnout.ui.toTimeLabel

/** One face for each mood score, from 1 (awful) to 5 (great). */
val moodIcons = listOf(
    Icons.Filled.SentimentVeryDissatisfied,
    Icons.Filled.SentimentDissatisfied,
    Icons.Filled.SentimentNeutral,
    Icons.Filled.SentimentSatisfied,
    Icons.Filled.SentimentVerySatisfied
)

@Composable
fun JournalScreen(
    journalUiState: JournalUiState,
    onAddCheckIn: () -> Unit,
    onDeleteCheckIn: (CheckIn) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        if (journalUiState.checkIns.isEmpty()) {
            Text(
                text = stringResource(R.string.empty_journal),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(dimensionResource(R.dimen.padding_large))
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                // Extra space at the bottom so the last card isn't hidden behind the + button
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items = journalUiState.checkIns, key = { checkIn -> checkIn.id }) { checkIn ->
                    CheckInCard(checkIn = checkIn, onDelete = { onDeleteCheckIn(checkIn) })
                }
            }
        }
        FloatingActionButton(
            onClick = onAddCheckIn,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(dimensionResource(R.dimen.padding_medium))
        ) {
            Icon(imageVector = Icons.Filled.Add, contentDescription = stringResource(R.string.new_check_in))
        }
    }
}

@Composable
fun CheckInCard(checkIn: CheckIn, onDelete: () -> Unit, modifier: Modifier = Modifier) {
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
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Text(
                    text = stringResource(
                        R.string.check_in_time,
                        checkIn.dateTime.toLocalDate().toDayLabel(),
                        checkIn.dateTime.toTimeLabel()
                    ),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = stringResource(R.string.energy_and_stress, checkIn.energy, checkIn.stress),
                    style = MaterialTheme.typography.bodyMedium
                )
                if (checkIn.note.isNotBlank()) {
                    Text(text = checkIn.note, style = MaterialTheme.typography.bodyMedium)
                }
            }
            IconButton(onClick = onDelete) {
                Icon(imageVector = Icons.Filled.Delete, contentDescription = stringResource(R.string.delete))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun JournalScreenPreview() {
    AntiBurnoutTheme {
        JournalScreen(
            journalUiState = JournalUiState(
                listOf(
                    CheckIn(1, 1_764_841_500_000, mood = 4, energy = 4, stress = 2, note = "Good focus after a walk."),
                    CheckIn(2, 1_764_826_200_000, mood = 2, energy = 2, stress = 4)
                )
            ),
            onAddCheckIn = {},
            onDeleteCheckIn = {},
            modifier = Modifier.fillMaxSize()
        )
    }
}
