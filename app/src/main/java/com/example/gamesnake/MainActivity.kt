package com.example.tictactoewatch

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.*
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import kotlin.math.abs

class MainActivity : ComponentActivity() {
    private lateinit var gameEngine: SnakeGameEngine

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        gameEngine = SnakeGameEngine()

        setContent {
            SnakeWearApp(gameEngine)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        gameEngine.cleanup()
    }
}

@Composable
fun SnakeWearApp(gameEngine: SnakeGameEngine) {
    var gameState by remember { mutableStateOf(gameEngine.getCurrentState()) }

    // Actualizar UI cuando cambie el estado del juego
    LaunchedEffect(gameEngine) {
        gameEngine.onStateChanged = { newState ->
            gameState = newState
        }
        gameEngine.startGame() // Iniciar el juego automáticamente
    }

    // Colores del tema
    val backgroundColor = Color(0xFF0D1B2A) // Azul oscuro profundo

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        backgroundColor,
                        Color(0xFF1B263B)
                    )
                )
            )
    ) {
        when (gameState.gameStatus) {
            GameStatus.PLAYING -> {
                GameScreen(
                    gameState = gameState,
                    onDirectionChange = { direction -> gameEngine.changeDirection(direction) },
                    onPause = { gameEngine.pauseGame() }
                )
            }
            GameStatus.PAUSED -> {
                PauseScreen(
                    score = gameState.score,
                    onResume = { gameEngine.resumeGame() },
                    onRestart = { gameEngine.startGame() }
                )
            }
            GameStatus.GAME_OVER -> {
                GameOverScreen(
                    score = gameState.score,
                    onRestart = { gameEngine.startGame() }
                )
            }
        }
    }
}

@Composable
fun GameScreen(
    gameState: SnakeGameState,
    onDirectionChange: (Direction) -> Unit,
    onPause: () -> Unit
) {
    // Animación para el pulso de la comida
    val infiniteTransition = rememberInfiniteTransition(label = "infiniteTransition")
    val foodPulse by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "foodPulse"
    )

    // Animación para el brillo de la serpiente
    val snakeGlow by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "snakeGlow"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Score y botón pausa en la parte superior
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF1B263B).copy(alpha = 0.9f), RoundedCornerShape(12.dp))
                .padding(horizontal = 6.dp, vertical = 3.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "🐍 ${gameState.score}",
                color = Color(0xFF00F5FF),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )

            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFFD700))
                    .clickable { onPause() },
                contentAlignment = Alignment.Center
            ) {
                Text("⏸", fontSize = 8.sp, color = Color(0xFF1B263B), fontWeight = FontWeight.Bold)
            }
        }

        // Área de juego MÁS PEQUEÑA
        Box(
            modifier = Modifier
                .size(90.dp) // Reducido de 110dp a 90dp
                .clip(RoundedCornerShape(6.dp))
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectDragGestures { _, dragAmount ->
                            val deltaX = dragAmount.x
                            val deltaY = dragAmount.y

                            if (abs(deltaX) > abs(deltaY)) {
                                if (deltaX > 20) {
                                    onDirectionChange(Direction.RIGHT)
                                } else if (deltaX < -20) {
                                    onDirectionChange(Direction.LEFT)
                                }
                            } else {
                                if (deltaY > 20) {
                                    onDirectionChange(Direction.DOWN)
                                } else if (deltaY < -20) {
                                    onDirectionChange(Direction.UP)
                                }
                            }
                        }
                    }
            ) {
                drawEnhancedGameElements(
                    gameState = gameState,
                    foodPulse = foodPulse,
                    snakeGlow = snakeGlow
                )
            }
        }

        // Controles direccionales MÁS COMPACTOS
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            // Botón UP
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color(0xFF00F5FF))
                    .clickable { onDirectionChange(Direction.UP) },
                contentAlignment = Alignment.Center
            ) {
                Text("↑", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
            }

            // Botones LEFT y RIGHT
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xFF00F5FF))
                        .clickable { onDirectionChange(Direction.LEFT) },
                    contentAlignment = Alignment.Center
                ) {
                    Text("←", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }

                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xFF00F5FF))
                        .clickable { onDirectionChange(Direction.RIGHT) },
                    contentAlignment = Alignment.Center
                ) {
                    Text("→", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            // Botón DOWN
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color(0xFF00F5FF))
                    .clickable { onDirectionChange(Direction.DOWN) },
                contentAlignment = Alignment.Center
            ) {
                Text("↓", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ScoreHeader(
    score: Int,
    onPause: () -> Unit
) {
    // Animación para el contador de puntos
    val scoreScale by animateFloatAsState(
        targetValue = if (score > 0) 1.1f else 1.0f,
        animationSpec = spring(dampingRatio = 0.6f), label = "scoreScale"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFF1B263B),
                        Color(0xFF0D1B2A)
                    )
                )
            )
            .padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "🐍 $score",
            color = Color(0xFF00F5FF),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.scale(scoreScale)
        )

        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(Color(0xFFFFD700))
                .clickable { onPause() },
            contentAlignment = Alignment.Center
        ) {
            Text(
                "⏸",
                fontSize = 10.sp,
                color = Color(0xFF1B263B)
            )
        }
    }
}

