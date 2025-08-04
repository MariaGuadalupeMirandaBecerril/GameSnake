package com.example.tictactoewatch

import kotlinx.coroutines.*

class SnakeGameEngine {
    private var gameState = SnakeGameState()
    private var gameJob: Job? = null
    private val gameScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    // Callback para actualizar UI
    var onStateChanged: ((SnakeGameState) -> Unit)? = null

    fun getCurrentState(): SnakeGameState = gameState

    fun startGame() {
        gameState = SnakeGameState() // Resetear juego
        startGameLoop()
    }

    fun pauseGame() {
        if (gameState.gameStatus == GameStatus.PLAYING) {
            gameState = gameState.copy(gameStatus = GameStatus.PAUSED)
            stopGameLoop()
            notifyStateChanged()
        }
    }

    fun resumeGame() {
        if (gameState.gameStatus == GameStatus.PAUSED) {
            gameState = gameState.copy(gameStatus = GameStatus.PLAYING)
            startGameLoop()
        }
    }

    fun changeDirection(direction: Direction) {
        gameState = SnakeGameLogic.changeDirection(gameState, direction)
        notifyStateChanged()
    }

    private fun startGameLoop() {
        stopGameLoop()

        gameJob = gameScope.launch {
            while (gameState.gameStatus == GameStatus.PLAYING) {
                // Mover serpiente
                gameState = SnakeGameLogic.moveSnake(gameState)

                // Notificar cambios
                notifyStateChanged()

                // Esperar según la velocidad del juego
                delay(gameState.getGameSpeed())
            }
        }
    }

    private fun stopGameLoop() {
        gameJob?.cancel()
        gameJob = null
    }

    private fun notifyStateChanged() {
        onStateChanged?.invoke(gameState)
    }

    fun cleanup() {
        stopGameLoop()
        gameScope.cancel()
    }
}