package com.steadyinthestorm.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp

private val Night = Color(0xFF161A20)
private val Elevated = Color(0xFF1F252E)
private val Subtle = Color(0xFF262E3A)
private val Slate = Color(0xFF3B4F63)
private val Cream = Color(0xFFF2EAE0)
private val Terracotta = Color(0xFFC46D53)

private fun DrawScope.fillPath(path: Path, color: Color, alpha: Float = 1f) {
    drawPath(path, color.copy(alpha = alpha), style = androidx.compose.ui.graphics.drawscope.Fill)
}

private fun DrawScope.strokePath(
    path: Path,
    color: Color,
    width: Float,
    alpha: Float = 1f,
    cap: StrokeCap = StrokeCap.Round
) {
    drawPath(
        path = path,
        color = color.copy(alpha = alpha),
        style = Stroke(width = width, cap = cap, join = StrokeJoin.Round)
    )
}

private fun DrawScope.line(x1: Float, y1: Float, x2: Float, y2: Float, color: Color, width: Float, alpha: Float = 1f) {
    drawLine(color.copy(alpha = alpha), Offset(x1, y1), Offset(x2, y2), strokeWidth = width, cap = StrokeCap.Round)
}

@Composable
fun LighthouseIllustration(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(320f / 260f)
            .clip(RoundedCornerShape(12.dp))
            .background(Night)
    ) {
        scale(size.width / 320f, size.height / 260f, pivot = Offset.Zero) {
            drawRect(Night)
            // Twilight glow
            drawCircle(Slate.copy(alpha = 0.22f), radius = 70f, center = Offset(215f, 74f))
            drawCircle(Cream.copy(alpha = 0.12f), radius = 36f, center = Offset(215f, 74f))

            // Lighthouse beams
            fillPath(Path().apply {
                moveTo(215f, 66f); lineTo(40f, 25f); lineTo(40f, 95f); close()
            }, Cream, 0.09f)
            fillPath(Path().apply {
                moveTo(215f, 66f); lineTo(320f, 42f); lineTo(320f, 88f); close()
            }, Cream, 0.07f)

            // Clouds
            strokePath(Path().apply {
                moveTo(20f, 55f)
                cubicTo(55f, 40f, 95f, 40f, 110f, 54f)
                cubicTo(140f, 47f, 160f, 46f, 180f, 50f)
            }, Slate, 2f, 0.5f)
            strokePath(Path().apply {
                moveTo(245f, 40f)
                cubicTo(270f, 30f, 292f, 35f, 315f, 44f)
            }, Slate, 2f, 0.4f)

            // Rocky cliff
            val cliff = Path().apply {
                moveTo(155f, 220f); lineTo(182f, 168f); lineTo(232f, 165f)
                lineTo(275f, 182f); lineTo(320f, 205f); lineTo(320f, 260f)
                lineTo(140f, 260f); close()
            }
            fillPath(cliff, Elevated)
            strokePath(cliff, Slate, 1.5f)
            fillPath(Path().apply {
                moveTo(182f, 168f); lineTo(210f, 175f); lineTo(198f, 215f); lineTo(155f, 220f); close()
            }, Subtle)

            // Lighthouse tower
            fillPath(Path().apply {
                moveTo(200f, 168f); lineTo(206f, 82f); lineTo(224f, 82f); lineTo(230f, 168f); close()
            }, Cream)
            fillPath(Path().apply {
                moveTo(204f, 112f); lineTo(226f, 112f); lineTo(227f, 130f); lineTo(203f, 130f); close()
            }, Terracotta)
            fillPath(Path().apply {
                moveTo(201f, 150f); lineTo(229f, 150f); lineTo(230f, 168f); lineTo(200f, 168f); close()
            }, Terracotta)

            // Lantern room
            drawRoundRect(
                color = Subtle,
                topLeft = Offset(204f, 66f),
                size = Size(22f, 16f),
                cornerRadius = CornerRadius(2f, 2f)
            )
            drawRoundRect(
                color = Slate,
                topLeft = Offset(204f, 66f),
                size = Size(22f, 16f),
                cornerRadius = CornerRadius(2f, 2f),
                style = Stroke(width = 1.5f)
            )
            drawRect(Cream, topLeft = Offset(208f, 69f), size = Size(14f, 10f))
            fillPath(Path().apply {
                moveTo(202f, 66f); lineTo(215f, 52f); lineTo(228f, 66f); close()
            }, Terracotta)
            line(215f, 46f, 215f, 52f, Cream, 2f)

            // Crashing ocean waves
            fillPath(Path().apply {
                moveTo(0f, 198f)
                quadraticBezierTo(45f, 178f, 90f, 198f)
                quadraticBezierTo(135f, 218f, 180f, 194f)
                quadraticBezierTo(210f, 185f, 245f, 205f)
                quadraticBezierTo(282f, 225f, 320f, 200f)
                lineTo(320f, 260f); lineTo(0f, 260f); close()
            }, Elevated)
            strokePath(Path().apply {
                moveTo(0f, 214f)
                quadraticBezierTo(55f, 194f, 115f, 214f)
                quadraticBezierTo(170f, 234f, 225f, 210f)
                quadraticBezierTo(270f, 202f, 320f, 220f)
            }, Slate, 3f)
            strokePath(Path().apply {
                moveTo(0f, 232f)
                quadraticBezierTo(60f, 216f, 125f, 232f)
                quadraticBezierTo(188f, 248f, 250f, 228f)
                quadraticBezierTo(286f, 220f, 320f, 238f)
            }, Cream, 1.5f, 0.35f)
            strokePath(Path().apply {
                moveTo(138f, 196f)
                quadraticBezierTo(155f, 172f, 175f, 186f)
            }, Cream, 2f, 0.7f)
        }
    }
}

