package br.com.pratodasemana.ui.detail

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.pratodasemana.R
import br.com.pratodasemana.domain.model.Recipe
import br.com.pratodasemana.ui.common.ErrorState
import br.com.pratodasemana.ui.common.LoadingState
import br.com.pratodasemana.ui.common.RecipeImage
import br.com.pratodasemana.ui.common.cuisineText
import br.com.pratodasemana.ui.common.ratingText
import br.com.pratodasemana.ui.common.totalTimeText

/** Tela 2: detalhes de uma receita. */
@Composable
fun RecipeDetailScreen(
    viewModel: RecipeDetailViewModel,
    onBack: () -> Unit,
    onPlanRecipe: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    RecipeDetailContent(
        uiState = uiState,
        onBack = onBack,
        onRetry = viewModel::onRetry,
        onPlanRecipe = onPlanRecipe,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecipeDetailContent(
    uiState: RecipeDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onPlanRecipe: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = (uiState as? RecipeDetailUiState.Success)?.recipe?.name
                            ?: stringResource(R.string.detail_title),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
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
        floatingActionButton = {
            // O botão só aparece quando a receita foi carregada.
            if (uiState is RecipeDetailUiState.Success) {
                ExtendedFloatingActionButton(
                    onClick = onPlanRecipe,
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text(stringResource(R.string.action_plan_recipe)) },
                )
            }
        },
    ) { innerPadding ->
        AnimatedContent(
            targetState = uiState,
            contentKey = { it::class },
            modifier = Modifier.padding(innerPadding),
            label = "recipeDetailContent",
        ) { state ->
            when (state) {
                RecipeDetailUiState.Loading -> LoadingState(stringResource(R.string.detail_loading))
                is RecipeDetailUiState.Error -> ErrorState(reason = state.reason, onRetry = onRetry)
                is RecipeDetailUiState.Success -> RecipeDetailBody(recipe = state.recipe)
            }
        }
    }
}

@Composable
private fun RecipeDetailBody(recipe: Recipe) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        // Espaço extra no fim para o botão flutuante não cobrir o último passo.
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            RecipeImage(
                imageUrl = recipe.imageUrl,
                contentDescription = stringResource(R.string.recipe_image_description, recipe.name),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f),
            )
        }
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = recipe.name,
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = stringResource(
                        R.string.recipe_meta,
                        cuisineText(recipe.cuisine),
                        totalTimeText(recipe.totalTimeMinutes),
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(
                        R.string.detail_extra,
                        ratingText(recipe.rating),
                        recipe.servings?.let { pluralStringResource(R.plurals.detail_servings, it, it) }
                            ?: stringResource(R.string.detail_servings_unknown),
                        recipe.difficulty ?: stringResource(R.string.detail_difficulty_unknown),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        item { SectionTitle(stringResource(R.string.detail_ingredients)) }
        if (recipe.ingredients.isEmpty()) {
            item { BodyText(stringResource(R.string.detail_no_ingredients)) }
        } else {
            items(recipe.ingredients) { ingredient ->
                BodyText(stringResource(R.string.detail_ingredient_item, ingredient))
            }
        }
        item { SectionTitle(stringResource(R.string.detail_instructions)) }
        if (recipe.instructions.isEmpty()) {
            item { BodyText(stringResource(R.string.detail_no_instructions)) }
        } else {
            itemsIndexed(recipe.instructions) { index, step ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.detail_step_number, index + 1),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(end = 8.dp),
                    )
                    Text(text = step, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp)
            .semantics { heading() },
    )
}

@Composable
private fun BodyText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.fillMaxWidth(),
    )
}
