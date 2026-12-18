package com.perutravel.app.feature.planner.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.perutravel.app.core.designsystem.PeruTravelEmptyState
import com.perutravel.app.feature.destination.domain.Destination
import com.perutravel.app.feature.planner.domain.Trip

@Composable
fun PlannerScreen(
    viewModel: PlannerViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showNewTripDialog by remember { mutableStateOf(false) }
    var activeTripForActivity by remember { mutableStateOf<Trip?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Planificador",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Itinerarios diarios guardados en Room.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(onClick = {
                viewModel.clearValidationError()
                showNewTripDialog = true
            }) {
                Icon(Icons.Outlined.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Nuevo")
            }
        }

        if (state.trips.isEmpty()) {
            Column(modifier = Modifier.fillMaxSize()) {
                PeruTravelEmptyState(
                    title = "Crea tu primer itinerario",
                    description = "Organiza tus días de viaje y agrega actividades locales sin conexión.",
                    actionLabel = "Crear viaje",
                    onAction = {
                        viewModel.clearValidationError()
                        showNewTripDialog = true
                    },
                    modifier = Modifier.weight(1f)
                )
                PendingServicesNoteCard(
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            val destinationNamesById = remember(state.destinations) {
                state.destinations.associate { it.id to it.name }
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.trips, key = { it.id }) { trip ->
                    TripCard(
                        trip = trip,
                        destinationNamesById = destinationNamesById,
                        onAddActivity = {
                            viewModel.clearValidationError()
                            activeTripForActivity = trip
                        },
                        onDeleteTrip = { viewModel.deleteTrip(trip.id) },
                        onDeleteActivity = { itemId -> viewModel.deleteActivity(itemId) }
                    )
                }

                item {
                    PendingServicesNoteCard()
                }
            }
        }
    }

    if (showNewTripDialog) {
        NewTripDialog(
            validationError = state.validationError,
            onDismiss = {
                viewModel.clearValidationError()
                showNewTripDialog = false
            },
            onConfirm = { title, startDate, daysCount, notes ->
                val created = viewModel.createTrip(title, startDate, daysCount, notes)
                if (created) showNewTripDialog = false
            }
        )
    }

    activeTripForActivity?.let { trip ->
        NewActivityDialog(
            trip = trip,
            destinations = state.destinations,
            validationError = state.validationError,
            onDismiss = {
                viewModel.clearValidationError()
                activeTripForActivity = null
            },
            onConfirm = { dayNumber, timeLabel, title, destinationId, notes ->
                val added = viewModel.addActivity(
                    trip = trip,
                    dayNumber = dayNumber,
                    timeLabel = timeLabel,
                    title = title,
                    destinationId = destinationId,
                    notes = notes
                )
                if (added) activeTripForActivity = null
            }
        )
    }
}

@Composable
private fun TripCard(
    trip: Trip,
    destinationNamesById: Map<String, String>,
    onAddActivity: () -> Unit,
    onDeleteTrip: () -> Unit,
    onDeleteActivity: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = trip.title,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "${trip.startDateIso} al ${trip.endDateIso} · ${trip.daysCount} ${if (trip.daysCount == 1) "día" else "días"}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (trip.notes.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = trip.notes,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = onDeleteTrip) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Eliminar viaje"
                    )
                }
            }

            if (trip.items.isNotEmpty()) {
                HorizontalDivider()
                val grouped = trip.items.groupBy { it.dayNumber }.toSortedMap()
                grouped.forEach { (day, items) ->
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Día $day",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        items.forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${item.timeLabel} · ${item.title}",
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    val linkedName = item.destinationId?.let { destinationNamesById[it] }
                                    if (linkedName != null) {
                                        Text(
                                            text = "Destino: $linkedName",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                    if (item.notes.isNotEmpty()) {
                                        Text(
                                            text = item.notes,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(onClick = { onDeleteActivity(item.id) }) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = "Eliminar actividad"
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Text(
                    text = "Aún no has agregado actividades para este viaje.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            OutlinedButton(
                onClick = onAddActivity,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Agregar actividad")
            }
        }
    }
}

@Composable
private fun PendingServicesNoteCard(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("Servicios externos pendientes (Fase 8+)", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Mapas/rutas reales, clima y asistente IA siguen deshabilitados hasta configurar credenciales y backend. No se dibujan rutas simuladas.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun NewTripDialog(
    validationError: String?,
    onDismiss: () -> Unit,
    onConfirm: (title: String, startDateIso: String, daysCount: Int, notes: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf("2027-05-10") }
    var daysCount by remember { mutableIntStateOf(3) }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nuevo viaje") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Nombre del viaje") },
                    placeholder = { Text("Ej. Cusco y Puno") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = startDate,
                    onValueChange = { startDate = it },
                    label = { Text("Fecha inicio (AAAA-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Duración (días)", style = MaterialTheme.typography.bodyLarge)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { if (daysCount > 1) daysCount-- }
                        ) {
                            Icon(Icons.Outlined.Remove, contentDescription = "Reducir días")
                        }
                        Text("$daysCount", style = MaterialTheme.typography.titleMedium)
                        IconButton(
                            onClick = { if (daysCount < 30) daysCount++ }
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = "Aumentar días")
                        }
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notas (opcional)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                if (validationError != null) {
                    Text(
                        text = validationError,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(title, startDate, daysCount, notes) }) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun NewActivityDialog(
    trip: Trip,
    destinations: List<Destination>,
    validationError: String?,
    onDismiss: () -> Unit,
    onConfirm: (
        dayNumber: Int,
        timeLabel: String,
        title: String,
        destinationId: String?,
        notes: String
    ) -> Unit
) {
    var selectedDay by remember { mutableIntStateOf(1) }
    var timeLabel by remember { mutableStateOf("09:00") }
    var title by remember { mutableStateOf("") }
    var selectedDestinationId by remember { mutableStateOf<String?>(null) }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Agregar actividad") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Día del viaje", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items((1..trip.daysCount).toList()) { day ->
                        FilterChip(
                            selected = selectedDay == day,
                            onClick = { selectedDay = day },
                            label = { Text("Día $day") }
                        )
                    }
                }
                OutlinedTextField(
                    value = timeLabel,
                    onValueChange = { timeLabel = it },
                    label = { Text("Hora referencial") },
                    placeholder = { Text("09:00") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Actividad") },
                    placeholder = { Text("Ej. Paseo en lancha a Uros") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (destinations.isNotEmpty()) {
                    Text("Vincular destino (opcional)", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(destinations, key = { it.id }) { destination ->
                            FilterChip(
                                selected = selectedDestinationId == destination.id,
                                onClick = {
                                    selectedDestinationId =
                                        if (selectedDestinationId == destination.id) null else destination.id
                                },
                                label = { Text(destination.name) }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notas (opcional)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                if (validationError != null) {
                    Text(
                        text = validationError,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(selectedDay, timeLabel, title, selectedDestinationId, notes)
                }
            ) {
                Text("Agregar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
