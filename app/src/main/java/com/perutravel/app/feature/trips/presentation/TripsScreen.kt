package com.perutravel.app.feature.trips.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.perutravel.app.core.designsystem.PeruTravelEmptyState
import com.perutravel.app.core.designsystem.SectionHeader
import com.perutravel.app.feature.home.presentation.DestinationSummaryCard

@Composable
fun TripsScreen(
    onOpenExplore: () -> Unit,
    onOpenPlanner: () -> Unit,
    onOpenDestination: (String) -> Unit,
    viewModel: TripsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                text = "Mis viajes",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "Itinerarios y favoritos guardados localmente en Room.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (state.trips.isEmpty() && state.favoriteDestinations.isEmpty()) {
            PeruTravelEmptyState(
                title = "Aún no tienes viajes ni favoritos",
                description = "Crea un itinerario en Planificar o guarda destinos desde Explorar.",
                actionLabel = "Explorar destinos",
                onAction = onOpenExplore
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (state.trips.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = "Itinerarios (${state.trips.size})",
                            actionLabel = "Editar",
                            onAction = onOpenPlanner
                        )
                    }
                    items(state.trips, key = { it.id }) { trip ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenPlanner),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(trip.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "${trip.startDateIso} al ${trip.endDateIso} · ${trip.items.size} ${if (trip.items.size == 1) "actividad" else "actividades"}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                if (state.favoriteDestinations.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = "Favoritos (${state.favoriteDestinations.size})",
                            actionLabel = "Explorar",
                            onAction = onOpenExplore
                        )
                    }
                    items(state.favoriteDestinations, key = { it.id }) { destination ->
                        DestinationSummaryCard(
                            destination = destination,
                            isFavorite = true,
                            onClick = { onOpenDestination(destination.id) },
                            onToggleFavorite = { viewModel.toggleFavorite(destination.id) }
                        )
                    }
                }
            }
        }
    }
}
