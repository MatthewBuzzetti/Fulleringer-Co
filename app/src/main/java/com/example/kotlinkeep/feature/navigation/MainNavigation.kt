package com.example.kotlinkeep.feature.navigation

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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.kotlinkeep.data.ShopStorage
import com.example.kotlinkeep.data.User
import com.example.kotlinkeep.feature.about.AboutUsScreen
import com.example.kotlinkeep.feature.adventure.AdventureScreen
import com.example.kotlinkeep.feature.authentication.LocalUserProvider
import com.example.kotlinkeep.feature.gameplay.MainGameplayScreen
import com.example.kotlinkeep.feature.settings.SettingsScreen
import com.example.kotlinkeep.feature.shop.LocalShopState
import com.example.kotlinkeep.feature.shop.ShopScreen
import com.example.kotlinkeep.feature.shop.ShopState
import com.example.kotlinkeep.feature.tutorial.HowToPlayScreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MainNavigation(username: String, onSignOut: () -> Unit = {}) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "home") {
        composable("home") { HomeTabs(navController, username, onSignOut) }
        composable("gameplay") { MainGameplayScreen() }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun HomeTabs(navController: NavController, username: String, onSignOut: () -> Unit) {
    val pagerState = rememberPagerState(initialPage = 2) { 5 }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current.applicationContext

    val userProvider = LocalUserProvider.current
    var user by remember { mutableStateOf<User?>(null) }

    // Fetch user details from Firestore
    LaunchedEffect(username) {
        user = userProvider.firestoreRepository.findByUsername(username)
            ?: User(username = username, displayName = username)
    }

    val shopState = remember(user) {
        user?.let { ShopState(user = it, storage = ShopStorage(context, it.username)) }
    }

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
            CompositionLocalProvider(LocalShopState provides shopState) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.weight(1f)
                ) { page ->

                    when (page) {
                        0 -> shopState?.let { ShopScreen(shop = it) }
                        1 -> HowToPlayScreen()
                        2 -> AdventureScreen(navController)
                        3 -> AboutUsScreen()
                        4 -> SettingsScreen(onSignOut = onSignOut)
                    }
                }
            }
        }
    }
}
