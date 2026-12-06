package app.threedollars.domain.repository

import app.threedollars.common.Resource
import app.threedollars.domain.dto.AddressDto

interface AddressRepository {
    suspend fun getAddressByLocation(latitude: Double, longitude: Double): Resource<AddressDto>
}
