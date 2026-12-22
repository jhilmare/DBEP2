package com.perutravel.app.core.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Forest
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Terrain
import androidx.compose.material.icons.outlined.Water
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private data class DestinationArtStyle(
    val colors: List<Color>,
    val accent: Color,
    val icon: ImageVector,
    val tag: String,
    val motif: ArtMotif
)

private enum class ArtMotif {
    PEAKS,
    WAVES,
    CANYON,
    GLACIER,
    SKYLINE,
    RIVER
}

private fun artStyleFor(destinationId: String): DestinationArtStyle = when (destinationId) {
    "machu-picchu" -> DestinationArtStyle(
        colors = listOf(Color(0xFF041538), Color(0xFF0057FF), Color(0xFF0099B8)),
        accent = Color(0xFF7AE8FF),
        icon = Icons.Outlined.AccountBalance,
        tag = "PATRIMONIO INCA",
        motif = ArtMotif.PEAKS
    )
    "lago-titicaca" -> DestinationArtStyle(
        colors = listOf(Color(0xFF03183A), Color(0xFF0067CC), Color(0xFF00D4FF)),
        accent = Color(0xFFB5F5FF),
        icon = Icons.Outlined.Water,
        tag = "ALTIPLANO AZUL",
        motif = ArtMotif.WAVES
    )
    "canon-colca" -> DestinationArtStyle(
        colors = listOf(Color(0xFF071636), Color(0xFF174EA6), Color(0xFF1E88B5)),
        accent = Color(0xFF90E0FF),
        icon = Icons.Outlined.Landscape,
        tag = "MIRADOR ANDINO",
        motif = ArtMotif.CANYON
    )
    "huaraz-laguna-69" -> DestinationArtStyle(
        colors = listOf(Color(0xFF021A36), Color(0xFF0077B6), Color(0xFF26E1FF)),
        accent = Color(0xFFC4FAFF),
        icon = Icons.Outlined.Terrain,
        tag = "CORDILLERA BLANCA",
        motif = ArtMotif.GLACIER
    )
    "lima-centro-barranco" -> DestinationArtStyle(
        colors = listOf(Color(0xFF061539), Color(0xFF0D47A1), Color(0xFF0099E5)),
        accent = Color(0xFF8CE7FF),
        icon = Icons.Outlined.Restaurant,
        tag = "COSTA & SABOR",
        motif = ArtMotif.SKYLINE
    )
    "iquitos-amazonas" -> DestinationArtStyle(
        colors = listOf(Color(0xFF041C32), Color(0xFF006478), Color(0xFF00B4D8)),
        accent = Color(0xFF9CF2FF),
        icon = Icons.Outlined.Forest,
        tag = "SELVA & RÍO",
        motif = ArtMotif.RIVER
    )
    else -> DestinationArtStyle(
        colors = listOf(Color(0xFF061539), Color(0xFF0057FF), Color(0xFF00C2FF)),
        accent = Color(0xFFA2EEFF),
        icon = Icons.Outlined.Explore,
        tag = "DESTINO PERÚ",
        motif = ArtMotif.PEAKS
    )
}

/**
 * Banner visual 100 % offline con estética geométrica de alto contraste (Persona 3 Reload)
 * personalizada para cada destino peruano.
 */
