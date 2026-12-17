package ru.urfu.coinpulse.presentation.common

import kotlin.coroutines.EmptyCoroutineContext
import kotlinx.coroutines.CancellationException
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.urfu.coinpulse.domain.error.AppException

class ErrorHandlingTest {

    @Test
    fun `handler forwards domain errors`() {
        var received: AppException? = null
        val handler = appExceptionHandler { received = it }

        handler.handleException(EmptyCoroutineContext, AppException.RateLimited())

        assertTrue(received is AppException.RateLimited)
    }

    @Test
    fun `handler wraps unknown errors`() {
        var received: AppException? = null
        val handler = appExceptionHandler { received = it }
        val cause = IllegalStateException("boom")

        handler.handleException(EmptyCoroutineContext, cause)

        assertTrue(received is AppException.Unknown)
        assertSame(cause, received?.cause)
    }

    @Test
    fun `handler ignores cancellation`() {
        var received: AppException? = null
        val handler = appExceptionHandler { received = it }

        handler.handleException(EmptyCoroutineContext, CancellationException("cancelled"))

        assertNull(received)
    }
}
