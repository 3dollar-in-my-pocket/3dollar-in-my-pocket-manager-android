package app.threedollars.repository

import app.threedollars.common.Resource
import app.threedollars.domain.dto.AddressDto
import app.threedollars.domain.repository.AddressRepository
import app.threedollars.source.RemoteDataSource
import javax.inject.Inject

internal class AddressRepositoryImpl @Inject constructor(
    private val remoteDataSource: RemoteDataSource,
) : AddressRepository {

    override suspend fun getAddressByLocation(latitude: Double, longitude: Double): Resource<AddressDto> = runCatching {
        remoteDataSource.getAddressByLocation(latitude = latitude, longitude = longitude)
    }.fold(
        onSuccess = {
            val address = it.data
            if (address != null) {
                Resource.Success(data = address.toDto(), code = it.code)
            } else {
                Resource.Error(errorMessage = it.errorMessage, code = it.code)
            }
        },
        onFailure = { Resource.Error(errorMessage = it.message, code = "700") }
    )
}
