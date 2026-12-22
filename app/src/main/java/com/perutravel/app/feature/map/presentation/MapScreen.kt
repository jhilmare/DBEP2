package com.perutravel.app.feature.map.presentation

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import android.graphics.Color as AndroidColor
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline

private val PUNO_CENTER = GeoPoint(-15.8402, -70.0219)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    onBack: () -> Unit,
    onOpenDestination: (String) -> Unit,
    viewModel: MapViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var showMapView by remember { mutableStateOf(true) }
    var showGpsRationale by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        Configuration.getInstance().userAgentValue = context.packageName
        if (hasLocationPermission(context)) {
            readLastKnownLocation(context)?.let { loc ->
                viewModel.onLocationUpdated(loc.latitude, loc.longitude)
            }
        } else {
            showGpsRationale = true
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            readLastKnownLocation(context)?.let { loc ->
                viewModel.onLocationUpdated(loc.latitude, loc.longitude)
            }
        }
    }

    if (showGpsRationale) {
        AlertDialog(
            onDismissRequest = { showGpsRationale = false },
            icon = { Icon(Icons.Outlined.MyLocation, contentDescription = null) },
            title = { Text("Usar tu ubicación (opcional)", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Usamos tu GPS únicamente para centrar el mapa y calcular la distancia hacia atractivos turísticos y negocios cercanos en Puno. Si prefieres no activarlo, puedes explorar el mapa sin GPS."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showGpsRationale = false
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                ) {
                    Text("Activar GPS")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showGpsRationale = false
                        viewModel.usePunoDemoLocation()
                    }
                ) {
                    Text("Usar Puno centro")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Mapa de Puno y Perú", fontWeight = FontWeight.Bold)
                        Text(
                            text = if (state.isGpsEnabled) {
                                "GPS activo · ordenado por distancia"
                            } else {
                                "Explorando sin GPS · centrado en Puno"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = viewModel::loadMapData) {
                        Icon(Icons.Outlined.Refresh, contentDescription = "Actualizar")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (hasLocationPermission(context)) {
                        readLastKnownLocation(context)?.let { loc ->
                            viewModel.onLocationUpdated(loc.latitude, loc.longitude)
                        }
                    } else {
                        showGpsRationale = true
                    }
                }
            ) {
                Icon(Icons.Outlined.MyLocation, contentDescription = "Mi ubicación")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Controles de Vista (Mapa/Lista) + Filtros
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = showMapView,
                        onClick = { showMapView = true },
                        leadingIcon = { Icon(Icons.Outlined.Map, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        label = { Text("Mapa") }
                    )
                }
                item {
                    FilterChip(
                        selected = !showMapView,
                        onClick = { showMapView = false },
                        leadingIcon = { Icon(Icons.Outlined.FormatListBulleted, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        label = { Text("Lista") }
                    )
                }
                items(MapFilter.entries) { filter ->
                    val count = when (filter) {
                        MapFilter.ALL -> state.allItems.size
                        MapFilter.PLACES -> state.allItems.count { it.type == MapItemType.PLACE }
                        MapFilter.BUSINESSES -> state.allItems.count { it.type == MapItemType.BUSINESS }
                    }
                    FilterChip(
                        selected = state.selectedFilter == filter,
                        onClick = { viewModel.selectFilter(filter) },
                        label = { Text("${filter.label} ($count)") }
                    )
                }
            }

            if (state.isUsingLocalFallback) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "Modo local: mostrando atractivos y negocios de Puno sin depender del servidor.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            when {
                state.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                state.errorMessage != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Outlined.CloudOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            "No se pudo cargar el mapa desde el backend",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            state.errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(onClick = viewModel::loadMapData) {
                            Text("Reintentar")
                        }
                    }
                }

                showMapView -> {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        OsmMapContainer(
                            items = state.visibleItems,
                            selectedItem = state.selectedItem,
                            userLat = state.userLat,
                            userLng = state.userLng,
                            onMarkerClick = { item -> viewModel.selectItem(item) }
                        )

                        state.selectedItem?.let { selected ->
                            SelectedPointCard(
                                item = selected,
                                onDismiss = { viewModel.selectItem(null) },
                                onOpenDestination = {
                                    if (selected.type == MapItemType.PLACE) {
                                        onOpenDestination(selected.id)
                                    }
                                },
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(16.dp)
                            )
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(state.visibleItems, key = { "${it.type}_${it.id}" }) { item ->
                            MapListItemCard(
                                item = item,
                                onClick = {
                                    viewModel.selectItem(item)
                                    showMapView = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OsmMapContainer(
    items: List<MapPointItem>,
    selectedItem: MapPointItem?,
    userLat: Double?,
    userLng: Double?,
    onMarkerClick: (MapPointItem) -> Unit
) {
    val context = LocalContext.current
    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(13.0)
            controller.setCenter(PUNO_CENTER)
        }
    }

    DisposableEffect(mapView) {
        mapView.onResume()
        onDispose {
            mapView.onPause()
            mapView.onDetach()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = { mapView },
            update = { view ->
                view.overlays.clear()

                val origin = if (userLat != null && userLng != null) {
                    GeoPoint(userLat, userLng)
                } else {
                    PUNO_CENTER
                }

                // Trazo directo en azul cobalto entre el origen y el punto seleccionado (sin API de pago)
                if (selectedItem != null) {
                    val line = Polyline().apply {
                        setPoints(listOf(origin, GeoPoint(selectedItem.latitude, selectedItem.longitude)))
                        outlinePaint.color = AndroidColor.parseColor("#0057FF")
                        outlinePaint.strokeWidth = 7f
                    }
                    view.overlays.add(line)
                }

                items.forEach { item ->
                    val marker = Marker(view).apply {
                        position = GeoPoint(item.latitude, item.longitude)
                        title = item.name
                        snippet = "${item.type.label} · ${item.category}"
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        setOnMarkerClickListener { _, _ ->
                            onMarkerClick(item)
                            view.controller.animateTo(position)
                            true
                        }
                    }
                    view.overlays.add(marker)
                }

                val userMarker = Marker(view).apply {
                    position = origin
                    title = if (userLat != null && userLng != null) "Tu ubicación" else "Centro de Puno"
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                }
                view.overlays.add(userMarker)

                view.invalidate()
            },
            modifier = Modifier.fillMaxSize()
        )

        // Controles rápidos locales de zoom y centrado en Puno
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp,
                shadowElevation = 3.dp
            ) {
                IconButton(onClick = { mapView.controller.zoomIn() }, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Outlined.Add, contentDescription = "Acercar")
                }
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp,
                shadowElevation = 3.dp
            ) {
                IconButton(onClick = { mapView.controller.zoomOut() }, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Outlined.Remove, contentDescription = "Alejar")
                }
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                tonalElevation = 3.dp,
                shadowElevation = 3.dp
            ) {
                IconButton(
                    onClick = {
                        mapView.controller.animateTo(PUNO_CENTER)
                        mapView.controller.setZoom(13.0)
                    },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        Icons.Outlined.CenterFocusStrong,
                        contentDescription = "Centrar en Puno",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectedPointCard(
    item: MapPointItem,
    onDismiss: () -> Unit,
    onOpenDestination: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (item.type == MapItemType.PLACE) {
                            Icons.Outlined.Place
                        } else {
                            Icons.Outlined.Storefront
                        },
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Outlined.Close, contentDescription = "Cerrar")
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                val distText = item.distanceKm?.let { " · A $it km" } ?: ""
                Text(
                    text = "${item.type.label} · ${item.category}$distText",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            Text(
                text = item.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.LocationOn,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = item.address,
                    style = MaterialTheme.typography.labelSmall
                )
            }

            if (item.type == MapItemType.PLACE) {
                Spacer(modifier = Modifier.height(2.dp))
                Button(
                    onClick = onOpenDestination,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Ver detalle del destino")
                }
            }
        }
    }
}

@Composable
private fun MapListItemCard(
    item: MapPointItem,
    onClick: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (item.type == MapItemType.PLACE) {
                    Icons.Outlined.Place
                } else {
                    Icons.Outlined.Storefront
                },
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                val distText = item.distanceKm?.let { " · A $it km" } ?: ""
                Text(
                    text = "${item.type.label} · ${item.region}$distText",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = item.address,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun hasLocationPermission(context: Context): Boolean {
    val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
    val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
    return fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED
}

@SuppressLint("MissingPermission")
private fun readLastKnownLocation(context: Context): Location? {
    val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
    val providers = listOf(
        LocationManager.GPS_PROVIDER,
        LocationManager.NETWORK_PROVIDER,
        LocationManager.PASSIVE_PROVIDER
    )
    return providers.mapNotNull { provider ->
        runCatching { manager.getLastKnownLocation(provider) }.getOrNull()
    }.minByOrNull { it.accuracy }
}
