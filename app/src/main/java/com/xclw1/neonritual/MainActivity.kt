package com.xclw1.neonritual

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.max

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    NeonRitualApp()
                }
            }
        }
    }
}

@Composable
fun NeonRitualApp() {
    var started by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    var ritualEnergy by remember { mutableFloatStateOf(50f) }

    if (!started) {
        StartScreen(onStart = {
            started = true
            score = 0
            ritualEnergy = 50f
        })
    } else {
        GameScreen(
            score = score,
            ritualEnergy = ritualEnergy,
            onTapRune = {
                score += 10
                ritualEnergy = (ritualEnergy + 8f).coerceAtMost(100f)
            },
            onDrain = {
                ritualEnergy = max(0f, ritualEnergy - 3.2f)
            },
            onReset = { started = false }
        )
    }
}

@Composable
private fun StartScreen(onStart: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF05010F))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("NEON RITUAL", color = Color(0xFF8CF6FF), fontSize = 36.sp, fontWeight = FontWeight.Black)
        Text(
            "Tap the rune to gather energy before it drains.",
            color = Color(0xFFB7B3FF),
            modifier = Modifier.padding(top = 12.dp, bottom = 24.dp)
        )
        Button(onClick = onStart) {
            Text("Begin")
        }
    }
}

@Composable
private fun GameScreen(
    score: Int,
    ritualEnergy: Float,
    onTapRune: () -> Unit,
    onDrain: () -> Unit,
    onReset: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "pulse")
    val pulse by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    val gameOver = ritualEnergy <= 0f
    if (!gameOver) onDrain()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF09031A))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Score: $score", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            RitualBar(ritualEnergy)
        }

        Box(
            modifier = Modifier
                .size(180.dp)
                .clip(CircleShape)
                .alpha(pulse)
                .background(if (gameOver) Color.Gray else Color(0xFF19E3FF))
                .clickable(enabled = !gameOver) { onTapRune() },
            contentAlignment = Alignment.Center
        ) {
            Text(if (gameOver) "VOID" else "TAP", color = Color.Black, fontWeight = FontWeight.ExtraBold)
        }

        if (gameOver) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Ritual collapsed", color = Color(0xFFFF7EDB), fontSize = 20.sp)
                Button(onClick = onReset, modifier = Modifier.padding(top = 10.dp)) {
                    Text("Return")
                }
            }
        } else {
            Text("Hold the glow. One miss and energy fades.", color = Color(0xFFAAA4FF))
        }
    }
}

@Composable
private fun RitualBar(value: Float) {
    val clamped = value.coerceIn(0f, 100f)
    Column(modifier = Modifier.padding(top = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            modifier = Modifier
                .width(220.dp)
                .height(16.dp)
                .clip(CircleShape)
                .background(Color(0xFF2A2242))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped / 100f)
                    .height(16.dp)
                    .background(Color(0xFF30FFB2))
            )
        }
        Text("Energy ${clamped.toInt()}%", color = Color(0xFFD7FFF1), modifier = Modifier.padding(top = 6.dp))
    }
}
