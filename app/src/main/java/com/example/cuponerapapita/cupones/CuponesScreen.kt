package com.example.cuponerapapita.cupones

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cuponerapapita.Footer.FloatingFooter
import com.example.cuponerapapita.Footer.TabDestino
import com.example.cuponerapapita.model.CuponDto
import com.example.cuponerapapita.navbar.FloatingNavbar

@Composable
fun CuponesScreen(
    esAdmin: Boolean,
    onLogout: () -> Unit,
    viewModel: CuponesViewModel = remember { CuponesViewModel() }
) {
    val context = LocalContext.current

    var tabActual by remember { mutableStateOf(TabDestino.CUPONES) }
    var cuponACanjear by remember { mutableStateOf<CuponDto?>(null) }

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

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(top = 88.dp, bottom = 92.dp, start = 16.dp, end = 16.dp)
        ) {
            if (viewModel.cargando) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                )
                Spacer(Modifier.height(10.dp))
            }

            when (tabActual) {
                TabDestino.CUPONES -> {
                    val disponibles = viewModel.cupones.filter { it.disponibles > 0 || esAdmin }
                    if (disponibles.isEmpty() && !viewModel.cargando) {
                        MensajeVacio("No hay cupones disponibles por ahora 🎁")
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 24.dp)
                        ) {
                            items(disponibles, key = { it.id }) { cupon ->
                                CuponCard(
                                    cupon = cupon,
                                    esAdmin = esAdmin,
                                    onCanjear = { cuponACanjear = cupon },
                                    onEliminar = { viewModel.eliminarCupon(cupon.id) }
                                )
                            }
                        }
                    }
                }

                TabDestino.HISTORIAL -> {
                    if (viewModel.canjes.isEmpty() && !viewModel.cargando) {
                        MensajeVacio("Aún no se ha canjeado ningún cupón ✨")
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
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
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(canje.emoji ?: "🎁", fontSize = 28.sp)
                                            Spacer(Modifier.width(12.dp))
                                            Column(Modifier.weight(1f)) {
                                                Text(
                                                    text = canje.tituloCupon,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "Uso ${canje.numeroUso}/${canje.totalCupon} • ${canje.fechaHora}",
                                                    color = Color.White.copy(alpha = 0.65f),
                                                    fontSize = 12.sp
                                                )
                                                if (!nota.isNullOrBlank()) {
                                                    Text(
                                                        text = "“$nota”",
                                                        color = Color(0xFFFFD166),
                                                        fontSize = 13.sp
                                                    )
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

                                        if (canje.tieneFoto) {
                                            Spacer(Modifier.height(6.dp))
                                            Text(
                                                text = "📸 Foto de prueba registrada",
                                                color = Color(0xFF86EFAC),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                TabDestino.USADOS -> {
                    val usados = viewModel.cupones.filter { it.usados > 0 }
                    if (usados.isEmpty() && !viewModel.cargando) {
                        MensajeVacio("Todavía no hay cupones usados 💖")
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 24.dp)
                        ) {
                            items(usados, key = { it.id }) { cupon ->
                                CuponCard(
                                    cupon = cupon,
                                    esAdmin = esAdmin,
                                    mostrarAcciones = false,
                                    onCanjear = {},
                                    onEliminar = {}
                                )
                            }
                        }
                    }
                }

                TabDestino.COMO_CANJEAR -> {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.09f)),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "¿Cómo canjear tus cupones? 💖",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "1. Elige el cupón que quieras usar en la pestaña Cupones.",
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Text(
                                text = "2. Presiona \"Cobrar\" y agrega una nota si quieres (ej: \"hoy en la noche\").",
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Text(
                                text = "3. El canje se hace efectivo al instante, sin esperar autorización.",
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Text(
                                text = "4. Si el cupón tiene plazo, la cuenta atrás empieza a correr desde el momento del canje y puedes verla en Historial.",
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
        }

        FloatingNavbar(
            esAdmin = esAdmin,
            onRefresh = { viewModel.cargarDatos() },
            onLogout = onLogout,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        FloatingFooter(
            tabActual = tabActual,
            onTabSelected = { tabActual = it },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    cuponACanjear?.let { cupon ->
        var nota by remember { mutableStateOf("") }
        val plazo = cupon.plazoDias

        AlertDialog(
            onDismissRequest = { cuponACanjear = null },
            title = { Text("¿Cobrar cupón? ${cupon.emoji ?: "🎁"}") },
            text = {
                Column {
                    Text(cupon.titulo, fontWeight = FontWeight.Bold)
                    if (plazo != null && plazo > 0) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Al confirmar empieza a correr un plazo de $plazo ${if (plazo == 1) "día" else "días"} para cumplirlo.",
                            fontSize = 13.sp
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = nota,
                        onValueChange = { nota = it },
                        label = { Text("Nota opcional (ej: para el viernes)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.canjearCupon(cupon, nota) {
                        cuponACanjear = null
                    }
                }) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                TextButton(onClick = { cuponACanjear = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun MensajeVacio(texto: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 64.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = texto,
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 15.sp
        )
    }
}