fun DrawScope.drawEnhancedGameElements(
    gameState: SnakeGameState,
    foodPulse: Float,
    snakeGlow: Float
) {
    val canvasWidth = size.width
    val canvasHeight = size.height
    val cellWidth = canvasWidth / gameState.gridWidth
    val cellHeight = canvasHeight / gameState.gridHeight

    // Fondo con patrón sutil
    drawGameBackground(cellWidth, cellHeight, gameState.gridWidth, gameState.gridHeight)

    // Dibujar serpiente con efectos
    drawEnhancedSnake(gameState.snake, cellWidth, cellHeight, snakeGlow)

    // Dibujar comida con animación
    drawEnhancedFood(gameState.food, cellWidth, cellHeight, foodPulse)
}

fun DrawScope.drawGameBackground(
    cellWidth: Float,
    cellHeight: Float,
    gridWidth: Int,
    gridHeight: Int
) {
    // Patrón de cuadrícula con efecto de neón
    for (i in 0..gridWidth) {
        val x = i * cellWidth
        drawLine(
            color = Color(0xFF00F5FF).copy(alpha = 0.1f),
            start = Offset(x, 0f),
            end = Offset(x, size.height),
            strokeWidth = 1.dp.toPx()
        )
    }
    for (i in 0..gridHeight) {
        val y = i * cellHeight
        drawLine(
            color = Color(0xFF00F5FF).copy(alpha = 0.1f),
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1.dp.toPx()
        )
    }
}

fun DrawScope.drawEnhancedSnake(
    snake: List<Position>,
    cellWidth: Float,
    cellHeight: Float,
    glowIntensity: Float
) {
    snake.forEachIndexed { index, segment ->
        val x = segment.x * cellWidth
        val y = segment.y * cellHeight

        when (index) {
            0 -> {
                // Cabeza de la serpiente con efectos especiales
                drawSnakeHead(x, y, cellWidth, cellHeight, glowIntensity)
            }
            else -> {
                // Cuerpo de la serpiente con gradiente
                drawSnakeBody(x, y, cellWidth, cellHeight, index, snake.size, glowIntensity)
            }
        }
    }
}

fun DrawScope.drawSnakeHead(
    x: Float,
    y: Float,
    cellWidth: Float,
    cellHeight: Float,
    glowIntensity: Float
) {
    val center = Offset(x + cellWidth / 2, y + cellHeight / 2)
    val radius = (cellWidth / 2) - 2.dp.toPx()

    // Efecto de brillo exterior
    drawCircle(
        color = Color(0xFF00FF88).copy(alpha = 0.4f * glowIntensity),
        radius = radius * 1.3f,
        center = center
    )

    // Cabeza principal
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFF00FF88),
                Color(0xFF00AA55)
            ),
            center = center
        ),
        radius = radius,
        center = center
    )

    // Borde brillante
    drawCircle(
        color = Color(0xFF00FFAA),
        radius = radius,
        center = center,
        style = Stroke(width = 2.dp.toPx())
    )

    // Ojos
    val eyeRadius = 2.dp.toPx()
    drawCircle(
        color = Color.White,
        radius = eyeRadius,
        center = Offset(center.x - radius/3, center.y - radius/3)
    )
    drawCircle(
        color = Color.White,
        radius = eyeRadius,
        center = Offset(center.x + radius/3, center.y - radius/3)
    )
}

