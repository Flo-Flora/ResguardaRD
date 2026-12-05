package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.ui.components.EmergencyTopBar
import com.example.ui.components.ResguardaToastBanner
import com.example.ui.screens.DirectoryScreen
import com.example.ui.screens.MapScreen
import com.example.ui.screens.PlanScreen
import com.example.ui.theme.LocalResguardaColors
import com.example.util.EmergencyActionsHelper

const val ROUTE_PLAN = "plan"
const val ROUTE_MAP = "map"
const val ROUTE_DIRECTORY = "directory"

private data class NavDestinationItem(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val navItems = listOf(
    NavDestinationItem(
        route = ROUTE_PLAN,
        labelRes = R.string.nav_plan,
        selectedIcon = Icons.Filled.Shield,
        unselectedIcon = Icons.Outlined.Shield,
        testTag = "nav_tab_plan"
    ),
    NavDestinationItem(
        route = ROUTE_MAP,
        labelRes = R.string.nav_map,
        selectedIcon = Icons.Filled.Map,
        unselectedIcon = Icons.Outlined.Map,
        testTag = "nav_tab_map"
    ),
    NavDestinationItem(
        route = ROUTE_DIRECTORY,
        labelRes = R.string.nav_directory,
        selectedIcon = Icons.Filled.Call,
        unselectedIcon = Icons.Outlined.Call,
        testTag = "nav_tab_directory"
    )
)

@Composable
fun ResguardaApp(
    viewModel: ResguardaViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_PLAN
    val context = LocalContext.current
    val semantic = LocalResguardaColors.current

    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val onDial: (String) -> Unit = { phone ->
        EmergencyActionsHelper.dialPhoneNumber(
            context = context,
            phone = phone,
            onError = { err -> viewModel.showToast(err, ToastTone.ERROR) }
        )
    }

    val onPrint: () -> Unit = {
        EmergencyActionsHelper.printEmergencyPlan(
            context = context,
            state = uiState,
            onStarted = {
                viewModel.showToast("Vista de impresión lista", ToastTone.SUCCESS)
            },
            onError = { err ->
                viewModel.showToast(err, ToastTone.ERROR)
            }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 640.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                EmergencyTopBar(
                    onPrintClick = onPrint,
                    onCall911Click = { onDial("911") }
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp
                    ) {
                        navItems.forEach { item ->
                            val selected = currentRoute == item.route
                            val label = stringResource(id = item.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = semantic.navyAccent,
                                    selectedTextColor = semantic.navyAccent,
                                    indicatorColor = semantic.navyAccent.copy(alpha = 0.14f)
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .navigationBarsPadding()
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        navItems.forEach { item ->
                            val selected = currentRoute == item.route
                            val label = stringResource(id = item.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = semantic.navyAccent,
                                    selectedTextColor = semantic.navyAccent,
                                    indicatorColor = semantic.navyAccent.copy(alpha = 0.14f)
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .then(if (useNavRail) Modifier.navigationBarsPadding() else Modifier),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 840.dp)
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = ROUTE_PLAN,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            composable(ROUTE_PLAN) {
                                PlanScreen(
                                    uiState = uiState,
                                    onSelectHazard = viewModel::selectHazard,
                                    onSelectPhase = viewModel::selectPhase,
                                    onSaveRole = viewModel::saveRole,
                                    onDeleteRole = viewModel::deleteRole,
                                    onToggleKitItem = viewModel::toggleKitItem,
                                    onAddKitItem = viewModel::addCustomKitItem,
                                    onDeleteKitItem = viewModel::deleteKitItem
                                )
                            }
                            composable(ROUTE_MAP) {
                                MapScreen(
                                    uiState = uiState,
                                    onSelectMarkerTool = viewModel::selectMarkerTool,
                                    onSelectLayout = viewModel::selectFloorplanLayout,
                                    onSaveMarker = viewModel::placeOrUpdateMarker,
                                    onDeleteMarker = viewModel::deleteMarker,
                                    onClearMarkers = viewModel::clearMarkersForActiveLayout,
                                    onSaveMeetingPoints = viewModel::saveMeetingPoints
                                )
                            }
                            composable(ROUTE_DIRECTORY) {
                                DirectoryScreen(
                                    uiState = uiState,
                                    onDialPhone = onDial,
                                    onSaveContact = viewModel::saveContact,
                                    onDeleteContact = viewModel::deleteContact
                                )
                            }
                        }
                    }

                    ResguardaToastBanner(
                        toast = uiState.toast,
                        onDismiss = viewModel::dismissToast,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                    )
                }
            }
        }
    }
}
