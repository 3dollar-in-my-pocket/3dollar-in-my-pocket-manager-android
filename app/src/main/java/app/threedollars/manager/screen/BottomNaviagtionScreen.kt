package app.threedollars.manager.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import app.threedollars.common.ui.Gray100
import app.threedollars.common.ui.Gray50
import app.threedollars.common.ui.White
import app.threedollars.manager.R
import app.threedollars.manager.navigation.factory.TabType
import kotlinx.collections.immutable.toPersistentList

@Composable
fun BottomNavigation(
    visible: Boolean,
    currentTab: TabType?,
    enableSalesAIRecommendation: Boolean,
    onTabSelected: (TabType) -> Unit,
) {
    val tabs = TabType.entries.filter {
        it != TabType.AI || enableSalesAIRecommendation
    }.toPersistentList()

    if (visible) {
        val containerColor = if (currentTab == TabType.SETTING) Gray100 else White
        Box(
            modifier = Modifier
                .background(containerColor)
                .windowInsetsPadding(NavigationBarDefaults.windowInsets)
        ) {
            NavigationBar(
                modifier = Modifier.height(BOTTOM_NAVIGATION_HEIGHT),
                containerColor = containerColor,
                contentColor = Color.Black,
                windowInsets = WindowInsets(0.dp),
            ) {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        icon = { Icon(painterResource(id = tab.icon), contentDescription = null) },
                        colors = NavigationBarItemDefaults.colors().copy(
                            selectedIconColor = colorResource(id = R.color.green500),
                            selectedIndicatorColor = Color.Transparent,
                            unselectedIconColor = Gray50
                        ),
                        alwaysShowLabel = true,
                        selected = currentTab == tab,
                        onClick = {
                            if (currentTab != tab) {
                                onTabSelected(tab)
                            }
                        }
                    )
                }
            }
        }
    }
}

private val BOTTOM_NAVIGATION_HEIGHT = 56.dp
