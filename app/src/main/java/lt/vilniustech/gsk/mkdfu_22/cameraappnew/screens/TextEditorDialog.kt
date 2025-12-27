package lt.vilniustech.gsk.mkdfu_22.cameraappnew.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TextEditorDialog(
    initialText: String = "",
    initialColor: Color = Color.White,
    initialFontSize: Float = 20f,
    onCancel: () -> Unit,
    onSave: (String, Color, Float) -> Unit
) {
    var text by remember { mutableStateOf(initialText) }
    var selectedColor by remember { mutableStateOf(initialColor) }
    var fontSize by remember { mutableStateOf(initialFontSize) }

    AlertDialog(
        onDismissRequest = onCancel,
        title = {
            Text("Add Text", fontSize = 22.sp, color = Color.White)
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Spacer(modifier = Modifier.height(8.dp))

                // Text input
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Enter text") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Color Picker
                Text("Color", color = Color.White)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ColorCircle(Color.White) { selectedColor = Color.White }
                    ColorCircle(Color.Black) { selectedColor = Color.Black }
                    ColorCircle(Color.Red) { selectedColor = Color.Red }
                    ColorCircle(Color.Blue) { selectedColor = Color.Blue }
                    ColorCircle(Color.Green) { selectedColor = Color.Green }
                    ColorCircle(Color(0xFF6C5CE7)) { selectedColor = Color(0xFF6C5CE7) }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Font Size
                Text("Font Size: ${fontSize.toInt()}", color = Color.White)
                Slider(
                    value = fontSize,
                    onValueChange = { fontSize = it },
                    valueRange = 12f..80f
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (text.isNotBlank()) {
                        onSave(text, selectedColor, fontSize)
                    } else {
                        onCancel()
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onCancel) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun ColorCircle(color: Color, onSelect: () -> Unit) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .background(color = color, shape = MaterialTheme.shapes.small)
            .clickable { onSelect() }
    )
}
