package ru.example.planetcatalog.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ru.example.planetcatalog.domain.model.PlanetGroup
import ru.example.planetcatalog.ui.FiltersUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FiltersScreen(
    state: FiltersUiState,
    onNameChange: (String) -> Unit,
    onMinDiameterChange: (String) -> Unit,
    onGroupChange: (PlanetGroup) -> Unit,
    onReset: () -> Unit,
    onApply: () -> Unit,
    onBackClick: () -> Unit,
    onCloseHandled: () -> Unit
) {
    // Возврат происходит только после успешной записи настроек в DataStore.
    LaunchedEffect(state.closeScreen) {
        if (state.closeScreen) {
            onBackClick()
            onCloseHandled()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Поиск и фильтрация") },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Text(
                    text = "Настройки сохранятся в DataStore и останутся после выгрузки приложения из памяти.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp)
                )
            }

            OutlinedTextField(
                value = state.nameQuery,
                onValueChange = onNameChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Название планеты") },
                placeholder = { Text("Например, Марс или Mars") },
                singleLine = true
            )

            OutlinedTextField(
                value = state.minDiameterInput,
                onValueChange = onMinDiameterChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Минимальный диаметр, км") },
                placeholder = { Text("Пусто или 0 — без ограничения") },
                supportingText = { Text("Можно ввести целое или дробное число") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true
            )

            Text(
                text = "Группа планет",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = state.group == PlanetGroup.ALL,
                    onClick = { onGroupChange(PlanetGroup.ALL) },
                    label = { Text("Все планеты") }
                )
                FilterChip(
                    selected = state.group == PlanetGroup.TERRESTRIAL,
                    onClick = { onGroupChange(PlanetGroup.TERRESTRIAL) },
                    label = { Text("Земная группа: Меркурий — Марс") }
                )
                FilterChip(
                    selected = state.group == PlanetGroup.GIANT,
                    onClick = { onGroupChange(PlanetGroup.GIANT) },
                    label = { Text("Гиганты: Юпитер — Нептун") }
                )
            }

            if (state.errorMessage != null) {
                Text(
                    text = state.errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Button(
                onClick = onApply,
                enabled = !state.isSaving,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Готово")
                }
            }
            OutlinedButton(
                onClick = onReset,
                enabled = !state.isSaving,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Сбросить настройки")
            }
        }
    }
}
