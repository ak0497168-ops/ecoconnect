package com.example.ui.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.Translations
import com.example.ui.theme.ForestGreen100
import com.example.ui.theme.ForestGreen800

enum class AppTab {
    HOME, EXPLORE, GUIDES, TRIP_PLANNER, PROFILE
}

data class TabItem(
    val tab: AppTab,
    val translationKey: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun AppBottomNavigation(
    selectedTab: AppTab,
    onTabSelected: (AppTab) -> Unit,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        TabItem(
            tab = AppTab.HOME,
            translationKey = "home",
            selectedIcon = Icons.Default.Home,
            unselectedIcon = Icons.Outlined.Home
        ),
        TabItem(
            tab = AppTab.EXPLORE,
            translationKey = "explore",
            selectedIcon = Icons.Default.Explore,
            unselectedIcon = Icons.Outlined.Explore
        ),
        TabItem(
            tab = AppTab.GUIDES,
            translationKey = "guides",
            selectedIcon = Icons.Default.SupervisorAccount,
            unselectedIcon = Icons.Outlined.SupervisorAccount
        ),
        TabItem(
            tab = AppTab.TRIP_PLANNER,
            translationKey = "planner",
            selectedIcon = Icons.Default.Route,
            unselectedIcon = Icons.Outlined.Route
        ),
        TabItem(
            tab = AppTab.PROFILE,
            translationKey = "profile",
            selectedIcon = Icons.Default.Person,
            unselectedIcon = Icons.Outlined.Person
        )
    )

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 6.dp,
        modifier = modifier
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("app_bottom_navigation")
    ) {
        items.forEach { item ->
            val isSelected = selectedTab == item.tab
            val labelText = Translations.get(item.translationKey, language)

            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(item.tab) },
                icon = {
                    Icon(
                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = labelText
                    )
                },
                label = {
                    Text(
                        text = labelText,
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = ForestGreen100,
                    selectedIconColor = ForestGreen800,
                    selectedTextColor = ForestGreen800,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.testTag("nav_tab_${item.tab.name.lowercase()}")
            )
        }
    }
}
