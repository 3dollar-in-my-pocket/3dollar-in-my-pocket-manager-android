package app.threedollars.common

enum class StoreManagementTab(val queryValue: String) {
    INFO("info"),
    REVIEWS("reviews"),
    NEWS("news"),
    MESSAGES("messages"),
    COUPONS("coupons"),
    PROFILE_EDIT("profile-edit"),
    ;

    companion object {
        fun fromQueryValue(value: String?): StoreManagementTab =
            entries.firstOrNull { it.queryValue == value } ?: INFO
    }
}
