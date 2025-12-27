package lt.vilniustech.gsk.mkdfu_22.cameraappnew.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CameraScreen(
    onOpenCamera: () -> Unit,
    onOpenGallery: () -> Unit
) {
    // AMOLED Theme Colors
    val background = Color(0xFF000000)
    val cardColor = Color(0xFF1A1A1A)
    val neonAccent = Color(0xFF6C5CE7)
    val textColor = Color(0xFFEAEAEA)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A1A1A),  // üst
                        Color(0xFF121212)   // alt
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
    Column(
            modifier = Modifier
                .fillMaxWidth(0.85f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {

            Text(
                text = "Camera App",
                color = neonAccent,
                fontSize = 32.sp
            )

            MenuButton(
                label = "Open Camera",
                icon = Icons.Default.CameraAlt,
                bgColor = cardColor,
                textColor = textColor,
                borderColor = neonAccent,
                onClick = onOpenCamera
            )

            MenuButton(
                label = "Photo History",
                icon = Icons.Default.PhotoLibrary,
                bgColor = cardColor,
                textColor = textColor,
                borderColor = neonAccent,
                onClick = onOpenGallery
            )
        }
    }
}

@Composable
fun MenuButton(
    label: String,
    icon: ImageVector,
    bgColor: Color,
    textColor: Color,
    borderColor: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp),
        shape = RoundedCornerShape(22.dp),
        color = bgColor,
        tonalElevation = 4.dp,
        shadowElevation = 8.dp,
        border = ButtonDefaults.outlinedButtonBorder.copy(
            width = 2.dp,
            brush = Brush.horizontalGradient(listOf(borderColor, bgColor))
        ),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = borderColor,
                modifier = Modifier.size(40.dp)
            )

            Text(
                text = label,
                fontSize = 24.sp,
                color = textColor
            )
        }
    }
}
