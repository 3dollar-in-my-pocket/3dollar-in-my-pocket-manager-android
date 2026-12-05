package app.threedollars.manager.feature.storemanagement.model

import okhttp3.RequestBody
import java.util.concurrent.atomic.AtomicLong

internal data class MenuModel(
    val id: Long = nextMenuId(),
    val imageRequestBody: RequestBody? = null,
    val imageUrl: String? = null,
    val name: String? = null,
    val price: Int? = null,
    val count: Int? = null,
    val isEmpty: Boolean = false,
)

private val menuIdSequence = AtomicLong()

private fun nextMenuId(): Long = menuIdSequence.incrementAndGet()
