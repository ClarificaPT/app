package com.example.clarifica.core.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

@Suppress("CheckReturnValue")
public val Pill: ImageVector
    get() {
        if (_pill != null) {
            return _pill!!
        }
        _pill =
            ImageVector.Builder(
                name = "pill",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            )
                .apply {
                    path(
                        fill = SolidColor(Color.Black),
                        fillAlpha = 1f,
                        stroke = null,
                        strokeAlpha = 1f,
                        strokeLineWidth = 1f,
                        strokeLineCap = StrokeCap.Butt,
                        strokeLineJoin = StrokeJoin.Bevel,
                        strokeLineMiter = 1f,
                        pathFillType = PathFillType.Companion.NonZero,
                    ) {
                        moveTo(8.63f, 21f)
                        quadTo(6.28f, 21f, 4.64f, 19.36f)
                        reflectiveQuadTo(3f, 15.38f)
                        quadTo(3f, 14.25f, 3.43f, 13.23f)
                        reflectiveQuadTo(4.65f, 11.4f)
                        lineTo(11.4f, 4.65f)
                        quadToRelative(0.8f, -0.8f, 1.83f, -1.23f)
                        reflectiveQuadTo(15.38f, 3f)
                        quadToRelative(2.35f, 0f, 3.99f, 1.64f)
                        reflectiveQuadTo(21f, 8.63f)
                        quadToRelative(0f, 1.13f, -0.42f, 2.15f)
                        reflectiveQuadTo(19.35f, 12.6f)
                        lineTo(12.6f, 19.35f)
                        quadToRelative(-0.8f, 0.8f, -1.83f, 1.22f)
                        reflectiveQuadTo(8.63f, 21f)
                        close()
                        moveToRelative(6.65f, -7.15f)
                        lineTo(17.95f, 11.2f)
                        quadToRelative(0.5f, -0.5f, 0.78f, -1.18f)
                        reflectiveQuadTo(19f, 8.63f)
                        quadTo(19f, 7.13f, 17.94f, 6.06f)
                        reflectiveQuadTo(15.38f, 5f)
                        quadToRelative(-0.72f, 0f, -1.4f, 0.27f)
                        reflectiveQuadTo(12.8f, 6.05f)
                        lineTo(10.15f, 8.73f)
                        lineToRelative(5.13f, 5.13f)
                        close()
                        moveTo(8.63f, 19f)
                        quadToRelative(0.72f, 0f, 1.4f, -0.27f)
                        reflectiveQuadTo(11.2f, 17.95f)
                        lineToRelative(2.65f, -2.67f)
                        lineTo(8.73f, 10.15f)
                        lineTo(6.05f, 12.8f)
                        quadToRelative(-0.5f, 0.5f, -0.78f, 1.18f)
                        reflectiveQuadTo(5f, 15.38f)
                        quadToRelative(0f, 1.5f, 1.06f, 2.56f)
                        reflectiveQuadTo(8.63f, 19f)
                        close()
                    }
                }
                .build()
        return _pill!!
    }

private var _pill: ImageVector? = null