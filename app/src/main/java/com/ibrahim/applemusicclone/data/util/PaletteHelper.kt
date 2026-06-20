package com.ibrahim.applemusicclone.data.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import androidx.compose.ui.graphics.Color
import androidx.palette.graphics.Palette
import coil.ImageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

//Coil ile image yükleniyor
//bitmap’e dönüştürülüyor
//Palette ile baskın renk çıkarılıyor
//birkaç farklı swatch sırasıyla deneniyor
//en uygun renk Compose Color olarak dönüyor
//Bu fonksiyon PlayerScreende kullanılıyor.
suspend fun extractDominantColor(
    context: Context,
    imageUrl: String?,
    defaultColor: Color = Color(0xFFE1D0C3)
): Color {
    if (imageUrl.isNullOrBlank()) return defaultColor

    return withContext(Dispatchers.IO) {
        try {
            val loader = ImageLoader(context)
            val request = ImageRequest.Builder(context)
                .data(imageUrl)
                .allowHardware(false)
                .build()

            val result = loader.execute(request)
            if (result !is SuccessResult) return@withContext defaultColor

            val bitmap = (result.drawable as? BitmapDrawable)?.bitmap
                ?: return@withContext defaultColor

            val palette = Palette.from(bitmap).generate()

            val argb = palette.darkVibrantSwatch?.rgb
                ?: palette.vibrantSwatch?.rgb
                ?: palette.darkMutedSwatch?.rgb
                ?: palette.dominantSwatch?.rgb
                ?: return@withContext defaultColor

            Color(argb)
        } catch (e: Exception) {
            defaultColor
        }
    }
}