@Composable
fun DestinationBannerVisual(
    destinationId: String,
    region: String,
    altitudeMeters: Int,
    modifier: Modifier = Modifier
) {
    val style = artStyleFor(destinationId)

    Box(
        modifier = modifier
            .background(
                brush = Brush.linearGradient(colors = style.colors)
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Líneas diagonales sutiles estilo P3R
            drawLine(
                color = Color.White.copy(alpha = 0.08f),
                start = Offset(w * 0.55f, 0f),
                end = Offset(w * 0.85f, h),
                strokeWidth = 28f
            )
            drawLine(
                color = style.accent.copy(alpha = 0.14f),
                start = Offset(w * 0.72f, 0f),
                end = Offset(w * 0.98f, h),
                strokeWidth = 10f
            )

            // Anillo orbital sutil
            drawCircle(
                color = Color.White.copy(alpha = 0.14f),
                radius = h * 0.55f,
                center = Offset(w * 0.82f, h * 0.45f),
                style = Stroke(width = 3f)
            )

            when (style.motif) {
                ArtMotif.PEAKS, ArtMotif.GLACIER -> {
                    val backPeaks = Path().apply {
                        moveTo(0f, h)
                        lineTo(w * 0.18f, h * 0.52f)
                        lineTo(w * 0.36f, h * 0.78f)
                        lineTo(w * 0.56f, h * 0.34f)
                        lineTo(w * 0.78f, h * 0.74f)
                        lineTo(w * 0.92f, h * 0.48f)
                        lineTo(w, h * 0.65f)
                        lineTo(w, h)
                        close()
                    }
                    drawPath(backPeaks, color = Color.White.copy(alpha = 0.14f))

                    val frontPeaks = Path().apply {
                        moveTo(0f, h)
                        lineTo(w * 0.25f, h * 0.68f)
                        lineTo(w * 0.48f, h * 0.85f)
                        lineTo(w * 0.72f, h * 0.50f)
                        lineTo(w, h * 0.82f)
                        lineTo(w, h)
                        close()
                    }
                    drawPath(frontPeaks, color = style.accent.copy(alpha = 0.22f))
                }
                ArtMotif.WAVES, ArtMotif.RIVER -> {
                    val wave1 = Path().apply {
                        moveTo(0f, h * 0.68f)
                        cubicTo(w * 0.25f, h * 0.45f, w * 0.55f, h * 0.90f, w, h * 0.58f)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(wave1, color = Color.White.copy(alpha = 0.15f))

                    val wave2 = Path().apply {
                        moveTo(0f, h * 0.82f)
                        cubicTo(w * 0.30f, h * 0.64f, w * 0.65f, h * 0.98f, w, h * 0.72f)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(wave2, color = style.accent.copy(alpha = 0.24f))
                }
                ArtMotif.CANYON -> {
                    val leftCliff = Path().apply {
                        moveTo(0f, h * 0.25f)
                        lineTo(w * 0.32f, h * 0.42f)
                        lineTo(w * 0.48f, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(leftCliff, color = Color.White.copy(alpha = 0.14f))

                    val rightCliff = Path().apply {
                        moveTo(w, h * 0.20f)
                        lineTo(w * 0.64f, h * 0.48f)
                        lineTo(w * 0.52f, h)
                        lineTo(w, h)
                        close()
                    }
                    drawPath(rightCliff, color = style.accent.copy(alpha = 0.22f))
                }
                ArtMotif.SKYLINE -> {
                    val blocks = listOf(
                        Triple(0.54f, 0.48f, 0.08f),
                        Triple(0.64f, 0.32f, 0.09f),
                        Triple(0.75f, 0.52f, 0.07f),
                        Triple(0.84f, 0.26f, 0.10f)
                    )
                    blocks.forEach { (xFrac, yFrac, wFrac) ->
                        drawRect(
                            color = Color.White.copy(alpha = 0.15f),
                            topLeft = Offset(w * xFrac, h * yFrac),
                            size = androidx.compose.ui.geometry.Size(w * wFrac, h * (1f - yFrac))
                        )
                    }
                    drawRect(
                        color = style.accent.copy(alpha = 0.22f),
                        topLeft = Offset(0f, h * 0.80f),
                        size = androidx.compose.ui.geometry.Size(w, h * 0.20f)
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                color = Color(0xFF040A1A).copy(alpha = 0.55f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = style.icon,
                        contentDescription = null,
                        tint = style.accent,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = style.tag,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }

            Surface(
                color = Color(0xFF040A1A).copy(alpha = 0.55f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = "$region · ${altitudeMeters}m",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = style.accent,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}