fun DrawScope.drawSnakeBody(
    x: Float,
    y: Float,
    cellWidth: Float,
    cellHeight: Float,
    index: Int,
    totalLength: Int,
    glowIntensity: Float
) {
    val alpha = 1.0f - (index.toFloat() / totalLength * 0.3f) // Desvanecimiento gradual
    val size = (cellWidth - 1.dp.toPx()) * (1.0f - index.toFloat() / totalLength * 0.2f)

    // Efecto de brillo
    drawRect(
        color = Color(0xFF00AA55).copy(alpha = 0.3f * glowIntensity * alpha),
        topLeft = Offset(x - 1.dp.toPx(), y - 1.dp.toPx()),
        size = Size(cellWidth + 2.dp.toPx(), cellHeight + 2.dp.toPx())
    )

    // Cuerpo con gradiente
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF00CC66).copy(alpha = alpha),
                Color(0xFF008844).copy(alpha = alpha)
            )
        ),
        topLeft = Offset(
            x + (cellWidth - size) / 2,
            y + (cellHeight - size) / 2
        ),
        size = Size(size, size)
    )
}

fun DrawScope.drawEnhancedFood(
    food: Position,
    cellWidth: Float,
    cellHeight: Float,
    pulseScale: Float
) {
    val center = Offset(
        food.x * cellWidth + cellWidth / 2,
        food.y * cellHeight + cellHeight / 2
    )
    val baseRadius = (cellWidth / 2) - 2.dp.toPx()
    val animatedRadius = baseRadius * pulseScale

    // Efecto de pulso exterior
    drawCircle(
        color = Color(0xFFFF6B6B).copy(alpha = 0.4f),
        radius = animatedRadius * 1.5f,
        center = center
    )

    // Comida principal
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFF4757),
                Color(0xFFFF3838)
            ),
            center = center
        ),
        radius = animatedRadius,
        center = center
    )

    // Brillo interior
    drawCircle(
        color = Color.White.copy(alpha = 0.6f),
        radius = animatedRadius * 0.3f,
        center = Offset(center.x - animatedRadius * 0.3f, center.y - animatedRadius * 0.3f)
    )

    // Borde brillante
    drawCircle(
        color = Color(0xFFFFFFFF),
        radius = animatedRadius,
        center = center,
        style = Stroke(width = 1.dp.toPx())
    )
}

@Composable
fun EnhancedDirectionalControls(
    onDirectionChange: (Direction) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        // Botón UP
        ControlButton(
            onClick = { onDirectionChange(Direction.UP) },
            text = "↑",
            color = Color(0xFF00F5FF)
        )

        // Botones LEFT y RIGHT
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ControlButton(
                onClick = { onDirectionChange(Direction.LEFT) },
                text = "←",
                color = Color(0xFF00F5FF)
            )

            ControlButton(
                onClick = { onDirectionChange(Direction.RIGHT) },
                text = "→",
                color = Color(0xFF00F5FF)
            )
        }

        // Botón DOWN
        ControlButton(
            onClick = { onDirectionChange(Direction.DOWN) },
            text = "↓",
            color = Color(0xFF00F5FF)
        )
    }
}

@Composable
fun ControlButton(
    onClick: () -> Unit,
    text: String,
    color: Color
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.9f else 1.0f,
        animationSpec = spring(dampingRatio = 0.6f), label = "buttonScale"
    )

    Box(
        modifier = Modifier
            .size(30.dp) // Botones más pequeños pero visibles
            .scale(scale)
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.8f))
            .clickable {
                isPressed = true
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            fontSize = 14.sp,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
    }

    LaunchedEffect(isPressed) {
        if (isPressed) {
            kotlinx.coroutines.delay(100)
            isPressed = false
        }
    }
}

@Composable
fun PauseScreen(
    score: Int,
    onResume: () -> Unit,
    onRestart: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "⏸️ PAUSA",
            color = Color(0xFF00F5FF),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "🐍 Puntos: $score",
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(24.dp))

        EnhancedButton(
            onClick = onResume,
            text = "▶️ Continuar",
            color = Color(0xFF00FF88)
        )

        Spacer(modifier = Modifier.height(12.dp))

        EnhancedButton(
            onClick = onRestart,
            text = "🔄 Reiniciar",
            color = Color(0xFF00F5FF)
        )
    }
}

@Composable
fun GameOverScreen(
    score: Int,
    onRestart: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "💀 GAME OVER",
            color = Color(0xFFFF4757),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "🐍",
            fontSize = 40.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Puntuación Final",
            color = Color.White,
            fontSize = 14.sp
        )

        Text(
            text = "🏆 $score puntos",
            color = Color(0xFFFFD700),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(24.dp))

        EnhancedButton(
            onClick = onRestart,
            text = "🎮 Jugar de Nuevo",
            color = Color(0xFF00F5FF)
        )
    }
}

@Composable
fun EnhancedButton(
    onClick: () -> Unit,
    text: String,
    color: Color
) {
    Box(
        modifier = Modifier
            .size(140.dp, 40.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(color)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}