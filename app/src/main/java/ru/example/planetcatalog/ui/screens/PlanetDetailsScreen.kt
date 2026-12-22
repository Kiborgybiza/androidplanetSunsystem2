package ru.example.planetcatalog.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.example.planetcatalog.domain.model.Planet
import ru.example.planetcatalog.ui.DetailsUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanetDetailsScreen(
    state: DetailsUiState,
    onEpochInputChange: (String) -> Unit,
    onApplyEpoch: () -> Unit,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    isOffline: Boolean = false,
    onBackClick: () -> Unit,
    onRetry: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = state.planet?.nameRu ?: "Подробности",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                state.isLoading -> LoadingState()
                state.errorMessage != null -> {
                    ErrorState(message = state.errorMessage, onRetry = onRetry)
                }
                state.planet != null -> PlanetDetailsContent(
                    planet = state.planet,
                    epochInput = state.epochInput,
                    onEpochInputChange = onEpochInputChange,
                    onApplyEpoch = onApplyEpoch,
                    isFavorite = isFavorite,
                    onFavoriteClick = onFavoriteClick,
                    isOffline = isOffline
                )
                else -> EmptyState()
            }
        }
    }
}

@Composable
private fun PlanetDetailsContent(
    planet: Planet,
    epochInput: String,
    onEpochInputChange: (String) -> Unit,
    onApplyEpoch: () -> Unit,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    isOffline: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = planet.nameRu.take(1),
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = planet.source,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = planet.nameRu,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Text(
                    text = planet.name,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        // Повторное нажатие удаляет планету из Room, первое — сохраняет её локально.
        Button(
            onClick = onFavoriteClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (isFavorite) "В избранном — удалить" else "Добавить в избранное")
        }

        if (isOffline) {
            // Локальная страница показывает сохранённые значения и не делает сетевых запросов.
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Сохранено на устройстве",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Все физические эфемериды ниже прочитаны из Room. " +
                            "Интернет не требуется.\n" +
                            "Сохранённая эпоха: ${planet.epoch ?: "не указана"}",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Query: эпоха вычисления",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Примеры: now, 2026-12-21, 2460000.5",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Row(
                        modifier = Modifier.padding(top = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = epochInput,
                            onValueChange = onEpochInputChange,
                            modifier = Modifier.weight(1f),
                            label = { Text("Эпоха") },
                            singleLine = true
                        )
                        Button(onClick = onApplyEpoch) {
                            Text("Рассчитать")
                        }
                    }
                }
            }
        }

        if (planet.source == "IMCCE Miriade") {
            MiriadeDetails(planet)
        } else {
            FallbackDetails(planet)
        }
    }
}

@Composable
private fun MiriadeDetails(planet: Planet) {
    Text(
        text = "Физические эфемериды",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.SemiBold
    )
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        InfoCard(
            title = "Диаметр",
            value = planet.diameterKm.formatValue("км"),
            modifier = Modifier.weight(1f)
        )
        InfoCard(
            title = "Скорость вращения",
            value = planet.rotationRateDegPerDay.formatValue("°/сут"),
            modifier = Modifier.weight(1f)
        )
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        InfoCard(
            title = "До наблюдателя",
            value = planet.observerDistanceAu.formatValue("а.е."),
            modifier = Modifier.weight(1f)
        )
        InfoCard(
            title = "До Солнца",
            value = planet.heliocentricDistanceAu.formatValue("а.е."),
            modifier = Modifier.weight(1f)
        )
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        InfoCard(
            title = "Лучевая скорость",
            value = planet.radialVelocityKmPerSecond.formatValue("км/с"),
            modifier = Modifier.weight(1f)
        )
        InfoCard(
            title = "Видимая величина",
            value = planet.visualMagnitude.formatValue("mag"),
            modifier = Modifier.weight(1f)
        )
    }
    DescriptionCard(
        title = "Параметры вычисления",
        text = "Модель: ${planet.physicalModel ?: "Не указана"}\n" +
            "Эпоха: ${planet.epoch ?: "Не указана"}"
    )
}

@Composable
private fun FallbackDetails(planet: Planet) {
    Text(
        text = "Данные резервного источника",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.SemiBold
    )
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        InfoCard(
            title = "До Солнца",
            value = "${planet.distanceMillionKm ?: "Нет данных"} млн км",
            modifier = Modifier.weight(1f)
        )
        InfoCard(
            title = "Орбитальная скорость",
            value = "${planet.velocityKmPerSecond ?: "Нет данных"} км/с",
            modifier = Modifier.weight(1f)
        )
    }
    DescriptionCard(
        title = "Описание",
        text = planet.description ?: "Описание отсутствует"
    )
}

@Composable
private fun DescriptionCard(title: String, text: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun InfoCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}

private fun Double?.formatValue(unit: String): String =
    this?.let { "${"%.3f".format(it)} $unit" } ?: "Нет данных"
