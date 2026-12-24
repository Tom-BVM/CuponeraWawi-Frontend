package com.example.cuponerapapita.admin

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.cuponerapapita.cupones.CuentaAtrasBadge
import com.example.cuponerapapita.cupones.CuponesViewModel
import com.example.cuponerapapita.model.CanjeDto
import com.example.cuponerapapita.model.CuponDto
import com.example.cuponerapapita.util.FotoHelper

private enum class AdminTab(val label: String) {
    GESTIONAR("Cupones"),
    AGREGAR("Nuevo"),
    CANJES("Canjes")
}

@Composable
fun AdminScreen(
    onLogout: () -> Unit,
    viewModel: CuponesViewModel
) {
    val context = LocalContext.current
    var tabActual by remember { mutableStateOf(AdminTab.GESTIONAR) }
    var cuponAEditar by remember { mutableStateOf<CuponDto?>(null) }
    var cuponAEliminar by remember { mutableStateOf<CuponDto?>(null) }

    var canjeParaFotoId by remember { mutableStateOf<Long?>(null) }
    var uriCamaraTemp by remember { mutableStateOf<Uri?>(null) }
    var canjePendienteDescarga by remember { mutableStateOf<CanjeDto?>(null) }

    val launcherGaleria = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val id = canjeParaFotoId
        if (uri != null && id != null) {
            viewModel.subirFotoCanje(context, id, uri)
        }
        canjeParaFotoId = null
    }

    val launcherCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { exito ->
        val id = canjeParaFotoId
        val uri = uriCamaraTemp
        if (exito && id != null && uri != null) {
            viewModel.subirFotoCanje(context, id, uri)
        }
        canjeParaFotoId = null
        uriCamaraTemp = null
    }

    val launcherPermisoEscritura = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        val canje = canjePendienteDescarga
        if (concedido && canje != null) {
            viewModel.descargarFotoCanje(context, canje)
        } else if (!concedido) {
            Toast.makeText(context, "Se necesita permiso para guardar la foto", Toast.LENGTH_SHORT).show()
        }
        canjePendienteDescarga = null
    }

    fun iniciarDescargaFoto(canje: CanjeDto) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            viewModel.descargarFotoCanje(context, canje)
        } else {
            val permiso = Manifest.permission.WRITE_EXTERNAL_STORAGE
            if (ContextCompat.checkSelfPermission(context, permiso) == PackageManager.PERMISSION_GRANTED) {
                viewModel.descargarFotoCanje(context, canje)
            } else {
                canjePendienteDescarga = canje
                launcherPermisoEscritura.launch(permiso)
            }
        }
    }

    val mensaje = viewModel.mensajeToast
    LaunchedEffect(mensaje) {
        if (mensaje != null) {
            Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()
            viewModel.limpiarMensaje()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.cargarDatos()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White.copy(alpha = 0.12f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Panel Admin",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Cuponera De Papita",
                        color = Color(0xFFFFD166),
                        fontSize = 12.sp
                    )
                }
                Row {
                    IconButton(onClick = { viewModel.cargarDatos() }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Actualizar", tint = Color.White)
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Rounded.Logout, contentDescription = "Salir", tint = Color.White)
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White.copy(alpha = 0.08f))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AdminTab.entries.forEach { tab ->
                val activo = tab == tabActual
                Button(
                    onClick = { tabActual = tab },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activo) Color(0xFFFF6B8B) else Color.Transparent,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(tab.label, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        if (viewModel.cargando || viewModel.operandoFoto) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
            )
            Spacer(Modifier.height(8.dp))
        }

        when (tabActual) {
            AdminTab.GESTIONAR -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(viewModel.cupones, key = { it.id }) { cupon ->
                        AdminCuponItem(
                            cupon = cupon,
                            onSumar = { viewModel.cambiarCantidadCupon(cupon, +1) },
                            onRestar = { viewModel.cambiarCantidadCupon(cupon, -1) },
                            onEditar = { cuponAEditar = cupon },
                            onEliminar = { cuponAEliminar = cupon }
                        )
                    }
                }
            }

            AdminTab.AGREGAR -> {
                FormularioCupon(
                    cuponInicial = null,
                    textoBoton = "Crear cupón",
                    onGuardar = { titulo, total, plazoDias, descripcion, emoji ->
                        viewModel.crearCupon(
                            titulo = titulo,
                            descripcion = descripcion,
                            emoji = emoji,
                            total = total,
                            plazoDias = plazoDias
                        ) {
                            tabActual = AdminTab.GESTIONAR
                        }
                    }
                )
            }

            AdminTab.CANJES -> {
                if (viewModel.canjes.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Papita aún no ha canjeado cupones",
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(viewModel.canjes, key = { it.id }) { canje ->
                            val nota = canje.nota
                            val limiteMs = canje.fechaLimiteMs

                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f)),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.padding(14.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(canje.emoji ?: "🎁", fontSize = 26.sp)
                                        Spacer(Modifier.width(12.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text(canje.tituloCupon, color = Color.White, fontWeight = FontWeight.Bold)
                                            Text(
                                                text = "Canjeado: ${canje.fechaHora} • Uso ${canje.numeroUso}/${canje.totalCupon}",
                                                color = Color.White.copy(alpha = 0.65f),
                                                fontSize = 12.sp
                                            )
                                            if (!nota.isNullOrBlank()) {
                                                Text("“$nota”", color = Color(0xFFFFD166), fontSize = 13.sp)
                                            }
                                        }
                                    }

                                    if (limiteMs != null) {
                                        Spacer(Modifier.height(8.dp))
                                        CuentaAtrasBadge(
                                            fechaLimiteMs = limiteMs,
                                            fechaLimiteTexto = canje.fechaLimite
                                        )
                                    }

                                    Spacer(Modifier.height(10.dp))

                                    if (canje.tieneFoto) {
                                        Text(
                                            text = "Prueba guardada ${canje.fotoFechaHora ?: ""}",
                                            color = Color(0xFF86EFAC),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            OutlinedButton(
                                                onClick = { viewModel.verFotoCanje(canje) },
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("Ver", fontSize = 12.sp)
                                            }
                                            Button(
                                                onClick = { iniciarDescargaFoto(canje) },
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("Descargar", fontSize = 12.sp)
                                            }
                                            IconButton(onClick = {
                                                canjeParaFotoId = canje.id
                                                launcherGaleria.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            }) {
                                                Icon(
                                                    Icons.Rounded.AddPhotoAlternate,
                                                    contentDescription = "Reemplazar foto",
                                                    tint = Color.White.copy(alpha = 0.8f)
                                                )
                                            }
                                        }
                                    } else {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = {
                                                    canjeParaFotoId = canje.id
                                                    launcherGaleria.launch(
                                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                    )
                                                },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("Subir foto", fontSize = 12.sp)
                                            }
                                            Button(
                                                onClick = {
                                                    val uri = FotoHelper.crearUriTemporalCamara(context)
                                                    canjeParaFotoId = canje.id
                                                    uriCamaraTemp = uri
                                                    launcherCamara.launch(uri)
                                                },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("Tomar foto", fontSize = 12.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    cuponAEditar?.let { cupon ->
        AlertDialog(
            onDismissRequest = { cuponAEditar = null },
            title = { Text("Editar cupón") },
            text = {
                FormularioCupon(
                    cuponInicial = cupon,
                    textoBoton = "Guardar cambios",
                    onGuardar = { titulo, total, plazoDias, descripcion, emoji ->
                        viewModel.actualizarCupon(
                            cupon.copy(
                                titulo = titulo,
                                total = total,
                                plazoDias = plazoDias,
                                descripcion = descripcion,
                                emoji = emoji.ifBlank { "🎁" }
                            )
                        ) {
                            cuponAEditar = null
                        }
                    }
                )
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { cuponAEditar = null }) {
                    Text("Cerrar")
                }
            }
        )
    }

    cuponAEliminar?.let { cupon ->
        AlertDialog(
            onDismissRequest = { cuponAEliminar = null },
            title = { Text("¿Eliminar cupón?") },
            text = { Text("Se borrará \"${cupon.titulo}\".") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.eliminarCupon(cupon.id)
                        cuponAEliminar = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B6B))
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { cuponAEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    viewModel.fotoEnVista?.let { (canje, bytes) ->
        val bitmap = remember(bytes) {
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        }
        AlertDialog(
            onDismissRequest = { viewModel.cerrarVistaFoto() },
            title = { Text("Prueba: ${canje.tituloCupon}") },
            text = {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Foto de prueba",
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 380.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                } else {
                    Text("No se pudo mostrar la imagen")
                }
            },
            confirmButton = {
                Button(onClick = { iniciarDescargaFoto(canje) }) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Descargar")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.cerrarVistaFoto() }) {
                    Text("Cerrar")
                }
            }
        )
    }
}

@Composable
private fun AdminCuponItem(
    cupon: CuponDto,
    onSumar: () -> Unit,
    onRestar: () -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    val plazo = cupon.plazoDias

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.09f)),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(cupon.emoji ?: "🎁", fontSize = 28.sp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(cupon.titulo, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(
                        text = "Usados: ${cupon.usados}  •  Quedan: ${cupon.disponibles}",
                        color = Color(0xFFFFD166),
                        fontSize = 12.sp
                    )
                    if (plazo != null && plazo > 0) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = Color(0xFF93C5FD),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Plazo: $plazo ${if (plazo == 1) "día" else "días"} tras canjear",
                                color = Color(0xFF93C5FD),
                                fontSize = 11.sp
                            )
                        }
                    }
                }
                IconButton(onClick = onEditar) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Editar", tint = Color.White)
                }
                IconButton(onClick = onEliminar) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Eliminar", tint = Color(0xFFFF6B6B))
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Cantidad total:",
                    color = Color.White.copy(alpha = 0.75f),
                    fontSize = 13.sp
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedIconButton(
                        onClick = onRestar,
                        enabled = cupon.total > cupon.usados && cupon.total > 1
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Quitar 1", tint = Color.White)
                    }
                    Text(
                        text = "${cupon.total}",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                    OutlinedIconButton(onClick = onSumar) {
                        Icon(Icons.Rounded.Add, contentDescription = "Agregar 1", tint = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun FormularioCupon(
    cuponInicial: CuponDto?,
    textoBoton: String,
    onGuardar: (titulo: String, total: Int, plazoDias: Int?, descripcion: String, emoji: String) -> Unit
) {
    var titulo by remember(cuponInicial) { mutableStateOf(cuponInicial?.titulo ?: "") }
    var cantidad by remember(cuponInicial) { mutableStateOf(cuponInicial?.total?.toString() ?: "1") }
    var plazoDias by remember(cuponInicial) { mutableStateOf(cuponInicial?.plazoDias?.toString() ?: "") }
    var descripcion by remember(cuponInicial) { mutableStateOf(cuponInicial?.descripcion ?: "") }
    var emoji by remember(cuponInicial) { mutableStateOf(cuponInicial?.emoji ?: "🎁") }
    var errorForm by remember { mutableStateOf<String?>(null) }

    val minimoTotal = (cuponInicial?.usados ?: 0).coerceAtLeast(1)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(
            value = titulo,
            onValueChange = {
                titulo = it
                errorForm = null
            },
            label = { Text("Nombre del cupón *") },
            placeholder = { Text("Ej: Cupón válido para Regalo Sorpresa") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = cantidad,
            onValueChange = {
                cantidad = it.filter { c -> c.isDigit() }
                errorForm = null
            },
            label = { Text("Cantidad de cupones * (mín. $minimoTotal)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = plazoDias,
            onValueChange = { plazoDias = it.filter { c -> c.isDigit() } },
            label = { Text("Plazo para cumplir en días (opcional)") },
            placeholder = { Text("Ej: 7 (déjalo vacío si no tiene plazo)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = descripcion,
            onValueChange = { descripcion = it },
            label = { Text("Descripción (opcional)") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = emoji,
            onValueChange = { emoji = it },
            label = { Text("Emoji (opcional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        if (errorForm != null) {
            Text(errorForm!!, color = Color(0xFFFF6B6B), fontSize = 13.sp)
        }

        Spacer(Modifier.height(4.dp))

        Button(
            onClick = {
                val totalNum = cantidad.toIntOrNull()
                val plazoNum = plazoDias.toIntOrNull()?.takeIf { it > 0 }
                when {
                    titulo.isBlank() -> errorForm = "El nombre del cupón es obligatorio"
                    totalNum == null || totalNum < minimoTotal ->
                        errorForm = "La cantidad debe ser al menos $minimoTotal"
                    else -> onGuardar(titulo, totalNum, plazoNum, descripcion, emoji)
                }
            },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text(textoBoton, fontWeight = FontWeight.Bold)
        }
    }
}