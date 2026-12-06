package app.threedollars.manager.feature.home.model

import java.util.Locale

internal data class BossStoreRetrieveAroundVo(
    val bossStoreId: String = "",
    val name: String = "",
    val isOpen: Boolean = false,
    val categoryNames: List<String> = listOf(),
    val rating: Double = 0.0,
    val distanceMeters: Int = UNKNOWN_DISTANCE,
    val address: String = "",
    val location: LocationVo = LocationVo(),
) {
    val displayCategories: String
        get() = categoryNames.filter { it.isNotBlank() }.take(MAX_DISPLAY_CATEGORY_COUNT).joinToString(" · ")

    val displayRating: String
        get() = String.format(Locale.US, "%.1f", rating)

    val displayDistance: String
        get() = when {
            distanceMeters < 0 -> ""
            distanceMeters < METERS_PER_KILOMETER -> "${distanceMeters}m"
            else ->
                String.format(Locale.US, "%.1fkm", distanceMeters / METERS_PER_KILOMETER.toDouble())
        }

    companion object {
        const val UNKNOWN_DISTANCE = -1
        private const val MAX_DISPLAY_CATEGORY_COUNT = 2
        private const val METERS_PER_KILOMETER = 1000
    }
}
