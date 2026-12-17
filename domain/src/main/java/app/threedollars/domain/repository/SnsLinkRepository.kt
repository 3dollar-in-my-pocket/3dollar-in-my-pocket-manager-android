package app.threedollars.domain.repository

import app.threedollars.common.Resource
import app.threedollars.domain.dto.SnsLinkDto
import app.threedollars.domain.dto.SnsPlatform

interface SnsLinkRepository {
    suspend fun getSnsLinks(storeId: String): Resource<List<SnsLinkDto>>

    suspend fun createAuthorization(storeId: String, platform: SnsPlatform, returnUrl: String): Resource<String>

    suspend fun connect(storeId: String, platform: SnsPlatform, state: String, handoff: String): Resource<SnsLinkDto?>

    suspend fun disconnect(storeId: String, snsLinkId: String): Resource<String>
}
