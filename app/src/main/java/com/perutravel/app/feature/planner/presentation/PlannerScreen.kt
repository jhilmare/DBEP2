package com.perutravel.app.feature.planner.presentation

import com.perutravel.app.core.common.CurrencyFormatter
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Title
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.perutravel.app.core.designsystem.PeruTravelEmptyState
import com.perutravel.app.core.designsystem.SectionHeader
import com.perutravel.app.feature.booking.domain.Booking
import com.perutravel.app.feature.destination.domain.Destination
import com.perutravel.app.feature.planner.domain.ItineraryItem
import com.perutravel.app.feature.planner.domain.Trip
import com.perutravel.app.feature.planner.domain.TripValidator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PlannerScreen(
    onOpenBooking: (destinationId: String) -> Unit = {},
    viewModel: PlannerViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showNewTripDialog by remember { mutableStateOf(false) }
    var tripToEdit by remember { mutableStateOf<Trip?>(null) }
    var activeTripForActivity by remember { mutableStateOf<Trip?>(null) }
    var selectedBookingForDetail by remember { mutableStateOf<Booking?>(null) }
    var tripToDelete by remember { mutableStateOf<Trip?>(null) }
    var activityIdToDelete by remember { mutableStateOf<String?>(null) }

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
                    text = "Planificador de Viajes",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Itinerarios y reservas guardadas en la BD SQLite local",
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

        if (state.trips.isEmpty() && state.bookings.isEmpty()) {
            Column(modifier = Modifier.fillMaxSize()) {
                PeruTravelEmptyState(
                    title = "Comienza a planificar tu viaje",
                    description = "Agrega tus fechas, actividades diarias y vincúlalas con los destinos turísticos del Perú.",
                    actionLabel = "+ Crear Nuevo Itinerario",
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Sección de Reservas de Tours Confirmadas en SQLite
                if (state.bookings.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = "Reservas de Tour Seleccionadas (${state.bookings.size})",
                            actionLabel = "Gestionar",
                            onAction = {
                                val firstDestId = state.bookings.firstOrNull()?.destinationId ?: "cusco-machupicchu"
                                onOpenBooking(firstDestId)
                            }
                        )
                    }

                    items(state.bookings, key = { it.id }) { booking ->
                        BookingPlanCard(
                            booking = booking,
                            currencyCode = state.currencyCode,
                            onConsultDetails = {
                                selectedBookingForDetail = booking
                            },
                            onOpenBookingScreen = {
                                onOpenBooking(booking.destinationId)
                            }
                        )
                    }
                }

                // Sección de Itinerarios Creados
                if (state.trips.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = "Itinerarios Creados (${state.trips.size})"
                        )
                    }

                    items(state.trips, key = { it.id }) { trip ->
                        TripCard(
                            trip = trip,
                            destinationNamesById = destinationNamesById,
                            onEditTrip = {
                                viewModel.clearValidationError()
                                tripToEdit = trip
                            },
                            onAddActivity = {
                                viewModel.clearValidationError()
                                activeTripForActivity = trip
                            },
                            onDeleteTrip = { tripToDelete = trip },
                            onMoveActivityDay = { item, delta ->
                                viewModel.moveActivityDay(trip, item, delta)
                            },
                            onDeleteActivity = { itemId -> activityIdToDelete = itemId }
                        )
                    }
                }

                item {
                    PendingServicesNoteCard()
                }
            }
        }
    }

    // Confirmación antes de eliminar un itinerario
    tripToDelete?.let { trip ->
        AlertDialog(
            onDismissRequest = { tripToDelete = null },
            title = { Text("¿Eliminar itinerario?") },
            text = {
                Text(
                    "Se eliminará \"${trip.title}\" junto con todas sus actividades diarias guardadas. Esta acción no se puede deshacer."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteTrip(trip.id)
                        tripToDelete = null
                    }
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { tripToDelete = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Confirmación antes de eliminar una actividad
    activityIdToDelete?.let { itemId ->
        AlertDialog(
            onDismissRequest = { activityIdToDelete = null },
            title = { Text("¿Eliminar actividad?") },
            text = {
                Text("Esta actividad se quitará del itinerario.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteActivity(itemId)
                        activityIdToDelete = null
                    }
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { activityIdToDelete = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Modal de Detalle Completo de Reserva
    selectedBookingForDetail?.let { booking ->
        BookingDetailDialog(
            booking = booking,
            currencyCode = state.currencyCode,
            onDismiss = { selectedBookingForDetail = null },
            onGoToBookingScreen = {
                selectedBookingForDetail = null
                onOpenBooking(booking.destinationId)
            }
        )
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

    tripToEdit?.let { editing ->
        NewTripDialog(
            initialTrip = editing,
            validationError = state.validationError,
            onDismiss = {
                viewModel.clearValidationError()
                tripToEdit = null
            },
            onConfirm = { title, startDate, daysCount, notes ->
                val updated = viewModel.updateTrip(editing, title, startDate, daysCount, notes)
                if (updated) tripToEdit = null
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
private fun BookingPlanCard(
    booking: Booking,
    currencyCode: String,
    onConsultDetails: () -> Unit,
    onOpenBookingScreen: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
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
                        text = booking.destinationName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "🗓️ Fecha Tour: ${booking.bookingDateIso}  •  👥 ${booking.numberOfTravelers} ${if (booking.numberOfTravelers == 1) "pasajero" else "pasajeros"}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Medium
                    )
                }

                AssistChip(
                    onClick = onConsultDetails,
                    label = { Text("CONFIRMADA", fontWeight = FontWeight.Bold) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        labelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Pasajero: ${booking.userName}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Monto Total: ${CurrencyFormatter.format(booking.totalPricePen, currencyCode)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(onClick = onConsultDetails) {
                    Icon(Icons.Outlined.Info, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Consultar Info")
                }
            }
        }
    }
}

@Composable
private fun BookingDetailDialog(
    booking: Booking,
    currencyCode: String,
    onDismiss: () -> Unit,
    onGoToBookingScreen: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                Icons.Outlined.ConfirmationNumber,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
        },
        title = {
            Text("Detalle de Reserva (SQLite)", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Destino / Tour:", style = MaterialTheme.typography.labelSmall)
                        Text(booking.destinationName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }

                Text("• Código BD SQLite: ${booking.id}", style = MaterialTheme.typography.bodyMedium)
                Text("• Pasajero Principal: ${booking.userName}", style = MaterialTheme.typography.bodyMedium)
                Text("• Correo de contacto: ${booking.userEmail}", style = MaterialTheme.typography.bodyMedium)
                Text("• Fecha del Tour: ${booking.bookingDateIso}", style = MaterialTheme.typography.bodyMedium)
                Text("• Pasajeros incluidos: ${booking.numberOfTravelers}", style = MaterialTheme.typography.bodyMedium)
                Text("• Monto total abonado: ${CurrencyFormatter.format(booking.totalPricePen, currencyCode)}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text("• Estado actual: ${booking.status.label}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                Text("• Fecha de registro: ${booking.createdAtIso}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                if (booking.specialRequests.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("• Solicitudes especiales:", style = MaterialTheme.typography.labelMedium)
                    Text(booking.specialRequests, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        },
        confirmButton = {
            Button(onClick = onGoToBookingScreen) {
                Text("Gestionar en Reservas")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )
}

@Composable
private fun TripCard(
    trip: Trip,
    destinationNamesById: Map<String, String>,
    onEditTrip: () -> Unit,
    onAddActivity: () -> Unit,
    onDeleteTrip: () -> Unit,
    onMoveActivityDay: (ItineraryItem, Int) -> Unit,
    onDeleteActivity: (String) -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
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
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "🗓️ ${trip.startDateIso}  ➔  ${trip.endDateIso}  •  ${trip.daysCount} ${if (trip.daysCount == 1) "día" else "días"}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onEditTrip) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Editar viaje",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onDeleteTrip) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Eliminar viaje",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            if (trip.items.isNotEmpty()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                val grouped = trip.items.groupBy { it.dayNumber }.toSortedMap()
                grouped.forEach { (day, items) ->
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = "Día $day",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        items.forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "⏰ ${item.timeLabel} — ${item.title}",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium
                                    )
                                    val linkedName = item.destinationId?.let { destinationNamesById[it] }
                                    if (linkedName != null) {
                                        Text(
                                            text = "📍 Destino: $linkedName",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                    if (item.notes.isNotEmpty()) {
                                        Text(
                                            text = "📝 ${item.notes}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (trip.daysCount > 1) {
                                        IconButton(
                                            onClick = { onMoveActivityDay(item, -1) },
                                            enabled = item.dayNumber > 1,
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.ArrowUpward,
                                                contentDescription = "Mover al día anterior",
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { onMoveActivityDay(item, 1) },
                                            enabled = item.dayNumber < trip.daysCount,
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.ArrowDownward,
                                                contentDescription = "Mover al día siguiente",
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = { onDeleteActivity(item.id) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = "Eliminar actividad",
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Aún no has agregado actividades para este viaje. Presiona el botón de abajo para empezar.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            OutlinedButton(
                onClick = onAddActivity,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("+ Agregar actividad al itinerario")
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
                text = "Mapas/rutas reales, clima y asistente IA siguen deshabilitados hasta configurar credenciales y backend.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun NewTripDialog(
    initialTrip: Trip? = null,
    validationError: String?,
    onDismiss: () -> Unit,
    onConfirm: (title: String, startDateIso: String, daysCount: Int, notes: String) -> Unit
) {
    val isEditing = initialTrip != null
    val todayIso = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    var title by remember(initialTrip) { mutableStateOf(initialTrip?.title ?: "") }
    var startDate by remember(initialTrip) { mutableStateOf(initialTrip?.startDateIso ?: todayIso) }
    var daysCount by remember(initialTrip) { mutableIntStateOf(initialTrip?.daysCount ?: 4) }
    var notes by remember(initialTrip) { mutableStateOf(initialTrip?.notes ?: "") }

    val computedEndDateIso = remember(startDate, daysCount) {
        TripValidator.computeEndDateIso(startDate, daysCount)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (isEditing) Icons.Outlined.Edit else Icons.Outlined.CalendarMonth,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    if (isEditing) "Editar Itinerario" else "Crear Nuevo Itinerario",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (!isEditing) {
                    Text(
                        text = "Selecciona una plantilla de ejemplo o completa tus datos:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Plantillas rápidas de ejemplo
                    Text("Plantillas de ejemplo:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            AssistChip(
                                onClick = {
                                    title = "Ruta Cusco y Machupicchu"
                                    notes = "Recorrido por Sacsayhuamán, Valle Sagrado y tren a Machupicchu."
                                    daysCount = 4
                                },
                                label = { Text("Cusco (4 Días)") }
                            )
                        }
                        item {
                            AssistChip(
                                onClick = {
                                    title = "Arequipa y Cañón del Colca"
                                    notes = "Ciudad Blanca, Monasterio Santa Catalina y mirador de Cóndores."
                                    daysCount = 3
                                },
                                label = { Text("Arequipa (3 Días)") }
                            )
                        }
                        item {
                            AssistChip(
                                onClick = {
                                    title = "Puno y Lago Titicaca"
                                    notes = "Navegación a Islas Flotantes de Uros y Taquile."
                                    daysCount = 3
                                },
                                label = { Text("Puno (3 Días)") }
                            )
                        }
                    }

                    HorizontalDivider()
                }

                // Título del viaje
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Nombre del viaje") },
                    placeholder = { Text("Ej. RUTA CUSCO Y MACHUPICCHU") },
                    leadingIcon = { Icon(Icons.Outlined.Title, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Descripción / Notas
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Descripción o propósito del viaje") },
                    placeholder = { Text("Ej. Viaje familiar recorriendo el Valle Sagrado e itinerario gastronómico.") },
                    leadingIcon = { Icon(Icons.Outlined.Description, contentDescription = null) },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                // Fecha inicio
                OutlinedTextField(
                    value = startDate,
                    onValueChange = { startDate = it },
                    label = { Text("Fecha de inicio (AAAA-MM-DD)") },
                    placeholder = { Text("Ej. 2027-05-15") },
                    leadingIcon = { Icon(Icons.Outlined.CalendarMonth, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Duración y Resumen Calculado
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Duración del viaje:",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { if (daysCount > 1) daysCount-- }) {
                                    Icon(
                                        Icons.Outlined.Remove,
                                        contentDescription = "Menos días",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Text(
                                    text = "$daysCount días",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                IconButton(onClick = { if (daysCount < 30) daysCount++ }) {
                                    Icon(
                                        Icons.Outlined.Add,
                                        contentDescription = "Más días",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "🗓️ Del $startDate al $computedEndDateIso (Total $daysCount días)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                validationError?.let { err ->
                    Text(
                        text = err,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(title, startDate, daysCount, notes) }) {
                Text(if (isEditing) "Guardar Cambios" else "Crear Itinerario")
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
    var timeLabel by remember { mutableStateOf("08:30 AM") }
    var title by remember { mutableStateOf("") }
    var selectedDestinationId by remember { mutableStateOf<String?>(null) }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.EditNote,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text("Agregar Actividad", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Selecciona el día del viaje:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items((1..trip.daysCount).toList()) { day ->
                        FilterChip(
                            selected = selectedDay == day,
                            onClick = { selectedDay = day },
                            label = { Text("Día $day") }
                        )
                    }
                }

                // Hora
                OutlinedTextField(
                    value = timeLabel,
                    onValueChange = { timeLabel = it },
                    label = { Text("Hora o momento referencial") },
                    placeholder = { Text("Ej. 08:30 AM") },
                    leadingIcon = { Icon(Icons.Outlined.Schedule, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Presets de Hora
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("08:00 AM", "10:30 AM", "01:00 PM", "04:30 PM", "07:00 PM").forEach { preset ->
                        item {
                            AssistChip(
                                onClick = { timeLabel = preset },
                                label = { Text(preset) }
                            )
                        }
                    }
                }

                // Nombre actividad
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Nombre de la actividad") },
                    placeholder = { Text("Ej. Tour guiado a Ollantaytambo y Mercado Tradicional") },
                    leadingIcon = { Icon(Icons.Outlined.Place, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Vincular destino
                if (destinations.isNotEmpty()) {
                    Text("Vincular con un destino del catálogo (opcional):", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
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

                // Notas
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notas o recomendaciones (opcional)") },
                    placeholder = { Text("Ej. Llevar pasaporte original, tickets de tren y repelente.") },
                    leadingIcon = { Icon(Icons.Outlined.Lightbulb, contentDescription = null) },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                validationError?.let { err ->
                    Text(
                        text = err,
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
                Text("Guardar Actividad")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
