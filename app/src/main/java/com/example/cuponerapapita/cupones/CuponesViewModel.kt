package com.example.cuponerapapita.cupones

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cuponerapapita.model.AppVersionDto
import com.example.cuponerapapita.model.CanjeDto
import com.example.cuponerapapita.model.CuponDto
import com.example.cuponerapapita.network.RetrofitClient
import com.example.cuponerapapita.util.FotoHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody

class CuponesViewModel : ViewModel() {

    var cupones by mutableStateOf<List<CuponDto>>(emptyList())
        private set

    var canjes by mutableStateOf<List<CanjeDto>>(emptyList())
        private set

    var cargando by mutableStateOf(false)
        private set

    var mensajeToast by mutableStateOf<String?>(null)
        private set

    var actualizacionDisponible by mutableStateOf<AppVersionDto?>(null)
        private set

    var fotoEnVista by mutableStateOf<Pair<CanjeDto, ByteArray>?>(null)
        private set

    var operandoFoto by mutableStateOf(false)
        private set

    fun cargarDatos() {
        viewModelScope.launch {
            cargando = true
            try {
                cupones = RetrofitClient.api.getCupones()
                canjes = RetrofitClient.api.getCanjes()
            } catch (_: Exception) {
                mensajeToast = "Error de conexión con el servidor"
            } finally {
                cargando = false
            }
        }
    }

    fun verificarActualizacion(versionCodeLocal: Int) {
        viewModelScope.launch {
            try {
                val remota = RetrofitClient.api.getAppVersion()
                if (remota.versionCode > versionCodeLocal && remota.apkUrl.isNotBlank()) {
                    actualizacionDisponible = remota
                }
            } catch (_: Exception) {
                // Falla en silencio si el servidor no responde aún
            }
        }
    }

    fun descartarActualizacion() {
        actualizacionDisponible = null
    }

    fun canjearCupon(cupon: CuponDto, nota: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                RetrofitClient.api.canjearCupon(cupon.id, mapOf("nota" to nota))
                mensajeToast = "¡Cupón cobrado al instante! 💖"
                onSuccess()
                cargarDatos()
            } catch (_: Exception) {
                mensajeToast = "No se pudo cobrar el cupón"
            }
        }
    }

    fun crearCupon(
        titulo: String,
        descripcion: String,
        emoji: String,
        total: Int,
        plazoDias: Int?,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            try {
                RetrofitClient.api.crearCupon(
                    CuponDto(
                        titulo = titulo.trim(),
                        descripcion = descripcion.trim(),
                        emoji = emoji.trim().ifBlank { "🎁" },
                        total = total,
                        plazoDias = plazoDias?.takeIf { it > 0 }
                    )
                )
                mensajeToast = "Cupón agregado"
                onSuccess()
                cargarDatos()
            } catch (_: Exception) {
                mensajeToast = "Error al crear cupón"
            }
        }
    }

    fun actualizarCupon(
        cuponActualizado: CuponDto,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                RetrofitClient.api.actualizarCupon(cuponActualizado.id, cuponActualizado)
                mensajeToast = "Cupón actualizado"
                onSuccess()
                cargarDatos()
            } catch (_: Exception) {
                mensajeToast = "No se pudo actualizar (verifica la cantidad mínima)"
            }
        }
    }

    fun cambiarCantidadCupon(cupon: CuponDto, delta: Int) {
        val nuevoTotal = cupon.total + delta
        if (nuevoTotal < 1) {
            mensajeToast = "La cantidad mínima es 1"
            return
        }
        if (nuevoTotal < cupon.usados) {
            mensajeToast = "No puedes bajar de ${cupon.usados} (ya fueron usados)"
            return
        }
        actualizarCupon(cupon.copy(total = nuevoTotal))
    }

    fun eliminarCupon(id: Long) {
        viewModelScope.launch {
            try {
                RetrofitClient.api.eliminarCupon(id)
                mensajeToast = "Cupón eliminado"
                cargarDatos()
            } catch (_: Exception) {
                mensajeToast = "Error al eliminar cupón"
            }
        }
    }

    fun subirFotoCanje(context: Context, canjeId: Long, uri: Uri) {
        viewModelScope.launch {
            operandoFoto = true
            try {
                val bytes = withContext(Dispatchers.IO) {
                    FotoHelper.comprimirImagenAJpeg(context, uri)
                }
                if (bytes == null) {
                    mensajeToast = "No se pudo leer la imagen"
                    return@launch
                }
                val mediaType = MediaType.parse("image/jpeg")
                val body = RequestBody.create(mediaType, bytes)
                val parte = MultipartBody.Part.createFormData(
                    "foto",
                    "prueba_canje_$canjeId.jpg",
                    body
                )
                RetrofitClient.api.subirFotoCanje(canjeId, parte)
                mensajeToast = "Foto de prueba guardada"
                cargarDatos()
            } catch (_: Exception) {
                mensajeToast = "Error al subir la foto"
            } finally {
                operandoFoto = false
            }
        }
    }

    fun verFotoCanje(canje: CanjeDto) {
        viewModelScope.launch {
            operandoFoto = true
            try {
                val bytes = withContext(Dispatchers.IO) {
                    RetrofitClient.api.descargarFotoCanje(canje.id).bytes()
                }
                fotoEnVista = canje to bytes
            } catch (_: Exception) {
                mensajeToast = "No se pudo cargar la foto"
            } finally {
                operandoFoto = false
            }
        }
    }

    fun descargarFotoCanje(context: Context, canje: CanjeDto) {
        viewModelScope.launch {
            operandoFoto = true
            try {
                val bytes = if (fotoEnVista?.first?.id == canje.id) {
                    fotoEnVista!!.second
                } else {
                    withContext(Dispatchers.IO) {
                        RetrofitClient.api.descargarFotoCanje(canje.id).bytes()
                    }
                }
                val nombre = "cupon_prueba_${canje.id}.jpg"
                val ok = withContext(Dispatchers.IO) {
                    FotoHelper.guardarFotoEnGaleria(context, bytes, nombre)
                }
                mensajeToast = if (ok) {
                    "Foto descargada en Galería (Pictures/CuponeraPapita)"
                } else {
                    "No se pudo guardar en la Galería"
                }
            } catch (_: Exception) {
                mensajeToast = "Error al descargar la foto"
            } finally {
                operandoFoto = false
            }
        }
    }

    fun cerrarVistaFoto() {
        fotoEnVista = null
    }

    fun limpiarMensaje() {
        mensajeToast = null
    }
}