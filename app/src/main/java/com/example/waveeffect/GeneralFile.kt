package com.example.waveeffect

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

fun line(base: Float, h: Float, mid: Float, startX: Int) =
    LineDefinition(
        startX = base * startX,
        startY = mid,
        segments = (startX..startX+12 step 2).mapIndexed { index, value ->

            Quad(base * (value+1) , if (index%2 != 0) 0f else h, base * (value+2), mid)

        }
    )

fun lerp(a: Float, b: Float, t: Float): Float {
    return a + (b - a) * t
}

fun interpolateLine(
    from: LineDefinition,
    to: LineDefinition,
    t: Float
): LineDefinition {

    val segments = from.segments.zip(to.segments).map { (a, b) ->

        Quad(
            cx = lerp(a.cx, b.cx, t),
            cy = lerp(a.cy, b.cy, t),
            ex = lerp(a.ex, b.ex, t),
            ey = lerp(a.ey, b.ey, t)
        )
    }

    return LineDefinition(
        startX = lerp(from.startX, to.startX, t),
        startY = lerp(from.startY, to.startY, t),
        segments = segments
    )
}