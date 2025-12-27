package lt.vilniustech.gsk.mkdfu_22.cameraappnew.utils

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import java.io.OutputStream
import java.io.File
import java.io.FileOutputStream
import android.graphics.Paint
import android.graphics.Color
import android.graphics.Typeface
import androidx.core.content.FileProvider


fun viewToBitmap(view: View, width: Int, height: Int): Bitmap {
    val bitmap = Bitmap.createBitmap(
        width,
        height,
        Bitmap.Config.ARGB_8888
    )

    val canvas = Canvas(bitmap)
    view.draw(canvas)

    return bitmap
}

fun saveBitmapToGallery(
    context: Context,
    bitmap: Bitmap
): Uri? {

    val filename = "IMG_${System.currentTimeMillis()}.jpg"

    val contentValues = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, filename)
        put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
        put(
            MediaStore.Images.Media.RELATIVE_PATH,
            "Pictures/CameraAppNew"
        )
    }

    val resolver = context.contentResolver
    val imageUri = resolver.insert(
        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
        contentValues
    )

    imageUri?.let { uri ->
        val outputStream: OutputStream? =
            resolver.openOutputStream(uri)

        outputStream?.use {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, it)
        }
    }

    return imageUri
}


fun saveBitmapToCache(
    context: Context,
    bitmap: Bitmap
): Uri {

    val file = File(context.cacheDir, "watermarked_${System.currentTimeMillis()}.jpg")

    FileOutputStream(file).use { out ->
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out)
    }

    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.provider",
        file
    )
}

fun addWatermark(
    original: Bitmap,
    watermarkText: String
): Bitmap {

    // Orijinal bitmap mutable değilse kopyala
    val result = original.copy(Bitmap.Config.ARGB_8888, true)

    val canvas = Canvas(result)

    val paint = Paint().apply {
        color = Color.WHITE
        alpha = 180                 // yarı şeffaf
        textSize = original.width * 0.04f
        typeface = Typeface.DEFAULT_BOLD
        isAntiAlias = true
    }

    val padding = original.width * 0.04f

    val x = padding
    val y = original.height - padding

    canvas.drawText(watermarkText, x, y, paint)

    return result
}