package com.example.cuponerapapita.cupones

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun CuentaAtrasBadge(
    fechaLimiteMs: Long,
    fechaLimiteTexto: String?,
    modifier: Modifier = Modifier
) {
    var ahoraMs by remember(fechaLimiteMs) { mutableStateOf(System.currentTimeMillis()) }

    LaunchedEffect(fechaLimiteMs) {
        while (fechaLimiteMs > System.currentTimeMillis()) {
            ahoraMs = System.currentTimeMillis()
            delay(1000L)
        }
        ahoraMs = System.currentTimeMillis()
    }

    val restanteMs = fechaLimiteMs - ahoraMs
    val vencido = restanteMs <= 0L
    val menosDe24h = !vencido && restanteMs < 86_400_000L

    val colorAcento = when {
        vencido -> Color(0xFFFF6B6B)
        menosDe24h -> Color(0xFFFFD166)
        else -> Color(0xFF93C5FD)
    }

    val textoCuenta = if (vencido) {
        "Plazo vencido"
    } else {
        val totalSeg = restanteMs / 1000L
        val dias = totalSeg / 86_400L
        val horas = (totalSeg % 86_400L) / 3_600L
        val mins = (totalSeg % 3_600L) / 60L
        val segs = totalSeg % 60L
        val hStr = horas.toString().padStart(2, '0')
        val mStr = mins.toString().padStart(2, '0')
        val sStr = segs.toString().padStart(2, '0')
        if (dias > 0) "Quedan ${dias}d ${hStr}h ${mStr}m ${sStr}s"
        else "Quedan ${hStr}h ${mStr}m ${sStr}s"
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(colorAcento.copy(alpha = 0.14f))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.Timer,
                contentDescription = null,
                tint = colorAcento,
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = textoCuenta,
                color = colorAcento,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
        if (!fechaLimiteTexto.isNullOrBlank()) {
            Text(
                text = "Límite para cumplir: $fechaLimiteTexto",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 11.sp
            )
        }
    }
}