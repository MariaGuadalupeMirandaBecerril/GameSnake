package com.example.tictactoewatch

enum class Direction {
    UP, DOWN, LEFT, RIGHT
}

enum class GameStatus {
    PLAYING, GAME_OVER, PAUSED
}

data class Position(
    val x: Int,
    val y: Int
)

data class SnakeGameState(
    val snake: List<Position> = listOf(Position(10, 10)), // serpiente inicial
    val direction: Direction = Direction.RIGHT,
    val food: Position = Position(15, 15),
    val score: Int = 0,
    val gameStatus: GameStatus = GameStatus.PLAYING,
    val gridWidth: Int = 20,
    val gridHeight: Int = 20
) {
    fun getGameSpeed(): Long {
        // Velocidad aumenta con la puntuación
        val baseSpeed = 300L // milisegundos
        val speedIncrease = (score / 50) * 20L // más rápido cada 50 puntos
        return (baseSpeed - speedIncrease).coerceAtLeast(100L) // mínimo 100ms
    }
}