package com.example.cuponerapapita.login

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    onLoginSuccess: (String) -> Unit,
    viewModel: LoginViewModel = remember { LoginViewModel() }
) {
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(if (viewModel.requiereCodigoAdmin) "🔐" else "🎁", fontSize = 56.sp)
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Cuponera De Papita",
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )
        Text(
            text = if (viewModel.requiereCodigoAdmin) {
                "Ingresa el código de 6 dígitos de Google Authenticator"
            } else {
                "Ingresa tu RUT para continuar"
            },
            fontSize = 14.sp,
            color = Color.White.copy(alpha = 0.7f)
        )
        Spacer(Modifier.height(28.dp))

        if (!viewModel.requiereCodigoAdmin) {
            OutlinedTextField(
                value = viewModel.rutLimpio,
                onValueChange = { viewModel.onRutChange(it) },
                label = { Text("RUT (ej: 11.111.111-1)") },
                singleLine = true,
                visualTransformation = remember { RutVisualTransformation() },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            OutlinedTextField(
                value = viewModel.codigoTotp,
                onValueChange = { viewModel.onCodigoChange(it) },
                label = { Text("Código de verificación (6 dígitos)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (viewModel.errorMsg != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = viewModel.errorMsg!!,
                color = Color(0xFFFF6B6B),
                fontSize = 13.sp
            )
        }

        Spacer(Modifier.height(20.dp))

        if (!viewModel.requiereCodigoAdmin) {
            Button(
                onClick = { viewModel.validarIngreso(onLoginSuccess) },
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text("Entrar", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        } else {
            Button(
                onClick = {
                    scope.launch { viewModel.verificarCodigoAdmin(onLoginSuccess) }
                },
                enabled = !viewModel.cargando,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                if (viewModel.cargando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Verificar y entrar", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(8.dp))

            TextButton(
                onClick = { viewModel.volverARut() },
                enabled = !viewModel.cargando
            ) {
                Text("Cambiar RUT", color = Color.White.copy(alpha = 0.8f))
            }
        }
    }
}