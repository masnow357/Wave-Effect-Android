package com.example.waveeffect

data class Quad(
    val cx: Float,
    val cy: Float,
    val ex: Float,
    val ey: Float
)

data class LineDefinition(
    val startX: Float,
    val startY: Float,
    val segments: List<Quad>
)
