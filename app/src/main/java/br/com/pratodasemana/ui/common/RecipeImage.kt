package br.com.pratodasemana.ui.common

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material3.MaterialTheme
import coil3.compose.AsyncImage

/** Foto da receita carregada da internet (Coil). Sem URL, mostra só o fundo neutro. */
@Composable
fun RecipeImage(
    imageUrl: String?,
    contentDescription: String?,
    shape: Shape,
    modifier: Modifier = Modifier,
) {
    AsyncImage(
        model = imageUrl,
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
    )
}
