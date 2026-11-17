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
public val Cardiology: ImageVector
    get() {
        if (_cardiology != null) {
            return _cardiology!!
        }
        _cardiology =
            ImageVector.Builder(
                name = "cardiology",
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
                        moveTo(7.5f, 3f)
                        quadTo(8.8f, 3f, 9.98f, 3.55f)
                        reflectiveQuadTo(12f, 5.1f)
                        quadToRelative(0.85f, -1f, 2.03f, -1.55f)
                        reflectiveQuadTo(16.5f, 3f)
                        quadToRelative(2.35f, 0f, 3.93f, 1.57f)
                        reflectiveQuadTo(22f, 8.5f)
                        quadToRelative(0f, 0.13f, -0.01f, 0.25f)
                        reflectiveQuadTo(21.98f, 9f)
                        horizontalLineToRelative(-2f)
                        quadTo(20f, 8.88f, 20f, 8.75f)
                        reflectiveQuadTo(20f, 8.5f)
                        quadTo(20f, 7f, 19f, 6f)
                        reflectiveQuadTo(16.5f, 5f)
                        quadTo(15.33f, 5f, 14.33f, 5.66f)
                        reflectiveQuadTo(12.95f, 7.35f)
                        horizontalLineToRelative(-1.9f)
                        quadTo(10.68f, 6.32f, 9.68f, 5.66f)
                        reflectiveQuadTo(7.5f, 5f)
                        quadTo(6f, 5f, 5f, 6f)
                        reflectiveQuadTo(4f, 8.5f)
                        quadTo(4f, 8.63f, 4f, 8.75f)
                        reflectiveQuadTo(4.03f, 9f)
                        horizontalLineToRelative(-2f)
                        quadTo(2.03f, 8.88f, 2.01f, 8.75f)
                        reflectiveQuadTo(2f, 8.5f)
                        quadTo(2f, 6.15f, 3.58f, 4.57f)
                        reflectiveQuadTo(7.5f, 3f)
                        close()
                        moveTo(5.3f, 15f)
                        horizontalLineTo(8.1f)
                        quadToRelative(0.8f, 0.78f, 1.75f, 1.68f)
                        reflectiveQuadTo(12f, 18.65f)
                        quadToRelative(1.2f, -1.07f, 2.15f, -1.97f)
                        reflectiveQuadTo(15.9f, 15f)
                        horizontalLineToRelative(2.83f)
                        quadToRelative(-0.95f, 1.05f, -2.25f, 2.27f)
                        reflectiveQuadToRelative(-3.03f, 2.78f)
                        lineTo(12f, 21.35f)
                        lineToRelative(-1.45f, -1.3f)
                        quadTo(8.83f, 18.5f, 7.54f, 17.27f)
                        reflectiveQuadTo(5.3f, 15f)
                        close()
                        moveToRelative(5.75f, 1f)
                        quadToRelative(0.32f, 0f, 0.56f, -0.19f)
                        reflectiveQuadToRelative(0.34f, -0.49f)
                        lineTo(13.3f, 11.25f)
                        lineToRelative(0.88f, 1.3f)
                        quadToRelative(0.13f, 0.2f, 0.35f, 0.33f)
                        reflectiveQuadTo(15f, 13f)
                        horizontalLineToRelative(8f)
                        verticalLineTo(11f)
                        horizontalLineTo(15.58f)
                        lineTo(13.85f, 8.45f)
                        quadTo(13.7f, 8.23f, 13.46f, 8.11f)
                        reflectiveQuadTo(12.95f, 8f)
                        quadTo(12.63f, 8f, 12.39f, 8.19f)
                        reflectiveQuadTo(12.05f, 8.67f)
                        lineTo(10.7f, 12.73f)
                        lineTo(9.85f, 11.45f)
                        quadTo(9.73f, 11.25f, 9.5f, 11.13f)
                        quadTo(9.28f, 11f, 9.03f, 11f)
                        horizontalLineTo(1f)
                        verticalLineToRelative(2f)
                        horizontalLineTo(8.43f)
                        lineToRelative(1.72f, 2.55f)
                        quadToRelative(0.15f, 0.23f, 0.39f, 0.34f)
                        reflectiveQuadTo(11.05f, 16f)
                        close()
                        moveTo(12f, 11.83f)
                        close()
                    }
                }
                .build()
        return _cardiology!!
    }

private var _cardiology: ImageVector? = null