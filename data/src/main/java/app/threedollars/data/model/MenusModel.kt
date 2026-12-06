package app.threedollars.data.model

import app.threedollars.domain.dto.MenusDto
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MenusModel(
    @SerialName("imageUrl")
    val imageUrl: String? = null,
    @SerialName("name")
    val name: String? = null,
    @SerialName("price")
    val price: Int? = null,
    @SerialName("count")
    val count: Int? = null,
)

fun List<MenusModel>.toDto() = map {
    MenusDto(imageUrl = it.imageUrl, name = it.name, price = it.price, count = it.count)
}

fun MenusDto.toModel() = MenusModel(imageUrl = imageUrl, name = name, price = price, count = count)
