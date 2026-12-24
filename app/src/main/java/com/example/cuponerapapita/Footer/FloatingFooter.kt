package com.example.cuponerapapita.Footer

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class TabDestino(val titulo: String, val icon: ImageVector) {
    CUPONES("Cupones", Icons.Rounded.ConfirmationNumber),
    HISTORIAL("Historial", Icons.Rounded.History),
    USADOS("Usados", Icons.Rounded.DoneAll),
    COMO_CANJEAR("Canjear", Icons.Rounded.HelpOutline)
}

@Composable
fun FloatingFooter(
    tabActual: TabDestino,
    onTabSelected: (TabDestino) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .fillMaxWidth()
            .shadow(20.dp, RoundedCornerShape(30.dp), ambientColor = Color.Black.copy(alpha = 0.45f))
            .clip(RoundedCornerShape(30.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(30.dp))
            .padding(6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        TabDestino.entries.forEach { tab ->
            val seleccionado = tab == tabActual
            val bgColor by animateColorAsState(
                targetValue = if (seleccionado) Color(0xFFFF6B8B).copy(alpha = 0.88f) else Color.Transparent,
                label = "tabBg"
            )
            val horizontalPad by animateDpAsState(
                targetValue = if (seleccionado) 14.dp else 10.dp,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "tabPad"
            )

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(bgColor)
                    .clickable { onTabSelected(tab) }
                    .padding(horizontal = horizontalPad, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = tab.icon,
                    contentDescription = tab.titulo,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                if (seleccionado) {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = tab.titulo,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}