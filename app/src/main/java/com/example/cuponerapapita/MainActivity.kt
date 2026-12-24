package com.example.cuponerapapita

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.cuponerapapita.admin.AdminScreen
import com.example.cuponerapapita.cupones.CuponesScreen
import com.example.cuponerapapita.cupones.CuponesViewModel
import com.example.cuponerapapita.login.LoginScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFFFF6B8B),
                    secondary = Color(0xFFFFD166),
                    background = Color(0xFF0F172A),
                    surface = Color(0xFF1E293B)
                )
            ) {
                CuponeraApp()
            }
        }
    }
}

private fun obtenerVersionCodeLocal(context: Context): Int {
    val info = context.packageManager.getPackageInfo(context.packageName, 0)
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        info.longVersionCode.toInt()
    } else {
        @Suppress("DEPRECATION")
        info.versionCode
    }
}

@Composable
fun CuponeraApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("cuponera_prefs", Context.MODE_PRIVATE) }
    val viewModel = remember { CuponesViewModel() }
    var rolActual by remember { mutableStateOf(prefs.getString("rol", null)) }

    LaunchedEffect(Unit) {
        viewModel.verificarActualizacion(obtenerVersionCodeLocal(context))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A1025),
                        Color(0xFF0F172A),
                        Color(0xFF1E1B4B)
                    )
                )
            )
    ) {
        when (rolActual) {
            null -> LoginScreen(
                onLoginSuccess = { rol ->
                    prefs.edit().putString("rol", rol).apply()
                    rolActual = rol
                }
            )
            "ADMIN" -> AdminScreen(
                onLogout = {
                    prefs.edit().remove("rol").apply()
                    rolActual = null
                },
                viewModel = viewModel
            )
            else -> CuponesScreen(
                esAdmin = false,
                onLogout = {
                    prefs.edit().remove("rol").apply()
                    rolActual = null
                },
                viewModel = viewModel
            )
        }
    }

    viewModel.actualizacionDisponible?.let { update ->
        AlertDialog(
            onDismissRequest = { viewModel.descartarActualizacion() },
            title = { Text("Actualización disponible (${update.versionName})") },
            text = {
                Column {
                    Text("Hay una nueva versión de Cuponera De Papita.")
                    if (!update.notas.isNullOrBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(update.notas, fontWeight = FontWeight.Medium)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(update.apkUrl))
                        context.startActivity(intent)
                    } catch (_: Exception) {
                        Toast.makeText(context, "No se pudo abrir el enlace de descarga", Toast.LENGTH_SHORT).show()
                    }
                    viewModel.descartarActualizacion()
                }) {
                    Text("Descargar")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.descartarActualizacion() }) {
                    Text("Más tarde")
                }
            }
        )
    }
}