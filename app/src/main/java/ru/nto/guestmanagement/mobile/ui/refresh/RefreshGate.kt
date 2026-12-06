package ru.nto.guestmanagement.mobile.ui.refresh


import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Защита от повторных обновлений: пока запущенное через [launch] обновление
 * выполняется, новый запуск игнорируется (возвращает `null`) и второй запрос
 * к серверу не создаётся. [cancel] прерывает текущее обновление (например,
 * при смене фильтра, когда результат предыдущего запроса уже не нужен).
 */
class RefreshGate {
    /** Текущее выполняющееся обновление; `null`, когда обновлений нет. */
    private var currentJob: Job? = null

    /** Запускает [block], если предыдущее обновление завершено; иначе возвращает `null`. */
    fun launch(scope: CoroutineScope, block: suspend () -> Unit): Job? {
        if (currentJob?.isActive == true) return null
        currentJob?.cancel()
        val job = scope.launch { block() }
        currentJob = job
        return job
    }

    /** Прерывает текущее обновление, если оно выполняется. */
    fun cancel() {
        currentJob?.cancel()
        currentJob = null
    }
}
