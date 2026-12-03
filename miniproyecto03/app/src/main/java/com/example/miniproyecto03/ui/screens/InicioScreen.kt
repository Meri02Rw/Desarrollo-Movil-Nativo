package com.example.miniproyecto03.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ImageSearch
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.miniproyecto03.data.database.PublicacionEntity
import com.example.miniproyecto03.utils.guardarImagen
import com.example.miniproyecto03.viewmodel.PublicacionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InicioScreen(
    publicacionViewModel: PublicacionViewModel
) {
    val context = LocalContext.current

    val publicaciones by publicacionViewModel.publicaciones.collectAsState()

    var formulario by remember { mutableStateOf(false) }

    // Estado para controlar la visibilidad del menú desplegable
    var menuExpandido by remember { mutableStateOf(false) }

    var imagenCapturada: Bitmap? by remember { mutableStateOf(null) }
    // Lanzador para abrir la cámara y recibir el Bitmap capturado
    val camaraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->

        if (bitmap != null) {
            imagenCapturada = bitmap
            formulario = true
        }
    }
    val camaraPermission = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { result: Boolean ->
        if (result == true) {
            // Al presionar, lanzamos la petición de cámara
            camaraLauncher.launch(null)
        }
    }

    var imagenSeleccionada: Uri? by remember { mutableStateOf(null) }
    // Lanzador para abrir el explorador de archivos
    val selectorImagen = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            imagenSeleccionada = uri
            formulario = true
        }
    }

    if (formulario == false) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Mini proyecto 03 - Red Social") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        menuExpandido = true
                    }
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tomar Foto")
                }

                // Menú desplegable
                DropdownMenu(
                    expanded = menuExpandido,
                    onDismissRequest = { menuExpandido = false }
                ) {
                    DropdownMenuItem(
                        text = {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.CameraAlt, contentDescription = "Camera")
                            }
                        },
                        onClick = {
                            menuExpandido = false
                            val checkPermission = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.CAMERA
                            )
                            if (checkPermission == PackageManager.PERMISSION_GRANTED) {
                                camaraLauncher.launch(null)
                            } else {
                                camaraPermission.launch(Manifest.permission.CAMERA)
                            }
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.ImageSearch, contentDescription = "Gallery")
                            }

                        },
                        // Botón para abrir el explorador y filtrado de archivos "solo imagenes"
                        onClick = {
                            menuExpandido = false
                            selectorImagen.launch("image/*")
                        }
                    )
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(8.dp)
            ) {
                if (publicaciones.isEmpty()) {
                    Text(
                        text = "Aún no hay publicaciones. ¡Haz la primera!",
                        fontSize = 18.sp,
                        style = MaterialTheme.typography.headlineMedium
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(1),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(publicaciones) { publicacion ->

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                elevation = CardDefaults.cardElevation(
                                    defaultElevation = 4.dp
                                )
                            ) {
                                Column {
                                    AsyncImage(
                                        model = (publicacion.foto),
                                        contentDescription = "Foto de la publicación",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(1f)
                                    )

                                    Text(
                                        text = publicacion.titulo,
                                        modifier = Modifier.padding(8.dp),
                                        style = MaterialTheme.typography.titleMedium
                                    )

                                    Text(
                                        text = publicacion.descripcion,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )

                                    Text(
                                        text = publicacion.fecha,
                                        modifier = Modifier.padding(8.dp),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    } else {
        CrearPublicacionScreen(
            imagenCapturada = imagenCapturada,
            imagenSeleccionada = imagenSeleccionada,
            onBackClick = {
                formulario = false
                imagenCapturada = null
                imagenSeleccionada = null
            },
            onPublicarClick = { titulo, descripcion, fecha ->

                val foto = guardarImagen(
                    context,
                    imagenCapturada,
                    imagenSeleccionada
                )

                if (foto != null) {
                    publicacionViewModel.insertar(
                        PublicacionEntity(
                            titulo = titulo,
                            descripcion = descripcion,
                            foto = foto,
                            fecha = fecha
                        )
                    )

                    formulario = false
                    imagenCapturada = null
                    imagenSeleccionada = null
                }
            }
        )
    }
}

@Composable
fun ImagenCapturadaItem(bitmap: Bitmap) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        // Convertimos el Bitmap a ImageBitmap de Compose
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "Foto capturada",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}