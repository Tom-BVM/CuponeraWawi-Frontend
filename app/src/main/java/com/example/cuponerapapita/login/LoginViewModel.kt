package com.example.cuponerapapita.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.lifecycle.ViewModel
import com.example.cuponerapapita.config.AppConfig
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

object AdminSession {
    var token: String? = null
}

class LoginViewModel : ViewModel() {

    var rutLimpio by mutableStateOf("")
        private set

    var codigoTotp by mutableStateOf("")
        private set

    var requiereCodigoAdmin by mutableStateOf(false)
        private set

    var cargando by mutableStateOf(false)
        private set

    var errorMsg by mutableStateOf<String?>(null)
        private set

    fun onRutChange(nuevoTexto: String) {
        rutLimpio = limpiarRut(nuevoTexto)
        errorMsg = null
    }

    fun onCodigoChange(nuevoTexto: String) {
        codigoTotp = nuevoTexto.filter { it.isDigit() }.take(6)
        errorMsg = null
    }

    fun volverARut() {
        requiereCodigoAdmin = false
        codigoTotp = ""
        errorMsg = null
    }

    fun validarIngreso(onLoginSuccess: (String) -> Unit) {
        val rutIngresado = limpiarRut(rutLimpio)
        val rutElla = limpiarRut(AppConfig.RUT_ELLA)
        val rutAdmin = limpiarRut(AppConfig.RUT_ADMIN)

        when (rutIngresado) {
            rutElla -> {
                AdminSession.token = null
                onLoginSuccess("ELLA")
            }
            rutAdmin -> {
                requiereCodigoAdmin = true
                codigoTotp = ""
                errorMsg = null
            }
            else -> errorMsg = "RUT no autorizado en esta cuponera"
        }
    }

    suspend fun verificarCodigoAdmin(onLoginSuccess: (String) -> Unit) {
        if (codigoTotp.length != 6) {
            errorMsg = "Ingresa los 6 dígitos de Google Authenticator"
            return
        }

        cargando = true
        errorMsg = null

        val resultado = withContext(Dispatchers.IO) {
            var conn: HttpURLConnection? = null
            try {
                val url = URL("${AppConfig.BASE_URL.trimEnd('/')}/api/auth/admin/verificar")
                conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 8000
                    readTimeout = 8000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                    setRequestProperty("Accept", "application/json")
                }

                val payload = JSONObject()
                    .put("rut", limpiarRut(rutLimpio))
                    .put("codigo", codigoTotp)
                    .toString()

                conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }

                val status = conn.responseCode
                val stream = if (status in 200..299) conn.inputStream else conn.errorStream
                val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
                val json = runCatching { JSONObject(body) }.getOrNull()

                if (status in 200..299 && json?.optBoolean("autorizado", false) == true) {
                    val token = json.optString("token").takeIf { it.isNotBlank() }
                    Triple(true, token, null)
                } else {
                    val mensaje = json?.optString("mensaje")
                        ?.takeIf { it.isNotBlank() }
                        ?: "Código incorrecto o no autorizado"
                    Triple(false, null, mensaje)
                }
            } catch (_: Exception) {
                Triple(
                    false,
                    null,
                    "No se pudo conectar con el servidor. Revisa que esté encendido y el cable conectado."
                )
            } finally {
                conn?.disconnect()
            }
        }

        cargando = false

        if (resultado.first) {
            AdminSession.token = resultado.second
            onLoginSuccess("ADMIN")
        } else {
            errorMsg = resultado.third
        }
    }
}

private fun limpiarRut(input: String): String {
    val filtrado = input.uppercase().filter { it.isDigit() || it == 'K' }
    return buildString {
        filtrado.forEachIndexed { index, c ->
            if (c.isDigit() || (c == 'K' && index == filtrado.lastIndex && isNotEmpty())) {
                append(c)
            }
        }
    }.take(9)
}

private fun formatearRutVisual(rutLimpio: String): String {
    if (rutLimpio.isEmpty()) return ""
    val llevaGuion = rutLimpio.length == 9 || (rutLimpio.length >= 2 && rutLimpio.last() == 'K')
    return if (llevaGuion) {
        "${agregarPuntos(rutLimpio.dropLast(1))}-${rutLimpio.last()}"
    } else {
        agregarPuntos(rutLimpio)
    }
}

private fun agregarPuntos(digitos: String): String {
    return digitos.reversed()
        .chunked(3)
        .joinToString(".")
        .reversed()
}

class RutVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val formatted = formatearRutVisual(raw)

        val origToTrans = IntArray(raw.length + 1)
        val transToOrig = IntArray(formatted.length + 1)

        var origIndex = 0
        for (transIndex in formatted.indices) {
            transToOrig[transIndex] = origIndex
            if (formatted[transIndex] != '.' && formatted[transIndex] != '-') {
                origToTrans[origIndex] = transIndex
                origIndex++
            }
        }
        origToTrans[raw.length] = formatted.length
        transToOrig[formatted.length] = raw.length

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int =
                origToTrans[offset.coerceIn(0, origToTrans.lastIndex)]

            override fun transformedToOriginal(offset: Int): Int =
                transToOrig[offset.coerceIn(0, transToOrig.lastIndex)]
        }

        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }
}