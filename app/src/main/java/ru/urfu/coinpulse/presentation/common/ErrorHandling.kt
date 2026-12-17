package ru.urfu.coinpulse.presentation.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import ru.urfu.coinpulse.domain.error.AppException

/**
 * Reusable coroutine error boundary for ViewModel requests.
 *
 * Use cases/repositories throw domain errors instead of wrapping every result in
 * `Result`; [launchRequest] installs this handler so each request only supplies
 * how its UI state should react to the error.
 */
fun appExceptionHandler(onError: (AppException) -> Unit): CoroutineExceptionHandler =
    CoroutineExceptionHandler { _, throwable ->
        if (throwable is CancellationException) return@CoroutineExceptionHandler
        onError(
            when (throwable) {
                is AppException -> throwable
                else -> AppException.Unknown(throwable)
            },
        )
    }

/**
 * Launches a request in [ViewModel.viewModelScope] with the shared
 * [CoroutineExceptionHandler]. Expected failures skip the rest of [block] and
 * are delivered to [onError] as [AppException].
 */
fun ViewModel.launchRequest(
    onError: (AppException) -> Unit,
    block: suspend CoroutineScope.() -> Unit,
): Job = viewModelScope.launch(appExceptionHandler(onError), block = block)
