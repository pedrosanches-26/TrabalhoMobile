package br.com.pratodasemana.ui.recipes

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.pratodasemana.R
import br.com.pratodasemana.domain.model.RecipeSummary
import br.com.pratodasemana.ui.common.EmptyState
import br.com.pratodasemana.ui.common.ErrorState
import br.com.pratodasemana.ui.common.LoadingState
import br.com.pratodasemana.ui.common.RecipeImage
import br.com.pratodasemana.ui.common.cuisineText
import br.com.pratodasemana.ui.common.ratingText
import br.com.pratodasemana.ui.common.totalTimeText

/** Tela 1: busca de receitas na API. */
@Composable
fun RecipeListScreen(
    viewModel: RecipeListViewModel,
    onRecipeClick: (recipeId: Int) -> Unit,
    onOpenMealPlan: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    RecipeListContent(
        uiState = uiState,
        onQueryChange = viewModel::onQueryChange,
        onRetry = viewModel::onRetry,
        onRecipeClick = onRecipeClick,
        onOpenMealPlan = onOpenMealPlan,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecipeListContent(
    uiState: RecipeListUiState,
    onQueryChange: (String) -> Unit,
    onRetry: () -> Unit,
    onRecipeClick: (Int) -> Unit,
    onOpenMealPlan: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.recipes_title),
                        modifier = Modifier.semantics { heading() },
                    )
                },
                actions = {
                    IconButton(onClick = onOpenMealPlan) {
                        Icon(Icons.Filled.DateRange, contentDescription = stringResource(R.string.action_open_plan))
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            SearchField(
                query = uiState.query,
                onQueryChange = onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )
            // Animação implícita: troca suave entre carregando, erro, vazio e lista.
            AnimatedContent(
                targetState = uiState.content,
                contentKey = { it::class },
                label = "recipeListContent",
            ) { content ->
                when (content) {
                    RecipeListContent.Loading -> LoadingState(stringResource(R.string.recipes_loading))
                    is RecipeListContent.Error -> ErrorState(reason = content.reason, onRetry = onRetry)
                    is RecipeListContent.Empty -> EmptyState(
                        title = stringResource(R.string.recipes_empty_title),
                        message = if (content.query.isEmpty()) {
                            stringResource(R.string.recipes_empty_catalog)
                        } else {
                            stringResource(R.string.recipes_empty_message, content.query)
                        },
                    )
                    is RecipeListContent.Success -> RecipeList(
                        recipes = content.recipes,
                        onRecipeClick = onRecipeClick,
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier,
        singleLine = true,
        label = { Text(stringResource(R.string.search_label)) },
        placeholder = { Text(stringResource(R.string.search_placeholder)) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Filled.Clear, contentDescription = stringResource(R.string.action_clear_search))
                }
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
    )
}

@Composable
private fun RecipeList(
    recipes: List<RecipeSummary>,
    onRecipeClick: (Int) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = pluralStringResource(R.plurals.recipes_count, recipes.size, recipes.size),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        items(items = recipes, key = { it.id }) { recipe ->
            RecipeCard(recipe = recipe, onClick = { onRecipeClick(recipe.id) })
        }
    }
}

@Composable
private fun RecipeCard(recipe: RecipeSummary, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClickLabel = stringResource(R.string.action_open_recipe),
                role = Role.Button,
                onClick = onClick,
            ),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RecipeImage(
                imageUrl = recipe.imageUrl,
                contentDescription = null,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(80.dp),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = recipe.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(
                        R.string.recipe_meta,
                        cuisineText(recipe.cuisine),
                        totalTimeText(recipe.totalTimeMinutes),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = ratingText(recipe.rating),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        }
    }
}
