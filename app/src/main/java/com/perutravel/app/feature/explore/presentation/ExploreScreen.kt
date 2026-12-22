package com.perutravel.app.feature.explore.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.perutravel.app.core.designsystem.DemoDataBanner
import com.perutravel.app.core.designsystem.PeruTravelEmptyState
import com.perutravel.app.feature.destination.domain.DestinationCategory
import com.perutravel.app.feature.home.presentation.DestinationSummaryCard
import com.perutravel.app.feature.map.presentation.MapScreen

@Composable
fun ExploreScreen(
    onOpenDestination: (String) -> Unit,
    viewModel: ExploreViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showMap by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        if (showMap) {
            MapScreen(
                onBack = { showMap = false },
                onOpenDestination = onOpenDestination
            )
            return@Column
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Explorar",
                    style = MaterialTheme.typography.headlineMedium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !showMap,
                        onClick = { showMap = false },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.FormatListBulleted,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        label = { Text("Lista") }
                    )
                    FilterChip(
                        selected = showMap,
                        onClick = { showMap = true },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Map,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        label = { Text("Mapa") }
                    )
                }
            }
            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onQueryChange("") }) {
                            Icon(Icons.Outlined.Clear, contentDescription = "Limpiar búsqueda")
                        }
                    }
                },
                placeholder = { Text("Buscar por destino o región...") }
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = state.selectedCategory == null,
                        onClick = { viewModel.onSelectCategory(null) },
                        label = { Text("Todos") }
                    )
                }
                items(DestinationCategory.entries) { category ->
                    FilterChip(
                        selected = state.selectedCategory == category,
                        onClick = { viewModel.onSelectCategory(category) },
                        label = { Text(category.label) }
                    )
                }
            }
            DemoDataBanner()
        }

        if (state.destinations.isEmpty()) {
            PeruTravelEmptyState(
                title = "Sin coincidencias",
                description = "Prueba con otra región o limpia el filtro de categoría.",
                actionLabel = "Limpiar filtros",
                onAction = {
                    viewModel.onQueryChange("")
                    viewModel.onSelectCategory(null)
                }
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.destinations, key = { it.id }) { destination ->
                    DestinationSummaryCard(
                        destination = destination,
                        isFavorite = destination.id in state.favoriteIds,
                        ratingSummary = state.ratingsByDestination[destination.id],
                        onClick = { onOpenDestination(destination.id) },
                        onToggleFavorite = { viewModel.toggleFavorite(destination.id) }
                    )
                }
            }
        }
    }
}
