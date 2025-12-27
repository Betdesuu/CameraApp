package lt.vilniustech.gsk.mkdfu_22.cameraappnew.screens

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import kotlin.math.roundToInt
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.ui.res.painterResource
import lt.vilniustech.gsk.mkdfu_22.cameraappnew.R
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.IntSize
import android.view.View
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalContext
import android.content.Intent
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import lt.vilniustech.gsk.mkdfu_22.cameraappnew.utils.addWatermark
import lt.vilniustech.gsk.mkdfu_22.cameraappnew.utils.saveBitmapToCache



// Text veri modeli
data class TextData(
    var text: String,
    var x: Float,
    var y: Float,
    var color: Color,
    var fontSize: Float
)

data class StickerData(
    val resId: Int,
    var x: Float,
    var y: Float
)

data class FrameData(
    var resId: Int,
    var x: Float,
    var y: Float,
    var scale: Float = 1f
)

enum class FilterType {
    NONE,
    BW,
    SEPIA,
    SHARP
}


@Composable
fun EditorScreen(
    photoUri: Uri,
    onBack: () -> Unit,
    onSave: () -> Unit
) {
    // Aktif mod
    var activeMode by remember { mutableStateOf("none") }

    // Draw state
    var selectedColor by remember { mutableStateOf(Color.Red) }
    var strokeWidth by remember { mutableStateOf(12f) }

    // TEXT TOOL STATE
    var showTextDialog by remember { mutableStateOf(false) }
    var tappedPosition by remember { mutableStateOf(Offset.Zero) }
    var textItems by remember { mutableStateOf(mutableListOf<TextData>()) }

    // Düzenleme ve silme için yeni değişkenler
    var editIndex by remember { mutableStateOf<Int?>(null) }
    var deleteIndex by remember { mutableStateOf<Int?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    // Düzenleme modunda geçici text değerleri
    var tempText by remember { mutableStateOf("") }
    var tempColor by remember { mutableStateOf(Color.White) }
    var tempFontSize by remember { mutableStateOf(24f) }

    // STICKERS STATE
    val stickers = remember { mutableStateListOf<StickerData>() }
    var selectedStickerResId by remember { mutableStateOf<Int?>(null) }

    var showStickerDeleteDialog by remember { mutableStateOf(false) }
    var stickerDeleteIndex by remember { mutableStateOf<Int?>(null) }

    // FILTER STATE
    var currentFilter by remember { mutableStateOf(FilterType.NONE) }

    var frameData by remember { mutableStateOf<FrameData?>(null) }
    var showFrameDeleteDialog by remember { mutableStateOf(false) }

    var editorSize by remember { mutableStateOf(IntSize.Zero) }
    val rootView = LocalView.current

    val context = LocalContext.current
    var toolbarHeightPx by remember { mutableStateOf(0) }

    var showSaveDialog by remember { mutableStateOf(false) }
    var savedImageUri by remember { mutableStateOf<Uri?>(null) }

    val watermarkText = "Betül Tütüncü - MKDFU_22"





    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(activeMode, selectedStickerResId) {
                detectTapGestures { offset ->

                    // 1) TEXT MODU → yeni yazı ekleme
                    if (activeMode == "text") {
                        tappedPosition = offset
                        editIndex = null
                        tempText = ""
                        tempColor = Color.White
                        tempFontSize = 20f
                        showTextDialog = true
                    }

                    // 2) STICKER MODU → seçili sticker’ı ekrana koyma
                    else if (activeMode == "stickers" && selectedStickerResId != null) {
                        stickers.add(
                            StickerData(
                                resId = selectedStickerResId!!,
                                x = offset.x,
                                y = offset.y
                            )
                        )
                    }
                }
            }

    ) {

        Box(
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned {
                    editorSize = IntSize(
                        width = it.size.width,
                        height = (it.size.height - toolbarHeightPx).coerceAtLeast(0)
                    )
                }
        ) {
            // ---- FOTOĞRAF ----
            AsyncImage(
                model = photoUri,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(1f),
                contentScale = ContentScale.Fit,
                colorFilter = getColorFilterFor(currentFilter)   //  filtre burada uygulanıyor
            )

            // ---- STICKERLAR ---
            stickers.forEachIndexed { index, sticker ->

                // Her sticker için ekranda görünen konumu tutan state
                var offsetX by remember { mutableStateOf(sticker.x) }
                var offsetY by remember { mutableStateOf(sticker.y) }

                Image(
                    painter = painterResource(id = sticker.resId),
                    contentDescription = null,
                    modifier = Modifier
                        .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                        .zIndex(3f)
                        .pointerInput("sticker_drag_$index") {
                            detectDragGestures { change, dragAmount ->
                                change.consume()

                                // Ekrandaki state'i güncelle
                                offsetX += dragAmount.x
                                offsetY += dragAmount.y

                                // Modeli de güncelle ki konum kalıcı olsun
                                sticker.x = offsetX
                                sticker.y = offsetY
                            }
                        }
                        .pointerInput("sticker_tap_$index") {
                            detectTapGestures(
                                onLongPress = {
                                    stickerDeleteIndex = index
                                    showStickerDeleteDialog = true
                                }
                            )
                        }
                )
            }

            // ---- FRAME KATMANI ----
            frameData?.let { frame ->

                var offsetX by remember { mutableStateOf(frame.x) }
                var offsetY by remember { mutableStateOf(frame.y) }
                var scale by remember { mutableStateOf(frame.scale) }

                Image(
                    painter = painterResource(id = frame.resId),
                    contentDescription = null,
                    modifier = Modifier
                        .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                        .size((300 * scale).dp)
                        .zIndex(4f)
                        .pointerInput("frame_gestures") {
                            detectTransformGestures(
                                onGesture = { _, pan, zoom, _ ->

                                    //  SÜRÜKLEME
                                    offsetX += pan.x
                                    offsetY += pan.y
                                    frame.x = offsetX
                                    frame.y = offsetY

                                    //  ZOOM
                                    scale *= zoom
                                    if (scale < 0.5f) scale = 0.5f
                                    if (scale > 3f) scale = 3f
                                    frame.scale = scale
                                }
                            )
                        }
                        .pointerInput("frame_long_press") {
                            detectTapGestures(
                                onLongPress = {
                                    showFrameDeleteDialog = true
                                }
                            )
                        }
                )
            }



            // ---- KAYDEDİLMİŞ TEXTLER ----
            textItems.forEachIndexed { index, item ->

                // Lokal offset state
                var offsetX by remember { mutableStateOf(item.x) }
                var offsetY by remember { mutableStateOf(item.y) }

                Text(
                    text = item.text,
                    fontSize = item.fontSize.sp,
                    color = item.color,
                    modifier = Modifier
                        .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                        .zIndex(5f)
                        .pointerInput(index) {
                            detectTapGestures(
                                onTap = {
                                    // düzenleme modu
                                    editIndex = index
                                    tempText = item.text
                                    tempColor = item.color
                                    tempFontSize = item.fontSize
                                    showTextDialog = true
                                },
                                onLongPress = {
                                    // silme modu
                                    deleteIndex = index
                                    showDeleteDialog = true
                                }
                            )
                        }
                        .pointerInput(index) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                offsetX += dragAmount.x
                                offsetY += dragAmount.y
                                item.x = offsetX
                                item.y = offsetY
                            }
                        }
                )
            }


            // ---- ÇİZİM KATMANI ----
            if (activeMode == "draw") {
                DrawingCanvas(
                    modifier = Modifier.fillMaxSize().zIndex(2f),
                    strokeColor = selectedColor,
                    strokeWidth = strokeWidth
                )
            }

        }



        // ---- RENK PALETİ ----
        if (activeMode == "draw") {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(52.dp)
                    .padding(start = 8.dp, top = 60.dp, bottom = 80.dp)
                    .align(Alignment.CenterStart)
                    .zIndex(4f),
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
            ) {
                ColorOption(Color.Red) { selectedColor = Color.Red }
                ColorOption(Color.Blue) { selectedColor = Color.Blue }
                ColorOption(Color.Green) { selectedColor = Color.Green }
                ColorOption(Color.White) { selectedColor = Color.White }
                ColorOption(Color.Black) { selectedColor = Color.Black }
                ColorOption(Color(0xFF6C5CE7)) { selectedColor = Color(0xFF6C5CE7) }
            }
        }


        // ---- BRUSH SLIDER ----
        if (activeMode == "draw") {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(250.dp)
                    .padding(end = 8.dp)
                    .align(Alignment.CenterEnd)
                    .zIndex(4f),
                contentAlignment = Alignment.Center
            ) {
                // SLIDER
                Slider(
                    value = strokeWidth,
                    onValueChange = { strokeWidth = it },
                    valueRange = 4f..40f,
                    modifier = Modifier
                        .height(400.dp)
                        .rotate(90f)
                )

                // SLIDER ÜZERİNDEKİ TEXT
                Text(
                    text = strokeWidth.toInt().toString(),
                    color = Color.White,
                    modifier = Modifier
                        .offset(y = (-150).dp)   // slider yüksekliğine göre ayar
                )
            }
        }



        // ---- ALT TOOLBAR ----
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color(0xAA000000))
                .padding(16.dp)
                .zIndex(5f)
                .onGloballyPositioned {
                    toolbarHeightPx = it.size.height
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text("Editing Tools", color = Color.White, fontSize = 20.sp)

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ToolButton("Text", activeMode == "text") { activeMode = "text" }

                ToolButton("Stickers", activeMode == "stickers") { activeMode = "stickers" }
                ToolButton("Filters", activeMode == "filters") { activeMode = "filters" }
                ToolButton("Frame", activeMode == "frame") { activeMode = "frame" }
                ToolButton("Draw", activeMode == "draw") {
                    activeMode = if (activeMode == "draw") "none" else "draw"
                }
            }

            // 🔥 FILTER BUTTONS
            if (activeMode == "filters") {
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterButton("Original", currentFilter == FilterType.NONE) {
                        currentFilter = FilterType.NONE
                    }
                    FilterButton("B/W", currentFilter == FilterType.BW) {
                        currentFilter = FilterType.BW
                    }
                    FilterButton("Sepia", currentFilter == FilterType.SEPIA) {
                        currentFilter = FilterType.SEPIA
                    }
                    FilterButton("Sharp", currentFilter == FilterType.SHARP) {
                        currentFilter = FilterType.SHARP
                    }
                }
            }

            // Stickers modunda sticker seçme paneli
            if (activeMode == "stickers") {
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StickerOption(R.drawable.bunny) { selectedStickerResId = R.drawable.bunny }
                    StickerOption(R.drawable.glasses) { selectedStickerResId = R.drawable.glasses }
                    StickerOption(R.drawable.sunglasses) { selectedStickerResId = R.drawable.sunglasses }
                    StickerOption(R.drawable.hat) { selectedStickerResId = R.drawable.hat }
                    StickerOption(R.drawable.heart) { selectedStickerResId = R.drawable.heart }
                    StickerOption(R.drawable.confetti) { selectedStickerResId = R.drawable.confetti }
                }
            }

            if (activeMode == "frame") {
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StickerOption(R.drawable.frame1) {
                        frameData = FrameData(
                            resId = R.drawable.frame1,
                            x = 200f,
                            y = 200f,
                            scale = 1f
                        )
                    }
                }
            }


        }

        // ---- BACK / SAVE ----
        Button(
            onClick = onBack,
            modifier = Modifier.align(Alignment.TopStart).padding(16.dp).zIndex(6f)
        ) { Text("Back") }

        Button(
            onClick = {
                if (editorSize.width > 0 && editorSize.height > 0) {

                    val bitmap = lt.vilniustech.gsk.mkdfu_22.cameraappnew.utils.viewToBitmap(
                        view = rootView,
                        width = editorSize.width,
                        height = editorSize.height
                    )

                    val savedUri =
                        lt.vilniustech.gsk.mkdfu_22.cameraappnew.utils.saveBitmapToGallery(
                            context = context,
                            bitmap = bitmap
                        )

                    if (savedUri != null) {
                        savedImageUri = savedUri
                        showSaveDialog = true
                    }
                }
            },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .zIndex(6f)
        ) {
            Text("Save")
        }


    }


    // ---- TEXT EDITOR DIALOG ----
    if (showTextDialog) {
        TextEditorDialog(
            initialText = tempText,
            initialColor = tempColor,
            initialFontSize = tempFontSize,
            onCancel = {
                showTextDialog = false
                editIndex = null
            },
            onSave = { text, color, fontSize ->

                if (editIndex != null) {
                    //  mevcut yazıyı düzenle
                    val item = textItems[editIndex!!]
                    item.text = text
                    item.color = color
                    item.fontSize = fontSize
                } else {
                    //  yeni yazı ekle
                    textItems.add(
                        TextData(
                            text = text,
                            x = tappedPosition.x,
                            y = tappedPosition.y,
                            color = color,
                            fontSize = fontSize
                        )
                    )
                }

                showTextDialog = false
                editIndex = null
            }
        )
    }


    // ---- DELETE DIALOG ----
    if (showDeleteDialog && deleteIndex != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Text?") },
            text = { Text("This cannot be undone.", color = Color.LightGray) },
            confirmButton = {
                TextButton(onClick = {
                    textItems.removeAt(deleteIndex!!)
                    deleteIndex = null
                    showDeleteDialog = false
                }) {
                    Text("Delete", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    deleteIndex = null
                    showDeleteDialog = false
                }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showFrameDeleteDialog && frameData != null) {
        AlertDialog(
            onDismissRequest = { showFrameDeleteDialog = false },
            title = { Text("Delete Frame?") },
            text = { Text("This action cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    frameData = null   // çerçeveyi tamamen kaldırıyoruz
                    showFrameDeleteDialog = false
                }) {
                    Text("Delete", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showFrameDeleteDialog = false
                }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showStickerDeleteDialog && stickerDeleteIndex != null) {
        AlertDialog(
            onDismissRequest = {
                showStickerDeleteDialog = false
                stickerDeleteIndex = null
            },
            title = { Text("Delete sticker?") },
            text = { Text("This action cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    stickers.removeAt(stickerDeleteIndex!!)
                    stickerDeleteIndex = null
                    showStickerDeleteDialog = false
                }) {
                    Text("Delete", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showStickerDeleteDialog = false
                    stickerDeleteIndex = null
                }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showSaveDialog && savedImageUri != null) {

        AlertDialog(
            onDismissRequest = {
                showSaveDialog = false
            },
            title = {
                Text("Photo Saved")
            },
            text = {
                Column(
                    modifier = Modifier
                        .widthIn(max = 300.dp)   //  dialog yatayda dar
                        .wrapContentHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    // FOTO ÖNİZLEME KAPSAYICI
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(3f / 4f)   //  dikey hissiyat
                            .clip(RoundedCornerShape(14.dp))
                    ) {

                        AsyncImage(
                            model = savedImageUri,
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 8.dp), //  sağ-sol kırpma hissi
                            contentScale = ContentScale.Crop
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        Button(
                            modifier = Modifier.weight(1f),
                            onClick = {
                                val intent = Intent(
                                    Intent.ACTION_VIEW,
                                    savedImageUri
                                ).apply {
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }

                                context.startActivity(intent)
                                showSaveDialog = false
                                onSave()
                            }
                        ) {
                            Text("View in gallery")
                        }

                        Button(
                            modifier = Modifier.weight(1f),
                            onClick = {

                                // Galeriye kaydedilmiş bitmap’i tekrar al
                                val originalBitmap =
                                    lt.vilniustech.gsk.mkdfu_22.cameraappnew.utils.viewToBitmap(
                                        view = rootView,
                                        width = editorSize.width,
                                        height = editorSize.height
                                    )

                                // Watermark ekle
                                val watermarkedBitmap =
                                    addWatermark(
                                        original = originalBitmap,
                                        watermarkText = watermarkText
                                    )

                                // Cache’e kaydet (sadece mail için)
                                val cacheUri =
                                    saveBitmapToCache(
                                        context = context,
                                        bitmap = watermarkedBitmap
                                    )

                                // Mail intent
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "image/jpeg"
                                    putExtra(Intent.EXTRA_STREAM, cacheUri)
                                    putExtra(Intent.EXTRA_SUBJECT, "Edited Photo")
                                    putExtra(Intent.EXTRA_TEXT, "Photo edited with CameraAppNew")
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }

                                context.startActivity(
                                    Intent.createChooser(intent, "Send photo via email")
                                )

                                showSaveDialog = false
                                onSave()
                            }
                        ) {
                            Text("Send by email")
                        }

                    }
                }
            },
            confirmButton = {},
            dismissButton = {}
        )
    }


}



// -------------------------------------------------------------
// ToolButton
// -------------------------------------------------------------
@Composable
fun ToolButton(
    label: String,
    isActive: Boolean = false,
    onClick: () -> Unit
) {
    val background = if (isActive) Color(0xFF6C5CE7) else Color(0xFF1A1A1A)
    val textColor = if (isActive) Color.White else Color.LightGray

    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = background,
            contentColor = textColor
        )
    ) {
        Text(label)
    }
}


// -------------------------------------------------------------
// ColorOption
// -------------------------------------------------------------
@Composable
fun ColorOption(color: Color, onSelect: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .background(color, shape = MaterialTheme.shapes.small)
            .clickable { onSelect() }
    )
}

