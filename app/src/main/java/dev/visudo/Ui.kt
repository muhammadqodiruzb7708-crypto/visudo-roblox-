package dev.visudo

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Night = Color(0xFF080B16)
val Ink = Color(0xFFE6E9F5)
val Muted = Color(0xFF8B93AD)
val Violet = Color(0xFFA78BFA)
val Cyan = Color(0xFF67E8F9)
private val Shape = RoundedCornerShape(14.dp)
val Panel = Modifier
    .background(Brush.verticalGradient(listOf(Color(0xCC1B2240), Color(0x99121729))), Shape)
    .border(1.dp, Color(0x2EFFFFFF), Shape)

@Composable
fun Chip(label: String, modifier: Modifier = Modifier, color: Color = Ink, onClick: () -> Unit) {
    Box(modifier.heightIn(min = 44.dp).clickable(onClick = onClick).padding(horizontal = 12.dp), Alignment.Center) {
        Text(label, color = color, fontSize = 13.sp, maxLines = 1)
    }
}
