package app.threedollars.manager.deeplink

import app.threedollars.common.REVIEW_LIST
import app.threedollars.common.StoreManagementTab
import app.threedollars.manager.navigation.factory.TabType

sealed interface ManagerDeepLink {
    val mainTab: TabType
    val subScreen: String?

    data object Home : ManagerDeepLink {
        override val mainTab = TabType.HOME
        override val subScreen: String? = null
    }

    data object StorePreferences : ManagerDeepLink {
        override val mainTab = TabType.HOME
        override val subScreen: String = STORE_PREFERENCES_PATH
    }

    data object My : ManagerDeepLink {
        override val mainTab = TabType.SETTING
        override val subScreen: String? = null
    }

    data class StoreManagement(val tab: StoreManagementTab) : ManagerDeepLink {
        override val mainTab = TabType.STORE_MANAGEMENT
        override val subScreen: String = tab.name
    }

    companion object {
        const val TAB_QUERY = "tab"
        private const val HOME_PATH = "home"
        private const val STORE_PREFERENCES_PATH = "store-preferences"
        private const val MY_PATH = "my"
        private const val STORE_PATH = "store"
        private val SUPPORTED_SCHEMES = setOf("dollars-manager", "dollars-manager-dev")

        fun parse(
            scheme: String?,
            path: String?,
            tabQuery: String?,
        ): ManagerDeepLink? {
            if (scheme !in SUPPORTED_SCHEMES) return null
            return when (path) {
                HOME_PATH -> Home
                STORE_PREFERENCES_PATH -> StorePreferences
                MY_PATH -> My
                STORE_PATH -> StoreManagement(StoreManagementTab.fromQueryValue(tabQuery))
                REVIEW_LIST -> StoreManagement(StoreManagementTab.REVIEWS)
                else -> null
            }
        }

        fun fromExtras(
            mainTab: String?,
            subScreen: String?,
        ): ManagerDeepLink? =
            when (TabType.entries.firstOrNull { it.name == mainTab }) {
                TabType.HOME -> if (subScreen == STORE_PREFERENCES_PATH) StorePreferences else Home
                TabType.SETTING -> My
                TabType.STORE_MANAGEMENT ->
                    StoreManagement(StoreManagementTab.entries.firstOrNull { it.name == subScreen } ?: StoreManagementTab.INFO)
                TabType.AI, null -> null
            }
    }
}