@Composable
fun StickerOption(resId: Int, onSelect: () -> Unit) {
    Surface(
        modifier = Modifier
            .size(64.dp)
            .clickable { onSelect() },
        shape = MaterialTheme.shapes.medium,
        color = Color(0x33FFFFFF)
    ) {
        Image(
            painter = painterResource(id = resId),
            contentDescription = null,
            modifier = Modifier
                .padding(8.dp)
                .fillMaxSize()
        )
    }
}

@Composable
fun FilterButton(
    label: String,
    isActive: Boolean,
    onClick: () -> Unit
) {
    val bg = if (isActive) Color(0xFF6C5CE7) else Color(0xFF1A1A1A)
    val textColor = if (isActive) Color.White else Color.LightGray

    OutlinedButton(
        onClick = onClick,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = bg,
            contentColor = textColor
        )
    ) {
        Text(label, fontSize = 14.sp)
    }
}

fun getColorFilterFor(filter: FilterType): ColorFilter? {
    return when (filter) {
        FilterType.NONE -> null

        FilterType.BW -> {
            val matrix = ColorMatrix().apply {
                setToSaturation(0f) // gri ton
            }
            ColorFilter.colorMatrix(matrix)
        }

        FilterType.SEPIA -> {
            // Klasik sepia matrisi
            val sepiaMatrix = ColorMatrix(
                floatArrayOf(
                    0.393f, 0.769f, 0.189f, 0f, 0f,
                    0.349f, 0.686f, 0.168f, 0f, 0f,
                    0.272f, 0.534f, 0.131f, 0f, 0f,
                    0f,     0f,     0f,     1f, 0f
                )
            )
            ColorFilter.colorMatrix(sepiaMatrix)
        }

        FilterType.SHARP -> {
            // Gerçek sharpen değil, yüksek kontrast + hafif parlaklık → görsel olarak keskin durur
            val contrast = 1.3f
            val translate = (-0.1f * 255f)

            val sharpMatrix = ColorMatrix(
                floatArrayOf(
                    contrast, 0f,       0f,       0f, translate,
                    0f,       contrast, 0f,       0f, translate,
                    0f,       0f,       contrast, 0f, translate,
                    0f,       0f,       0f,       1f, 0f
                )
            )
            ColorFilter.colorMatrix(sharpMatrix)
        }
    }
}


