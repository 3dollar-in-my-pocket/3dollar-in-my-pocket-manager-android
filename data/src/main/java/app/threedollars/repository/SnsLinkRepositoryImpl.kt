package app.threedollars.repository

import app.threedollars.common.Resource
import app.threedollars.data.request.SnsLinkAuthorizationRequest
import app.threedollars.data.request.SnsLinkConnectRequest
import app.threedollars.domain.dto.SnsLinkDto
import app.threedollars.domain.dto.SnsPlatform
import app.threedollars.domain.repository.SnsLinkRepository
import app.threedollars.source.RemoteDataSource
import javax.inject.Inject

internal class SnsLinkRepositoryImpl @Inject constructor(
    private val remoteDataSource: RemoteDataSource,
) : SnsLinkRepository {

    override suspend fun getSnsLinks(storeId: String): Resource<List<SnsLinkDto>> =
        remoteDataSource.getSnsLinks(storeId = storeId).mapSuccess { it.toDtos() }

    override suspend fun createAuthorization(
        storeId: String,
        platform: SnsPlatform,
        returnUrl: String,
    ): Resource<String> =
        remoteDataSource.postSnsLinkAuthorization(
            storeId = storeId,
            snsPlatform = platform.name,
            request = SnsLinkAuthorizationRequest(returnUrl = returnUrl),
        ).mapSuccess { it.authorizeUrl.takeIf(String::isNotBlank) }

    override suspend fun connect(
        storeId: String,
        platform: SnsPlatform,
        state: String,
        handoff: String,
    ): Resource<SnsLinkDto?> {
        val result = remoteDataSource.postSnsLinkConnect(
            storeId = storeId,
            snsPlatform = platform.name,
            request = SnsLinkConnectRequest(state = state, handoff = handoff),
        )
        return if (result is Resource.Success) {
            Resource.Success(data = result.data?.toDtoOrNull(), code = result.code)
        } else {
            Resource.Error(errorMessage = result.errorMessage, code = result.code)
        }
    }

    override suspend fun disconnect(storeId: String, snsLinkId: String): Resource<String> =
        remoteDataSource.deleteSnsLink(storeId = storeId, snsLinkId = snsLinkId).mapSuccess { it }

    private fun <T, R> Resource<T>.mapSuccess(transform: (T) -> R?): Resource<R> {
        val mapped = (this as? Resource.Success)?.data?.let(transform)
        return if (mapped != null) {
            Resource.Success(data = mapped, code = code)
        } else {
            Resource.Error(errorMessage = errorMessage, code = code)
        }
    }
}
