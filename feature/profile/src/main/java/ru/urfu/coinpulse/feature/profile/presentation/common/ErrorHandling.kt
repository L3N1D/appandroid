package ru.urfu.coinpulse.feature.profile.presentation.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import ru.urfu.coinpulse.feature.profile.domain.error.AppException

/**
 * Reusable coroutine error boundary for Profile requests.
 *
 * Repositories throw [AppException] instead of returning `Result`, and each
 * ViewModel request only describes how to update its UI state on failure.
 */
fun profileExceptionHandler(onError: (AppException) -> Unit): CoroutineExceptionHandler =
    CoroutineExceptionHandler { _, throwable ->
        if (throwable is CancellationException) return@CoroutineExceptionHandler
        onError(
            when (throwable) {
                is AppException -> throwable
                else -> AppException.Unknown(throwable)
            },
        )
    }

fun ViewModel.launchProfileRequest(
    onError: (AppException) -> Unit,
    block: suspend CoroutineScope.() -> Unit,
): Job = viewModelScope.launch(profileExceptionHandler(onError), block = block)
