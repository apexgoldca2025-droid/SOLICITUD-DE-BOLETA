package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.R

const val OGH_LOGO_ASPECT_RATIO = 910f / 436f

/**
 * Fondo institucional con el logo OGH grande, centrado y sin fondo (marca de agua sutil).
 */
@Composable
fun OghWatermarkBackground(
    modifier: Modifier = Modifier,
    watermarkAlpha: Float = 0.18f,
    logoWidthFraction: Float = 0.96f,
    content: @Composable BoxScope.() -> Unit,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_ogh_logo)
    } else null

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(androidx.compose.ui.graphics.Color.White),
    ) {
        AsyncImage(
            model = R.drawable.img_ogh_logo,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(logoWidthFraction)
                .aspectRatio(OGH_LOGO_ASPECT_RATIO)
                .alpha(watermarkAlpha),
        )
        content()
    }
}

/**
 * Logo OGH limpio sin fondo ni caja contenedora para usar como título principal.
 */
@Composable
fun OghTitleLogo(
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_ogh_logo)
    } else null

    AsyncImage(
        model = R.drawable.img_ogh_logo,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Fit,
        modifier = modifier.aspectRatio(OGH_LOGO_ASPECT_RATIO),
    )
}
