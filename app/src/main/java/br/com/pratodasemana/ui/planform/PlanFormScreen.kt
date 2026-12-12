package br.com.pratodasemana.ui.planform

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.pratodasemana.R
import br.com.pratodasemana.domain.model.WeekDay
import br.com.pratodasemana.ui.common.ErrorState
import br.com.pratodasemana.ui.common.LoadingState
import br.com.pratodasemana.ui.common.RecipeImage
import br.com.pratodasemana.ui.common.labelRes

/** Tela 3: formulário para agendar a receita em um dia da semana. */
@Composable
fun PlanFormScreen(
    viewModel: PlanFormViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Depois de salvar, avança para o plano da semana.
    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) onSaved()
    }

    PlanFormContent(
        uiState = uiState,
        onBack = onBack,
        onRetry = viewModel::onRetry,
        onDaySelected = viewModel::onDaySelected,
        onServingsChange = viewModel::onServingsChange,
        onNoteChange = viewModel::onNoteChange,
        onSave = viewModel::onSave,
        onSaveFailureShown = viewModel::onSaveFailureShown,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlanFormContent(
    uiState: PlanFormUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onDaySelected: (WeekDay) -> Unit,
    onServingsChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onSave: () -> Unit,
    onSaveFailureShown: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val saveErrorMessage = stringResource(R.string.form_save_error)
    LaunchedEffect(uiState.saveFailed) {
        if (uiState.saveFailed) {
            snackbarHostState.showSnackbar(saveErrorMessage)
            onSaveFailureShown()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.form_title)) },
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
            targetState = uiState.recipe,
            contentKey = { it::class },
            modifier = Modifier.padding(innerPadding),
            label = "planFormContent",
        ) { recipe ->
            when (recipe) {
                PlanFormRecipe.Loading -> LoadingState(stringResource(R.string.detail_loading))
                is PlanFormRecipe.Error -> ErrorState(reason = recipe.reason, onRetry = onRetry)
                is PlanFormRecipe.Loaded -> PlanForm(
                    recipe = recipe,
                    uiState = uiState,
                    onDaySelected = onDaySelected,
                    onServingsChange = onServingsChange,
                    onNoteChange = onNoteChange,
                    onSave = onSave,
                )
            }
        }
    }
}

@Composable
private fun PlanForm(
    recipe: PlanFormRecipe.Loaded,
    uiState: PlanFormUiState,
    onDaySelected: (WeekDay) -> Unit,
    onServingsChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onSave: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RecipeImage(
                imageUrl = recipe.imageUrl,
                contentDescription = null,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(64.dp),
            )
            Text(
                text = recipe.name,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .padding(start = 12.dp)
                    .semantics { heading() },
            )
        }

        // Campo 1: dia da semana (obrigatório)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.form_day_label),
                style = MaterialTheme.typography.titleMedium,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                WeekDay.entries.forEach { day ->
                    FilterChip(
                        selected = uiState.day == day,
                        onClick = { onDaySelected(day) },
                        label = { Text(stringResource(day.labelRes())) },
                    )
                }
            }
            uiState.errors.day?.let { FieldErrorText(text = stringResource(R.string.form_error_day_required)) }
        }

        // Campo 2: porções (obrigatório, de 1 a 20)
        val servingsError = uiState.errors.servings?.let { servingsErrorText(it) }
        OutlinedTextField(
            value = uiState.servingsText,
            onValueChange = onServingsChange,
            label = { Text(stringResource(R.string.form_servings_label)) },
            supportingText = {
                Text(servingsError ?: stringResource(R.string.form_servings_hint))
            },
            isError = servingsError != null,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .semantics { if (servingsError != null) error(servingsError) },
        )

        // Campo 3: observação (opcional, até 120 caracteres)
        val noteError = uiState.errors.note?.let {
            stringResource(R.string.form_error_note_too_long, PlanFormValidator.MAX_NOTE_LENGTH)
        }
        OutlinedTextField(
            value = uiState.note,
            onValueChange = onNoteChange,
            label = { Text(stringResource(R.string.form_note_label)) },
            supportingText = {
                Text(
                    noteError ?: stringResource(
                        R.string.form_note_counter,
                        uiState.note.trim().length,
                        PlanFormValidator.MAX_NOTE_LENGTH,
                    ),
                )
            },
            isError = noteError != null,
            minLines = 2,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .semantics { if (noteError != null) error(noteError) },
        )

        Button(
            onClick = onSave,
            enabled = !uiState.isSaving,
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth(),
        ) {
            if (uiState.isSaving) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            } else {
                Icon(Icons.Filled.Check, contentDescription = null)
            }
            Text(text = stringResource(R.string.action_save_plan), modifier = Modifier.padding(start = 8.dp))
        }
    }
}

@Composable
private fun servingsErrorText(error: FieldError): String = when (error) {
    FieldError.REQUIRED -> stringResource(R.string.form_error_servings_required)
    FieldError.NOT_A_NUMBER, FieldError.OUT_OF_RANGE, FieldError.TOO_LONG -> stringResource(
        R.string.form_error_servings_range,
        PlanFormValidator.MIN_SERVINGS,
        PlanFormValidator.MAX_SERVINGS,
    )
}

@Composable
private fun FieldErrorText(text: String) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}
