package br.com.pratodasemana.ui.plan

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.pratodasemana.R
import br.com.pratodasemana.domain.model.PlannedMeal
import br.com.pratodasemana.ui.common.EmptyState
import br.com.pratodasemana.ui.common.ErrorReason
import br.com.pratodasemana.ui.common.ErrorState
import br.com.pratodasemana.ui.common.LoadingState
import br.com.pratodasemana.ui.common.RecipeImage
import br.com.pratodasemana.ui.common.labelRes
import kotlinx.coroutines.launch

/** Tela 4: plano da semana salvo no aparelho. */
@Composable
fun MealPlanScreen(
    viewModel: MealPlanViewModel,
    onBack: () -> Unit,
    onMealClick: (recipeId: Int) -> Unit,
    onBrowseRecipes: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val removedMessage = stringResource(R.string.plan_removed)
    val undoLabel = stringResource(R.string.action_undo)

    MealPlanContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onRetry = viewModel::onRetry,
        onMealClick = onMealClick,
        onBrowseRecipes = onBrowseRecipes,
        onRemove = { meal ->
            viewModel.onRemove(meal)
            scope.launch {
                val result = snackbarHostState.showSnackbar(
                    message = removedMessage,
                    actionLabel = undoLabel,
                    duration = SnackbarDuration.Short,
                )
                if (result == SnackbarResult.ActionPerformed) viewModel.onUndoRemove(meal)
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MealPlanContent(
    uiState: MealPlanUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onMealClick: (Int) -> Unit,
    onBrowseRecipes: () -> Unit,
    onRemove: (PlannedMeal) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.plan_title),
                        modifier = Modifier.semantics { heading() },
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        AnimatedContent(
            targetState = uiState,
            contentKey = { it::class },
            modifier = Modifier.padding(innerPadding),
            label = "mealPlanContent",
        ) { state ->
            when (state) {
                MealPlanUiState.Loading -> LoadingState(stringResource(R.string.plan_loading))
                MealPlanUiState.Error -> ErrorState(reason = ErrorReason.UNEXPECTED, onRetry = onRetry)
                MealPlanUiState.Empty -> EmptyState(
                    title = stringResource(R.string.plan_empty_title),
                    message = stringResource(R.string.plan_empty_message),
                    action = {
                        Button(onClick = onBrowseRecipes) {
                            Icon(Icons.Filled.Search, contentDescription = null)
                            Text(
                                text = stringResource(R.string.action_browse_recipes),
                                modifier = Modifier.padding(start = 8.dp),
                            )
                        }
                    },
                )
                is MealPlanUiState.Content -> MealPlanList(
                    content = state,
                    onMealClick = onMealClick,
                    onRemove = onRemove,
                )
            }
        }
    }
}

@Composable
private fun MealPlanList(
    content: MealPlanUiState.Content,
    onMealClick: (Int) -> Unit,
    onRemove: (PlannedMeal) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Text(
                text = pluralStringResource(R.plurals.plan_count, content.totalMeals, content.totalMeals),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        content.groups.forEach { group ->
            item(key = "header_${group.day.name}") {
                Text(
                    text = stringResource(group.day.labelRes()),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .semantics { heading() },
                )
            }
            items(items = group.meals, key = { it.id }) { meal ->
                PlannedMealCard(
                    meal = meal,
                    onClick = { onMealClick(meal.recipeId) },
                    onRemove = { onRemove(meal) },
                    modifier = Modifier.animateItem(),
                )
            }
        }
    }
}

@Composable
private fun PlannedMealCard(
    meal: PlannedMeal,
    onClick: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                onClickLabel = stringResource(R.string.action_open_recipe),
                role = Role.Button,
                onClick = onClick,
            ),
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RecipeImage(
                imageUrl = meal.imageUrl,
                contentDescription = null,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(56.dp),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = meal.recipeName,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = pluralStringResource(R.plurals.plan_servings, meal.servings, meal.servings),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                // Observação é opcional: só aparece quando existe.
                meal.note?.let { note ->
                    Text(
                        text = stringResource(R.string.plan_note, note),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            IconButton(onClick = onRemove) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = stringResource(R.string.action_remove_meal, meal.recipeName),
                )
            }
        }
    }
}
