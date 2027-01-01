package br.com.cubesoftware.cubelist

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

// The Google attribution sample contains 3 columns and 2 rows. Display only
// the full-color "powered by Google Translate" badge, on its white background.
@Composable
fun GoogleTranslationBadge() {
    val resources = LocalContext.current.resources
    val sheet = remember(resources) {
        ImageBitmap.imageResource(resources, R.drawable.google_translate_attribution)
    }
    val label = ui("Tradução automática pelo Google Tradutor")
    Canvas(
        modifier = Modifier.widthIn(max = 212.dp).fillMaxWidth()
            .aspectRatio(212f / 45f).background(Color.White)
            .semantics { contentDescription = label }
    ) {
        drawImage(
            image = sheet,
            srcOffset = IntOffset.Zero,
            srcSize = IntSize(212, 45),
            dstOffset = IntOffset.Zero,
            dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt())
        )
    }
}
