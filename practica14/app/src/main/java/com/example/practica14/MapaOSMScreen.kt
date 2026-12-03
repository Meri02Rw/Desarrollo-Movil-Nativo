package com.example.practica14

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import kotlinx.coroutines.launch
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

@Composable
fun MapaOSMScreen() {

    val context = LocalContext.current

    var permissionGranted by remember {
        mutableStateOf(false)
    }

    // Conexión con Room
    val database = remember {
        AppDatabase.getDatabase(context)
    }

    val marcadorDao = remember {
        database.marcadorDao()
    }

    val marcadoresFlow = remember {
        marcadorDao.obtenerMarcadores()
    }

    val marcadores by marcadoresFlow.collectAsState(
        initial = emptyList()
    )

    val scope = rememberCoroutineScope()

    // Solicitar permiso de ubicación
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        permissionGranted = isGranted
    }

    LaunchedEffect(Unit) {
        if (
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            permissionGranted = true
        } else {
            permissionLauncher.launch(
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        }
    }

    AndroidView(
        modifier = Modifier.fillMaxSize(),

        factory = { ctx ->

            MapView(ctx).apply {

                setTileSource(TileSourceFactory.OpenTopo)
                tileProvider.clearTileCache()
                setMultiTouchControls(true)

                controller.setZoom(17.0)
                controller.setCenter(
                    GeoPoint(25.7905, -108.9875)
                )

                // Detectar pulsaciones largas
                val mapEventsReceiver = object : MapEventsReceiver {

                    override fun singleTapConfirmedHelper(
                        p: GeoPoint?
                    ): Boolean {
                        return false
                    }

                    override fun longPressHelper(
                        p: GeoPoint?
                    ): Boolean {

                        if (p != null) {

                            val nuevoMarcador = MarcadorEntity(
                                latitude = p.latitude,
                                longitude = p.longitude,
                                title = "Marcador"
                            )

                            scope.launch {
                                marcadorDao.insertarMarcador(
                                    nuevoMarcador
                                )
                            }
                        }

                        return true
                    }
                }

                overlays.add(MapEventsOverlay(mapEventsReceiver))
            }
        },

        update = { mapView ->

            // Agregar indicador de ubicación
            if (
                permissionGranted &&
                mapView.overlays.none {
                    it is MyLocationNewOverlay
                }
            ) {

                val locationOverlay = MyLocationNewOverlay(
                    GpsMyLocationProvider(context),
                    mapView
                )

                // Convertir Drawable a Bitmap
                val currentDraw = ResourcesCompat.getDrawable(
                    context.resources,
                    R.drawable.outline_navigation_24,
                    null
                )

                val currentIcon = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888)

                if (currentDraw != null) {

                    val canvas = Canvas(currentIcon)

                    currentDraw.setBounds(0, 0, 96, 96)
                    currentDraw.draw(canvas)

                    locationOverlay.setPersonIcon(currentIcon)

                    locationOverlay.setDirectionArrow(
                        currentIcon,
                        currentIcon
                    )
                }

                locationOverlay.enableMyLocation()
                locationOverlay.enableFollowLocation()

                mapView.post {

                    val currentLocation =
                        locationOverlay.myLocation

                    if (currentLocation != null) {

                        mapView.controller.setZoom(17.0)

                        mapView.controller.setCenter(
                            currentLocation
                        )
                    }
                }

                mapView.overlays.add(locationOverlay)
            }

            // Mostrar marcadores guardados en Room
            mapView.overlays.removeAll {
                it is Marker
            }

            marcadores.forEach { marcador ->

                val marker = Marker(mapView)

                marker.position = GeoPoint(
                    marcador.latitude,
                    marcador.longitude
                )

                marker.title = marcador.title

                marker.setAnchor(
                    Marker.ANCHOR_CENTER,
                    Marker.ANCHOR_BOTTOM
                )

                mapView.overlays.add(marker)
            }

            mapView.invalidate()
        }
    )
}