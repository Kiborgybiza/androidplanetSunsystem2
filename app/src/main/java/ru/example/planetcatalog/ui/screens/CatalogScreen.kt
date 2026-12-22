package ru.example.planetcatalog.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ru.example.planetcatalog.domain.model.Planet
import ru.example.planetcatalog.domain.model.PlanetGroup
import ru.example.planetcatalog.ui.CatalogUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    state: CatalogUiState,
    showFilterBadge: Boolean,
    onRetry: () -> Unit,
    onFiltersClick: () -> Unit,
    onPlanetClick: (Int) -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Солнечная система") },
                actions = {
                    IconButton(onClick = onFiltersClick) {
                        BadgedBox(
                            badge = {
                                // Точка видна, только если текущий фильтр не стандартный.
                                if (showFilterBadge) Badge()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = "Поиск и фильтрация"
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            ApiInfoCard(isLoading = state.isLoading, onRefresh = onRetry)

            if (!state.filter.isDefault()) {
                ActiveFilterCard(state)
            }
            if (state.isLoading && state.planets.isNotEmpty()) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            if (state.errorMessage != null && state.planets.isNotEmpty()) {
                ErrorBanner(message = state.errorMessage, onRetry = onRetry)
            }

            Box(modifier = Modifier.weight(1f)) {
                when {
                    state.isLoading && state.planets.isEmpty() -> LoadingState()
                    state.errorMessage != null && state.planets.isEmpty() -> {
                        ErrorState(message = state.errorMessage, onRetry = onRetry)
                    }
                    state.planets.isEmpty() -> EmptyState()
                    else -> PlanetList(planets = state.planets, onPlanetClick = onPlanetClick)
                }
            }
        }
    }
}

@Composable
private fun ActiveFilterCard(state: CatalogUiState) {
    val filter = state.filter
    val groupName = when (filter.group) {
        PlanetGroup.ALL -> "все группы"
        PlanetGroup.TERRESTRIAL -> "земная группа"
        PlanetGroup.GIANT -> "гиганты"
    }
    Card(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        )
    ) {
        Text(
            text = buildString {
                append("Фильтр: ")
                if (filter.nameQuery.isNotBlank()) append("«${filter.nameQuery}», ")
                if (filter.minDiameterKm > 0.0) {
                    append("от ${filter.minDiameterKm.toLong()} км, ")
                }
                append(groupName)
            },
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun ApiInfoCard(isLoading: Boolean, onRefresh: () -> Unit) {
    Card(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "IMCCE Miriade",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Основной источник: эфемериды Парижской обсерватории",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Button(onClick = onRefresh, enabled = !isLoading) {
                Text("Обновить")
            }
        }
    }
}

@Composable
private fun ErrorBanner(message: String, onRetry: () -> Unit) {
    Card(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onRetry) { Text("Повторить") }
        }
    }
}

@Composable
private fun PlanetList(
    planets: List<Planet>,
    onPlanetClick: (Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Найдено планет: ${planets.size}. Нажмите на карточку для подробностей.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        items(items = planets, key = { planet -> planet.id }) { planet ->
            PlanetCard(planet = planet, onClick = { onPlanetClick(planet.id) })
        }
    }
}

@Composable
private fun PlanetCard(planet: Planet, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(60.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = planet.nameRu.take(1),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = planet.nameRu,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = planet.name,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 2.dp)
                )
                Text(
                    text = if (planet.source == "IMCCE Miriade") {
                        "Вращение: ${planet.rotationRateDegPerDay.formatValue()} °/сут\n" +
                            "Модель: ${planet.physicalModel ?: "IAU"}"
                    } else {
                        "До Солнца: ${planet.distanceMillionKm ?: "—"} млн км\n" +
                            "Скорость: ${planet.velocityKmPerSecond ?: "—"} км/с"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}

private fun Double?.formatValue(): String =
    this?.let { "%.2f".format(it) } ?: "Нет данных"
