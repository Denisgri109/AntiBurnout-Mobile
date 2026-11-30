package com.example.antiburnout.ui.breaks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.antiburnout.R
import com.example.antiburnout.model.BreakIdea
import com.example.antiburnout.ui.ErrorScreen
import com.example.antiburnout.ui.LoadingScreen
import com.example.antiburnout.ui.formatMinutes
import com.example.antiburnout.ui.theme.AntiBurnoutTheme

@Composable
fun BreaksScreen(
    breaksUiState: BreaksUiState,
    selectedCategory: String?,
    onCategorySelected: (String?) -> Unit,
    onBreakClick: (BreakIdea) -> Unit,
    retryAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (breaksUiState) {
        is BreaksUiState.Loading -> LoadingScreen(modifier.fillMaxSize())
        is BreaksUiState.Success -> BreakIdeasGrid(
            breakIdeas = breaksUiState.breakIdeas,
            selectedCategory = selectedCategory,
            onCategorySelected = onCategorySelected,
            onBreakClick = onBreakClick,
            modifier = modifier
        )
        is BreaksUiState.Error -> ErrorScreen(retryAction, modifier.fillMaxSize())
    }
}

@Composable
fun BreakIdeasGrid(
    breakIdeas: List<BreakIdea>,
    selectedCategory: String?,
    onCategorySelected: (String?) -> Unit,
    onBreakClick: (BreakIdea) -> Unit,
    modifier: Modifier = Modifier
) {
    val categories = breakIdeas.map { it.category }.distinct()
    val shownIdeas = breakIdeas.filter { selectedCategory == null || it.category == selectedCategory }

    Column(modifier = modifier) {
        CategoryChips(
            categories = categories,
            selectedCategory = selectedCategory,
            onCategorySelected = onCategorySelected
        )
        // As many 150dp columns as fit: two on a phone, more on a tablet
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 150.dp),
            contentPadding = PaddingValues(dimensionResource(R.dimen.padding_medium)),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items = shownIdeas, key = { breakIdea -> breakIdea.id }) { breakIdea ->
                BreakIdeaCard(breakIdea = breakIdea, onClick = { onBreakClick(breakIdea) })
            }
        }
    }
}

@Composable
fun CategoryChips(
    categories: List<String>,
    selectedCategory: String?,
    onCategorySelected: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.padding_medium)),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        item {
            CategoryChip(
                label = stringResource(R.string.all_categories),
                selected = selectedCategory == null,
                onClick = { onCategorySelected(null) }
            )
        }
        items(categories) { category ->
            CategoryChip(
                label = category,
                selected = selectedCategory == category,
                onClick = { onCategorySelected(category) }
            )
        }
    }
}

@Composable
fun CategoryChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        modifier = modifier,
        leadingIcon = if (selected) {
            {
                Icon(
                    imageVector = Icons.Filled.Done,
                    contentDescription = null,
                    modifier = Modifier.size(FilterChipDefaults.IconSize)
                )
            }
        } else {
            null
        }
    )
}

@Composable
fun BreakIdeaCard(breakIdea: BreakIdea, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(onClick = onClick, modifier = modifier) {
        Column {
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
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
            )
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = breakIdea.title,
                    style = MaterialTheme.typography.titleMedium,
                    minLines = 2,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(
                        R.string.break_info,
                        breakIdea.category,
                        formatMinutes(breakIdea.durationMinutes)
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

val previewBreakIdeas = listOf(
    BreakIdea(1, "Neck and shoulder rolls", "Stretch", 3, "Roll your shoulders back.", ""),
    BreakIdea(2, "20-20-20 eye rest", "Eyes", 1, "Look 20 feet away.", ""),
    BreakIdea(3, "Box breathing", "Breathe", 4, "Breathe in for four.", "")
)

@Preview(showBackground = true)
@Composable
fun BreakIdeasGridPreview() {
    AntiBurnoutTheme {
        BreakIdeasGrid(
            breakIdeas = previewBreakIdeas,
            selectedCategory = null,
            onCategorySelected = {},
            onBreakClick = {},
            modifier = Modifier.fillMaxSize()
        )
    }
}
