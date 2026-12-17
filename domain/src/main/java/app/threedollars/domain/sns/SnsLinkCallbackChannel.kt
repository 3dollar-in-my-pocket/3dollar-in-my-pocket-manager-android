package app.threedollars.domain.sns

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SnsLinkCallbackChannel @Inject constructor() {
    private val pendingCallback = MutableStateFlow<ReceivedCallback?>(null)
    private val attachedScreens = AtomicInteger(0)

    val pending: StateFlow<ReceivedCallback?> = pendingCallback.asStateFlow()

    val hasAttachedScreen: Boolean
        get() = attachedScreens.get() > 0

    fun publish(callback: SnsLinkCallback, receivedAtMillis: Long = System.currentTimeMillis()) {
        pendingCallback.value = ReceivedCallback(callback = callback, receivedAtMillis = receivedAtMillis)
    }

    fun take(nowMillis: Long = System.currentTimeMillis()): SnsLinkCallback? {
        val received = pendingCallback.getAndUpdate { null } ?: return null
        return received.callback.takeIf { nowMillis - received.receivedAtMillis <= STATE_VALID_MILLIS }
    }

    fun attachScreen() {
        attachedScreens.incrementAndGet()
    }

    fun detachScreen() {
        attachedScreens.updateAndGet { (it - 1).coerceAtLeast(0) }
    }

    class ReceivedCallback(
        val callback: SnsLinkCallback,
        val receivedAtMillis: Long,
    )

    companion object {
        const val STATE_VALID_MILLIS = 10 * 60 * 1000L
    }
}
