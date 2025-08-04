package com.example.tictactoewatch

import kotlin.random.Random

object SnakeGameLogic {

    fun moveSnake(gameState: SnakeGameState): SnakeGameState {
        if (gameState.gameStatus != GameStatus.PLAYING) return gameState

        val head = gameState.snake.first()
        val newHead = when (gameState.direction) {
            Direction.UP -> Position(head.x, head.y - 1)
            Direction.DOWN -> Position(head.x, head.y + 1)
            Direction.LEFT -> Position(head.x - 1, head.y)
            Direction.RIGHT -> Position(head.x + 1, head.y)
        }

        // Verificar colisiones
        if (checkCollision(newHead, gameState)) {
            return gameState.copy(gameStatus = GameStatus.GAME_OVER)
        }

        val newSnake = mutableListOf(newHead)
        newSnake.addAll(gameState.snake)

        // Verificar si comió comida
        val ateFood = newHead == gameState.food
        if (ateFood) {
            // Crecer y generar nueva comida
            val newFood = generateFood(newSnake, gameState.gridWidth, gameState.gridHeight)
            return gameState.copy(
                snake = newSnake,
                food = newFood,
                score = gameState.score + 10
            )
        } else {
            // No crecer, quitar cola
            if (newSnake.isNotEmpty()) {
                newSnake.removeLast()
            }
            return gameState.copy(snake = newSnake)
        }
    }

    fun changeDirection(gameState: SnakeGameState, newDirection: Direction): SnakeGameState {
        if (gameState.gameStatus != GameStatus.PLAYING) return gameState

        // No permitir dirección opuesta
        val oppositeDirection = when (gameState.direction) {
            Direction.UP -> Direction.DOWN
            Direction.DOWN -> Direction.UP
            Direction.LEFT -> Direction.RIGHT
            Direction.RIGHT -> Direction.LEFT
        }

        return if (newDirection != oppositeDirection) {
            gameState.copy(direction = newDirection)
        } else {
            gameState
        }
    }

    private fun checkCollision(head: Position, gameState: SnakeGameState): Boolean {
        // Colisión con paredes
        if (head.x < 0 || head.x >= gameState.gridWidth ||
            head.y < 0 || head.y >= gameState.gridHeight) {
            return true
        }

        // Colisión con el cuerpo de la serpiente
        return gameState.snake.contains(head)
    }

    private fun generateFood(snake: List<Position>, gridWidth: Int, gridHeight: Int): Position {
        var newFood: Position
        do {
            newFood = Position(
                Random.nextInt(gridWidth),
                Random.nextInt(gridHeight)
            )
        } while (snake.contains(newFood))

        return newFood
    }
}