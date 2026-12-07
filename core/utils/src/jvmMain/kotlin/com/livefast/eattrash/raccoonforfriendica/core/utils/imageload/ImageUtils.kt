package com.livefast.eattrash.raccoonforfriendica.core.utils.imageload

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asComposeImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import coil3.annotation.ExperimentalCoilApi
import coil3.decode.Decoder
import coil3.decode.SkiaImageDecoder
import coil3.network.NetworkFetcher
import coil3.network.ktor3.KtorNetworkFetcherFactory
import com.livefast.eattrash.raccoonforfriendica.core.utils.network.provideHttpClientEngine
import io.ktor.client.HttpClient
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo

private const val BYTES_PER_PIXEL = 4
private const val ALPHA_BYTE_OFFSET = 3
private const val RED_SHIFT = 16
private const val GREEN_SHIFT = 8
private const val ALPHA_SHIFT = 24
private const val CHANNEL_MASK = 0xff

actual fun ByteArray.toComposeImageBitmap(): ImageBitmap = Image.makeFromEncoded(this).toComposeImageBitmap()

actual fun IntArray.toComposeImageBitmap(width: Int, height: Int): ImageBitmap {
    val bmp = Bitmap()
    val info = ImageInfo(width, height, ColorType.RGBA_8888, ColorAlphaType.PREMUL)

    // manually convert ARGB to RGBA because Skia's RGBA_8888 expects this specific byte order
    val pixels = ByteArray(width * height * BYTES_PER_PIXEL)
    for (i in indices) {
        val argb = this[i]
        val offset = i * BYTES_PER_PIXEL
        pixels[offset] = ((argb shr RED_SHIFT) and CHANNEL_MASK).toByte() // R
        pixels[offset + 1] = ((argb shr GREEN_SHIFT) and CHANNEL_MASK).toByte() // G
        pixels[offset + 2] = (argb and CHANNEL_MASK).toByte() // B
        pixels[offset + ALPHA_BYTE_OFFSET] = ((argb shr ALPHA_SHIFT) and CHANNEL_MASK).toByte() // A
    }
    bmp.installPixels(info, pixels, info.minRowBytes)

    return bmp.asComposeImageBitmap()
}

actual fun getNativeDecoders(): List<Decoder.Factory> = buildList {
    add(SkiaImageDecoder.Factory())
}

@OptIn(ExperimentalCoilApi::class)
actual fun getNativeFetchers(): List<NetworkFetcher.Factory> = buildList {
    val httpClient = HttpClient(provideHttpClientEngine())
    add(KtorNetworkFetcherFactory(httpClient))
}
