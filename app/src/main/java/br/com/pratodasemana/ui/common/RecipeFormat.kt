package br.com.pratodasemana.ui.common

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import br.com.pratodasemana.R
import br.com.pratodasemana.domain.model.WeekDay
import java.util.Locale

/** Textos de apoio das receitas; cada valor opcional ausente vira um texto padrão. */
@Composable
fun cuisineText(cuisine: String?): String = cuisine ?: stringResource(R.string.cuisine_unknown)

@Composable
fun totalTimeText(totalTimeMinutes: Int?): String =
    totalTimeMinutes?.let { stringResource(R.string.time_minutes, it) } ?: stringResource(R.string.time_unknown)

@Composable
fun ratingText(rating: Double?): String =
    rating?.let { stringResource(R.string.rating_value, String.format(Locale.getDefault(), "%.1f", it)) }
        ?: stringResource(R.string.rating_unknown)

@StringRes
fun WeekDay.labelRes(): Int = when (this) {
    WeekDay.MONDAY -> R.string.weekday_monday
    WeekDay.TUESDAY -> R.string.weekday_tuesday
    WeekDay.WEDNESDAY -> R.string.weekday_wednesday
    WeekDay.THURSDAY -> R.string.weekday_thursday
    WeekDay.FRIDAY -> R.string.weekday_friday
    WeekDay.SATURDAY -> R.string.weekday_saturday
    WeekDay.SUNDAY -> R.string.weekday_sunday
}