@Composable
fun ArchwayIllustration(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(300f / 180f)
            .clip(RoundedCornerShape(12.dp))
            .background(Night)
    ) {
        scale(size.width / 300f, size.height / 180f, pivot = Offset.Zero) {
            drawRect(Night)

            // Wind lines on the left
            strokePath(Path().apply {
                moveTo(10f, 35f)
                cubicTo(45f, 18f, 70f, 52f, 95f, 45f)
                cubicTo(112f, 40f, 126f, 26f, 140f, 30f)
            }, Slate, 2.5f)
            strokePath(Path().apply {
                moveTo(5f, 70f)
                cubicTo(42f, 53f, 65f, 86f, 88f, 78f)
                cubicTo(103f, 73f, 112f, 58f, 122f, 62f)
            }, Terracotta, 2f, 0.85f)
            strokePath(Path().apply {
                moveTo(15f, 110f)
                cubicTo(50f, 93f, 70f, 124f, 92f, 115f)
                cubicTo(104f, 110f, 112f, 96f, 120f, 100f)
            }, Slate, 2f)
            strokePath(Path().apply {
                moveTo(25f, 145f)
                cubicTo(55f, 128f, 78f, 156f, 98f, 148f)
            }, Cream, 1.5f, 0.35f)

            // Stone archway block
            drawRoundRect(
                color = Elevated,
                topLeft = Offset(122f, 50f),
                size = Size(126f, 120f),
                cornerRadius = CornerRadius(2f, 2f)
            )
            val outer = Path().apply {
                moveTo(122f, 170f); lineTo(122f, 50f); lineTo(248f, 50f); lineTo(248f, 170f)
                lineTo(218f, 170f); lineTo(218f, 95f)
                cubicTo(218f, 70f, 196f, 58f, 185f, 58f)
                cubicTo(174f, 58f, 152f, 70f, 152f, 95f)
                lineTo(152f, 170f); close()
            }
            fillPath(outer, Elevated)
            strokePath(outer, Slate, 2f)

            // Calm warm opening
            val opening = Path().apply {
                moveTo(152f, 170f); lineTo(152f, 95f)
                cubicTo(152f, 70f, 174f, 58f, 185f, 58f)
                cubicTo(196f, 58f, 218f, 70f, 218f, 95f)
                lineTo(218f, 170f); close()
            }
            fillPath(opening, Cream, 0.1f)

            // Stone lines
            listOf(80f, 115f, 145f).forEach { y ->
                line(122f, y, 152f, y, Slate, 1.2f, 0.9f)
                line(218f, y, 248f, y, Slate, 1.2f, 0.9f)
            }

            // Serene figure inside the arch
            drawCircle(Cream, radius = 8f, center = Offset(185f, 108f))
            fillPath(Path().apply {
                moveTo(173f, 168f); lineTo(176f, 122f)
                quadraticBezierTo(185f, 117f, 194f, 122f)
                lineTo(197f, 168f); close()
            }, Cream)
        }
    }
}

