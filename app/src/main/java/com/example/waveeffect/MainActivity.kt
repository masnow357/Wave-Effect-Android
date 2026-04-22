package com.example.waveeffect

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.waveeffect.ui.theme.WaveEffectTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WaveEffectTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { _ ->
                    var stages = (-8..0).toList()


                    var stageIndex by remember {
                        mutableIntStateOf(0)
                    }

                    var previousStageIndex by remember {
                        mutableIntStateOf(stageIndex)
                    }

                    LaunchedEffect(Unit) {

                        while (true) {
                            delay(600)
                            previousStageIndex = stageIndex
                            stageIndex = (stageIndex + 1) % stages.size
                        }
                    }

                    val isReset =
                        previousStageIndex == stages.lastIndex &&
                                stageIndex == 0

                    val animationSpec: AnimationSpec<Float> =
                        if (isReset) snap()
                        else tween(600, easing = LinearEasing)

                    val progress by animateFloatAsState(
                        targetValue = stageIndex.toFloat(),
                        animationSpec = animationSpec,
                        label = "lineMorph"
                    )

                    val segment = progress.toInt()
                    val localT = progress - segment

                    Row(
                        modifier = Modifier.fillMaxSize().background(Color.Gray),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Canvas(modifier = Modifier.fillMaxWidth().height(100.dp)) {

                            val midleHeight = size.height/2

                            val base = size.width/6

                            val lines = stages.map {
                                line(base, size.height, midleHeight, it)
                            }

                            val currentLine =
                                if (segment >= lines.lastIndex) {
                                    lines.last()
                                } else {
                                    interpolateLine(
                                        lines[segment],
                                        lines[segment + 1],
                                        localT
                                    )
                                }

                            val linePath = Path().apply {

                                moveTo(
                                    currentLine.startX,
                                    currentLine.startY
                                )

                                currentLine.segments.forEach {

                                    quadraticTo(
                                        it.cx,
                                        it.cy,
                                        it.ex,
                                        it.ey
                                    )
                                }
                            }

                            drawPath(
                                path = linePath,
                                color = Color.White,
                                style = Stroke(
                                    width = 3.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }
                    }

                }
            }
        }
    }
}

@Preview
@Composable
fun mainPreview(){
    MainActivity()
}