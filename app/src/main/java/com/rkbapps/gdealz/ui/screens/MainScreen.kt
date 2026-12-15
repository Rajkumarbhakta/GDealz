package com.rkbapps.gdealz.ui.screens

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.rkbapps.gdealz.navigation.BottomNavigationItem
import com.rkbapps.gdealz.navigation.BottomNavigationNavGraph
import com.rkbapps.gdealz.ui.composables.BottomNavigationBar
import com.rkbapps.gdealz.ui.composables.ClassicBottomNavigationBar
import com.rkbapps.gdealz.ui.theme.LocalClassicUi


import com.rkbapps.gdealz.R

@Composable
fun MainScreen(navController: NavHostController){
    val navigationItems = remember { listOf(
            BottomNavigationItem.Deals,
            BottomNavigationItem.Free,
            BottomNavigationItem.Search,
            BottomNavigationItem.Fav,
            BottomNavigationItem.Settings
        ) }
    val context = LocalContext.current

    val navController = rememberNavController()

    val notificationEnabledMsg = stringResource(R.string.notifications_enabled)
    val notificationDisabledMsg = stringResource(R.string.notifications_disabled)

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                Toast.makeText(context, notificationEnabledMsg, Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, notificationDisabledMsg, Toast.LENGTH_SHORT).show()
            }
        }
    )


    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val destination = navigationItems.any { currentDestination?.hasRoute(route = it.route::class)==true }


    LaunchedEffect(Unit) {
        askPermission(context, launcher)
    }

    Scaffold(
        bottomBar = {
            AnimatedVisibility(destination) {
                if (LocalClassicUi.current) {
                    ClassicBottomNavigationBar(
                        items = navigationItems,
                        navController = navController,
                        currentDestination = currentDestination
                    )
                } else {
                    BottomNavigationBar(
                        items = navigationItems,
                        navController = navController,
                        currentDestination = currentDestination
                    )
                }
            }
        }
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(
                start = it.calculateStartPadding(LocalLayoutDirection.current),
                end = it.calculateEndPadding(LocalLayoutDirection.current),
                bottom = if (destination) it.calculateBottomPadding() else 0.dp
            ),
        ) {
            BottomNavigationNavGraph(
                navController = navController,
            )
        }
    }
}

fun askPermission(context: Context,launcher: ActivityResultLauncher<String>){
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val permission = android.Manifest.permission.POST_NOTIFICATIONS
        if (ContextCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED) {
            launcher.launch(permission)
        }
    }
}