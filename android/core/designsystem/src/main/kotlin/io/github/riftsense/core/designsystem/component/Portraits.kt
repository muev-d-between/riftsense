package io.github.riftsense.core.designsystem.component

import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.riftsense.core.designsystem.theme.RiftIcons
import io.github.riftsense.core.designsystem.theme.RiftRadii

enum class RiftPortraitSize(val size: Dp) {
    Inline(24.dp),
    Ban(32.dp),
    List(40.dp),
    Picker(48.dp),
    Detail(64.dp),
    Hero(96.dp),
}

private val portraitCache = LruCache<String, androidx.compose.ui.graphics.ImageBitmap>(64)

@Composable
fun RiftPortrait(
    painter: Painter?,
    contentDescription: String?,
    size: RiftPortraitSize,
    modifier: Modifier = Modifier,
    ringColor: Color? = null,
    imagePath: String? = null,
) {
    val context = LocalContext.current
    val image = remember(imagePath) {
        imagePath?.let { path ->
            portraitCache.get(path) ?: runCatching {
                context.assets.open("rift-data/$path").use { stream ->
                    BitmapFactory.decodeStream(stream)?.asImageBitmap()
                }
            }.getOrNull()?.also { portraitCache.put(path, it) }
        }
    }
    val shape = RoundedCornerShape(RiftRadii.standard.small)
    Box(
        modifier = modifier
            .size(size.size)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .then(
                if (ringColor == null) {
                    Modifier
                } else {
                    Modifier.border(2.dp, ringColor, shape)
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        when {
            image != null -> Image(
                bitmap = image,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )

            painter != null -> Image(
                painter = painter,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )

            else -> Icon(
                painter = painterResource(RiftIcons.Person),
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxSize(0.6f),
            )
        }
    }
}
