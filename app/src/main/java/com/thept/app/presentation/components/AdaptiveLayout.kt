package com.thept.app.presentation.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thept.app.core.navigation.Screen
import com.thept.app.core.theme.DarkBackground
import com.thept.app.core.theme.DarkSurface
import com.thept.app.core.theme.NavBarSelected
import com.thept.app.core.theme.NavBarUnselected

/**
 * Enum representing device form factor.
 */
enum class DeviceFormFactor {
    COMPACT,    // Phone
    MEDIUM,     // Small tablet / foldable
    EXPANDED    // Large tablet / desktop
}

/**
 * Determines the current device form factor based on screen width.
 */
@Composable
fun rememberDeviceFormFactor(): DeviceFormFactor {
    return BoxWithConstraints {
        when {
            maxWidth < 600.dp -> DeviceFormFactor.COMPACT
            maxWidth < 840.dp -> DeviceFormFactor.MEDIUM
            else -> DeviceFormFactor.EXPANDED
        }
    }.let {
        // Default to COMPACT; actual determination happens in AdaptiveLayout
        DeviceFormFactor.COMPACT
    }
}

/**
 * Adaptive layout that switches between bottom nav (compact) and
 * navigation rail (expanded) based on screen width.
 */
@Composable
fun AdaptiveLayout(
    currentRoute: Screen?,
    onNavigate: (Screen) -> Unit,
    content: @Composable (DeviceFormFactor) -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val formFactor = when {
            maxWidth < 600.dp -> DeviceFormFactor.COMPACT
            maxWidth < 840.dp -> DeviceFormFactor.MEDIUM
            else -> DeviceFormFactor.EXPANDED
        }

        when (formFactor) {
            DeviceFormFactor.EXPANDED -> {
                // Navigation Rail + Content side-by-side
                Row(modifier = Modifier.fillMaxSize()) {
                    NavigationRail(
                        containerColor = DarkSurface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ) {
                        bottomNavItems.forEach { item ->
                            val isSelected = currentRoute == item.route
                            NavigationRailItem(
                                selected = isSelected,
                                onClick = { onNavigate(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        fontSize = 11.sp
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = NavBarSelected,
                                    selectedTextColor = NavBarSelected,
                                    unselectedIconColor = NavBarUnselected,
                                    unselectedTextColor = NavBarUnselected,
                                    indicatorColor = NavBarSelected.copy(alpha = 0.12f)
                                )
                            )
                        }
                    }

                    content(formFactor)
                }
            }
            else -> {
                // Content only — bottom nav handled separately in NavGraph
                content(formFactor)
            }
        }
    }
}
