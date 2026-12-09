package com.royal.pokerclub.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.royal.pokerclub.ui.theme.RoyalGold
import com.royal.pokerclub.ui.theme.RoyalLightGold
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun RoyalAvatar(path: String?, modifier: Modifier = Modifier, loadImage: suspend (String) -> ByteArray?) {
    val bitmap = produceState<android.graphics.Bitmap?>(initialValue = null, path) {
        value = if (path.isNullOrBlank()) null else withContext(Dispatchers.IO) {
            runCatching {
                val bytes = loadImage(path)
                if (bytes == null) null else BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            }.getOrNull()
        }
    }
    Box(modifier.clip(CircleShape).background(Color(0xFF332B20))) {
        val image = bitmap.value
        if (image != null) {
            Image(image.asImageBitmap(), contentDescription = "Аватар", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else {
            Canvas(Modifier.fillMaxSize()) {
                val unit = size.minDimension
                val personColor = Color(0xFFE7D8B9)
                drawCircle(personColor, unit * 0.145f, Offset(size.width * 0.5f, size.height * 0.56f))
                val body = Path().apply {
                    moveTo(size.width * 0.17f, size.height * 0.94f)
                    cubicTo(size.width * 0.18f, size.height * 0.70f, size.width * 0.34f, size.height * 0.65f, size.width * 0.5f, size.height * 0.65f)
                    cubicTo(size.width * 0.67f, size.height * 0.65f, size.width * 0.82f, size.height * 0.71f, size.width * 0.83f, size.height * 0.94f)
                    close()
                }
                drawPath(body, personColor)
                val crown = Path().apply {
                    moveTo(size.width * 0.31f, size.height * 0.34f)
                    lineTo(size.width * 0.28f, size.height * 0.20f)
                    lineTo(size.width * 0.39f, size.height * 0.28f)
                    lineTo(size.width * 0.5f, size.height * 0.12f)
                    lineTo(size.width * 0.61f, size.height * 0.28f)
                    lineTo(size.width * 0.72f, size.height * 0.20f)
                    lineTo(size.width * 0.69f, size.height * 0.34f)
                    close()
                }
                drawPath(crown, RoyalGold)
                drawRect(RoyalLightGold, Offset(size.width * 0.31f, size.height * 0.34f), Size(size.width * 0.38f, unit * 0.055f))
            }
        }
    }
}
