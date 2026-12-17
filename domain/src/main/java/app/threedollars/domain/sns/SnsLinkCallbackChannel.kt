package app.threedollars.domain.sns

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SnsLinkCallbackChannel @Inject constructor() {
    private val pendingCallback = MutableStateFlow<SnsLinkCallback?>(null)
    val pending: StateFlow<SnsLinkCallback?> = pendingCallback.asStateFlow()

    fun publish(callback: SnsLinkCallback) {
        pendingCallback.value = callback
    }

    fun take(): SnsLinkCallback? = pendingCallback.getAndUpdate { null }
}
