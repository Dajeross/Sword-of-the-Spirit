package com.example.game.engine

enum class CheatButton {
    UP,
    DOWN,
    LEFT,
    RIGHT,
    B,
    A
}

class CheatCodeDetector {
    private val history = ArrayDeque<CheatButton>(MAX_HISTORY)

    fun record(button: CheatButton): Boolean {
        if (history.size >= MAX_HISTORY) {
            history.removeFirst()
        }
        history.addLast(button)
        if (history.size == KONAMI_SEQUENCE.size && history.toList() == KONAMI_SEQUENCE) {
            history.clear()
            return true
        }
        return false
    }

    fun reset() {
        history.clear()
    }

    companion object {
        private const val MAX_HISTORY = 10
        val KONAMI_SEQUENCE = listOf(
            CheatButton.UP,
            CheatButton.UP,
            CheatButton.DOWN,
            CheatButton.DOWN,
            CheatButton.LEFT,
            CheatButton.RIGHT,
            CheatButton.LEFT,
            CheatButton.RIGHT,
            CheatButton.B,
            CheatButton.A
        )
    }
}
