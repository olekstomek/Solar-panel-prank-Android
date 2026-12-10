package pl.olekstomek.solarcharger

import android.graphics.BitmapFactory
import android.util.TypedValue
import android.widget.ImageView
import androidx.annotation.DrawableRes

/**
 * Shows a small version of a drawable, at least [minSidePx] on its shorter side.
 *
 * The bundled photos are about 1000 x 2000 pixels. Decoding them whole just for a small
 * preview would cost several megabytes each, so bitmaps are decoded at a reduced size.
 * Vector drawables are drawn at the view's size anyway, so they are set as they are.
 */
fun ImageView.setThumbnail(@DrawableRes resId: Int, minSidePx: Int) {
    val value = TypedValue()
    resources.getValue(resId, value, true)
    if (value.string?.endsWith(".xml") == true) {
        setImageResource(resId)
        return
    }

    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeResource(resources, resId, bounds)
    val options = BitmapFactory.Options().apply {
        inSampleSize = sampleSizeFor(bounds.outWidth, bounds.outHeight, minSidePx)
    }
    setImageBitmap(BitmapFactory.decodeResource(resources, resId, options))
}

/** The biggest power of two that keeps the shorter side of the decoded image at least [minSidePx]. */
internal fun sampleSizeFor(width: Int, height: Int, minSidePx: Int): Int {
    val shorterSide = minOf(width, height)
    var sampleSize = 1
    while (shorterSide / (sampleSize * 2) >= minSidePx) {
        sampleSize *= 2
    }
    return sampleSize
}