@Composable
fun HourglassIllustration(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(300f / 180f)
            .clip(RoundedCornerShape(12.dp))
            .background(Night)
    ) {
        scale(size.width / 300f, size.height / 180f, pivot = Offset.Zero) {
            drawRect(Night)

            // Parting storm clouds
            fillPath(Path().apply {
                moveTo(0f, 40f)
                quadraticBezierTo(45f, 24f, 85f, 45f)
                quadraticBezierTo(112f, 34f, 130f, 50f)
                lineTo(0f, 55f); close()
            }, Elevated)
            fillPath(Path().apply {
                moveTo(300f, 35f)
                quadraticBezierTo(255f, 18f, 215f, 42f)
                quadraticBezierTo(185f, 32f, 170f, 48f)
                lineTo(300f, 52f); close()
            }, Elevated)

            // Sunbreak
            drawCircle(Cream.copy(alpha = 0.14f), radius = 24f, center = Offset(150f, 48f))

            // Stone pedestal
            val pedestal = Path().apply {
                moveTo(95f, 148f); lineTo(205f, 148f); lineTo(215f, 180f); lineTo(85f, 180f); close()
            }
            fillPath(pedestal, Elevated)
            strokePath(pedestal, Slate, 1.5f)

            // Brass frame
            drawRoundRect(Terracotta, Offset(118f, 64f), Size(64f, 6f), CornerRadius(2f, 2f))
            drawRoundRect(Terracotta, Offset(118f, 142f), Size(64f, 6f), CornerRadius(2f, 2f))
            line(124f, 70f, 124f, 142f, Terracotta, 2.5f, 1f)
            line(176f, 70f, 176f, 142f, Terracotta, 2.5f, 1f)

            // Glass bulbs
            val upperBulb = Path().apply {
                moveTo(130f, 70f)
                quadraticBezierTo(130f, 98f, 150f, 106f)
                quadraticBezierTo(170f, 98f, 170f, 70f); close()
            }
            val lowerBulb = Path().apply {
                moveTo(130f, 142f)
                quadraticBezierTo(130f, 114f, 150f, 106f)
                quadraticBezierTo(170f, 114f, 170f, 142f); close()
            }
            fillPath(upperBulb, Slate, 0.35f)
            strokePath(upperBulb, Cream, 1.2f)
            fillPath(lowerBulb, Slate, 0.35f)
            strokePath(lowerBulb, Cream, 1.2f)

            // Sand
            fillPath(Path().apply {
                moveTo(136f, 86f)
                quadraticBezierTo(150f, 92f, 164f, 86f)
                quadraticBezierTo(160f, 100f, 150f, 105f)
                quadraticBezierTo(140f, 100f, 136f, 86f); close()
            }, Cream, 0.85f)
            var dashY = 108f
            while (dashY < 132f) {
                line(150f, dashY, 150f, dashY + 4f, Cream, 1.2f, 0.8f)
                dashY += 7f
            }
            fillPath(Path().apply {
                moveTo(134f, 141f)
                quadraticBezierTo(150f, 124f, 166f, 141f); close()
            }, Cream, 0.9f)
        }
    }
}

@Composable
fun LakeCompassIllustration(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(300f / 180f)
            .clip(RoundedCornerShape(12.dp))
            .background(Night)
    ) {
        scale(size.width / 300f, size.height / 180f, pivot = Offset.Zero) {
            drawRect(Night)

            // Minimal compass rose
            val compassCenter = Offset(205f, 52f)
            drawCircle(Cream.copy(alpha = 0.55f), radius = 24f, center = compassCenter, style = Stroke(1f))
            strokePath(Path().apply {
                moveTo(205f, 22f); lineTo(209f, 48f); lineTo(235f, 52f); lineTo(209f, 56f)
                lineTo(205f, 82f); lineTo(201f, 56f); lineTo(175f, 52f); lineTo(201f, 48f); close()
            }, Cream, 1.2f, 0.85f)
            drawCircle(Terracotta, radius = 3f, center = compassCenter)

            // Distant hills
            fillPath(Path().apply {
                moveTo(0f, 112f)
                quadraticBezierTo(55f, 96f, 125f, 110f)
                quadraticBezierTo(185f, 122f, 245f, 104f)
                lineTo(300f, 112f); lineTo(300f, 120f); lineTo(0f, 120f); close()
            }, Elevated)

            // Still lake
            drawRect(Subtle, topLeft = Offset(0f, 118f), size = Size(300f, 62f))
            line(175f, 132f, 235f, 132f, Cream, 1f, 0.25f)
            line(188f, 142f, 222f, 142f, Cream, 1f, 0.18f)

            // Rock and seated figure
            val rock = Path().apply {
                moveTo(18f, 180f); lineTo(38f, 140f); lineTo(120f, 144f); lineTo(145f, 180f); close()
            }
            fillPath(rock, Night)
            strokePath(rock, Slate, 1.5f)
            drawCircle(Cream, radius = 9f, center = Offset(76f, 108f))
            fillPath(Path().apply {
                moveTo(62f, 142f)
                quadraticBezierTo(64f, 120f, 76f, 119f)
                quadraticBezierTo(88f, 120f, 92f, 142f); close()
            }, Terracotta)
            fillPath(Path().apply {
                moveTo(55f, 144f)
                quadraticBezierTo(78f, 136f, 102f, 144f); close()
            }, Elevated)
        }
    }
}
