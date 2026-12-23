package com.smartdoctor.pro.system

data class HealthInputs(
    val freeStoragePercent: Int,
    val hasNetwork: Boolean,
    val scanErrorCount: Int
)

data class HealthScore(
    val score: Int,
    val status: String,
    val recommendations: List<String>
)

object HealthScorer {
    fun calculate(input: HealthInputs): HealthScore {
        var deductions = 0
        val tips = mutableListOf<String>()

        if (input.freeStoragePercent < 5) {
            deductions += 40
            tips += "Почти не осталось свободного места. Проверьте крупные файлы и приложения."
        } else if (input.freeStoragePercent < 15) {
            deductions += 20
            tips += "Свободного места мало. Освободите ненужное пространство."
        } else if (input.freeStoragePercent < 25) {
            deductions += 10
            tips += "Следите за свободным местом в хранилище."
        }

        if (!input.hasNetwork) {
            deductions += 20
            tips += "Не удалось подтвердить доступ к сети. Проверьте подключение."
        }
        if (input.scanErrorCount > 0) {
            deductions += 10
            tips += "Часть выбранной папки недоступна для проверки."
        }

        val score = (100 - deductions.coerceAtMost(90)).coerceIn(10, 100)
        val status = when {
            score >= 85 -> "Отличное состояние"
            score >= 65 -> "Хорошее состояние"
            score >= 40 -> "Требует внимания"
            else -> "Нужна проверка"
        }
        if (tips.isEmpty()) tips += "Критичных проблем по выполненным проверкам не обнаружено."
        return HealthScore(score, status, tips)
    }
}
