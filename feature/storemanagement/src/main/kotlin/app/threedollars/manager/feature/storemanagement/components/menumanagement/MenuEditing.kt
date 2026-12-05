package app.threedollars.manager.feature.storemanagement.components.menumanagement

import app.threedollars.domain.dto.MenusDto
import app.threedollars.manager.feature.storemanagement.components.reorder.moved
import app.threedollars.manager.feature.storemanagement.model.MenuModel
import app.threedollars.manager.feature.storemanagement.toWon

internal const val MENU_MAX_COUNT = 20
internal const val MENU_NAME_MAX_LENGTH = 10
internal const val MENU_COUNT_MAX_LENGTH = 3

internal fun parseMenuCount(text: String): Int? = text.filter(Char::isDigit).take(MENU_COUNT_MAX_LENGTH).toIntOrNull()?.takeIf { it > 0 }

internal fun menuPriceLabel(count: Int?, price: Int): String =
    if (count != null && count > 0) "${count}개 ${price.toWon()}" else price.toWon()

internal val MenuModel.isIncomplete: Boolean
    get() = name.isNullOrEmpty() || price == null

internal fun List<MenuModel>.replaced(menu: MenuModel): List<MenuModel> = map { if (it.id == menu.id) menu else it }

internal fun List<MenuModel>.movedById(fromId: Any, toId: Any): List<MenuModel> =
    moved(fromIndex = indexOfFirst { it.id == fromId }, toIndex = indexOfFirst { it.id == toId })

internal fun List<MenuModel>.withUploadedImageUrls(uploadedUrls: List<String>): List<MenuModel> {
    val remaining = uploadedUrls.iterator()
    return map { menu ->
        if (menu.imageRequestBody != null && remaining.hasNext()) {
            menu.copy(imageUrl = remaining.next(), imageRequestBody = null)
        } else {
            menu
        }
    }
}

internal fun List<MenuModel>.toMenusDtos(): List<MenusDto> =
    filterNot { it.isIncomplete }
        .map { MenusDto(imageUrl = it.imageUrl, name = it.name, price = it.price, count = it.count) }

private const val MENU_PRICE_MAX_DIGITS = 9

internal fun formatMenuPrice(price: Int?): String = price?.toWon().orEmpty()

internal fun menuPriceCursor(priceText: String): Int = (priceText.length - PRICE_UNIT_LENGTH).coerceAtLeast(0)

private const val PRICE_UNIT_LENGTH = 1

internal fun parseMenuPriceInput(previousText: String, newText: String): Int? {
    val previousDigits = previousText.filter(Char::isDigit)
    val digits = newText.filter(Char::isDigit)
    val isDeletingSuffix = newText.length < previousText.length && digits == previousDigits
    val adjusted = if (isDeletingSuffix) digits.dropLast(1) else digits
    return adjusted.take(MENU_PRICE_MAX_DIGITS).toIntOrNull()
}
