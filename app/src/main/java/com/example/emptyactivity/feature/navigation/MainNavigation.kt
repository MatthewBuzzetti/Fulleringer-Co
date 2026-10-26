package com.example.emptyactivity.feature.navigation

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.emptyactivity.feature.about.AboutUsScreen
import com.example.emptyactivity.feature.adventure.AdventureScreen
import com.example.emptyactivity.feature.gameplay.MainGameplayScreen
import com.example.emptyactivity.feature.settings.SettingsScreen
import com.example.emptyactivity.feature.shop.ShopScreen
import com.example.emptyactivity.feature.tutorial.HowToPlayScreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MainNavigation(onSignOut: () -> Unit = {}) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "home") {
        composable("home") { HomeTabs(navController, onSignOut) }
        composable("gameplay") { MainGameplayScreen() }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun HomeTabs(navController: NavController, onSignOut: () -> Unit) {
    val pagerState = rememberPagerState(initialPage = 2) { 5 }

    val scope = rememberCoroutineScope()

    val pageNames = listOf(
        "Shop",
        "Tutorial",
        "Adventure",
        "About Us",
        "Settings"
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                pageNames.forEachIndexed { index, name ->
                    NavigationBarItem(
                        selected = pagerState.currentPage == index,
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(index)
                            }
                        },
                        icon = {},
                        label = {
                            Text(name)
                        }
                    )
                }
            }
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
            ) { page ->

                when (page) {
                    0 -> ShopScreen()
                    1 -> HowToPlayScreen()
                    2 -> AdventureScreen(navController)
                    3 -> AboutUsScreen()
                    4 -> SettingsScreen(onSignOut = onSignOut)
                }
            }
        }
    }
}
