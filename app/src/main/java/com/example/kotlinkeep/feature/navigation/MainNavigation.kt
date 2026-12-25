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
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.kotlinkeep.core.ui.DarkSurface
import com.example.kotlinkeep.core.ui.EnchantedGold
import com.example.kotlinkeep.core.ui.TextMuted
import com.example.kotlinkeep.data.ShopStorage
import com.example.kotlinkeep.data.User
import com.example.kotlinkeep.data.UserStats
import com.example.kotlinkeep.feature.about.AboutUsScreen
import com.example.kotlinkeep.feature.adventure.AdventureScreen
import com.example.kotlinkeep.feature.adventure.RELIC_SLOT_COUNT
import com.example.kotlinkeep.feature.authentication.LocalUserProvider
import com.example.kotlinkeep.feature.gameplay.MainGameplayScreen
import com.example.kotlinkeep.feature.settings.SettingsScreen
import com.example.kotlinkeep.feature.shop.AccountSource
import com.example.kotlinkeep.feature.shop.LocalShopState
import com.example.kotlinkeep.feature.shop.ShopScreen
import com.example.kotlinkeep.feature.shop.ShopState
import com.example.kotlinkeep.feature.tutorial.HowToPlayScreen
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MainNavigation(username: String, onSignOut: () -> Unit = {}) {
    val navController = rememberNavController()
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()

    val userProvider = LocalUserProvider.current
    val initialUser = userProvider.localUserRepository.findByUsername(username) ?: User(username = username, displayName = username)

    var account by remember {
        mutableStateOf<AccountSource?>(AccountSource.Local(initialUser))
    }

    val shopState = remember(username) {
        account?.let {
            ShopState(
                account = it,
                storage = ShopStorage(context, username),
                repository = userProvider.localUserRepository,
                scope = scope
            )
        }
    }

    LaunchedEffect(shopState) {
        val shop = shopState ?: return@LaunchedEffect
        userProvider.localUserRepository.observeUser(username)
            .catch { }
            .collectLatest { localAccount ->
                if (localAccount != null) {
                    account = AccountSource.Local(localAccount)
                    shop.applyLocalAccount(localAccount)
                }
            }
    }

    var selectedRelicIds by rememberSaveable(stateSaver = RelicSlotIdsSaver) {
        mutableStateOf(List<String?>(RELIC_SLOT_COUNT) { null })
    }

    CompositionLocalProvider(LocalShopState provides shopState) {
        NavHost(navController = navController, startDestination = "home") {
            composable("home") {
                HomeTabs(
                    navController = navController,
                    username = username,
                    displayName = playerName(
                        authName = userProvider.localUserRepository.currentUser?.displayName,
                        storedName = account?.user?.displayName,
                        username = username
                    ),
                    imageUrl = account?.user?.imageUrl.orEmpty(),
                    stats = account?.user?.stats ?: UserStats(),
                    onSignOut = onSignOut,
                    selectedRelicIds = selectedRelicIds,
                    onSelectedRelicIdsChange = { selectedRelicIds = it }
                )
            }
            composable(
                route = "$GAMEPLAY_ROUTE?$RELICS_ARG={$RELICS_ARG}&$TUTORIAL_ARG={$TUTORIAL_ARG}",
                arguments = listOf(
                    navArgument(RELICS_ARG) {
                        type = NavType.StringType
                        defaultValue = ""
                    },
                    navArgument(TUTORIAL_ARG) {
                        type = NavType.BoolType
                        defaultValue = false
                    }
                )
            ) { entry ->
                val isTutorial = entry.arguments?.getBoolean(TUTORIAL_ARG) ?: false
                MainGameplayScreen(
                    relicIds = parseRelicIds(entry.arguments?.getString(RELICS_ARG).orEmpty()),
                    isTutorialMode = isTutorial,
                    onGoldEarned = { gold -> shopState?.earnGold(gold) },
                    onRunCompleted = { runStats ->
                        scope.launch {
                            account?.user?.let { user ->
                                val old = user.stats
                                val newStats = UserStats(
                                    runsPlayed = old.runsPlayed + 1,
                                    wins = old.wins + if (runStats.isVictory) 1 else 0,
                                    losses = old.losses + if (runStats.isVictory) 0 else 1,
                                    enemiesKilled = old.enemiesKilled + runStats.enemiesKilled,
                                    potionsUsed = old.potionsUsed + runStats.potionsUsed,
                                    damageDone = old.damageDone + runStats.damageDone,
                                    damageTaken = old.damageTaken + runStats.damageTaken,
                                    healthHealed = old.healthHealed + runStats.healthHealed,
                                    mulligansUsed = old.mulligansUsed + runStats.mulligansUsed
                                )
                                val updatedUser = user.copy(stats = newStats)
                                account = AccountSource.Local(updatedUser)
                            }
                            userProvider.localUserRepository.recordRunStats(username, runStats)
                        }
                    },
                    onRunOver = { navController.popBackStack() }
                )
            }
        }
    }
}

private fun playerName(authName: String?, storedName: String?, username: String): String =
    listOf(authName, storedName)
        .firstOrNull { !it.isNullOrBlank() && '@' !in it }
        ?: username.substringBefore("@")

private const val GAMEPLAY_ROUTE = "gameplay"
private const val RELICS_ARG = "relics"
private const val TUTORIAL_ARG = "tutorial"

fun gameplayRoute(relicIds: List<String?>, isTutorial: Boolean = false): String =
    "$GAMEPLAY_ROUTE?$RELICS_ARG=" + relicIds.joinToString(",") { it.orEmpty() } + "&$TUTORIAL_ARG=$isTutorial"

private fun parseRelicIds(value: String): List<String?> =
    if (value.isEmpty()) emptyList() else value.split(",").map { it.ifBlank { null } }

private val RelicSlotIdsSaver = Saver<List<String?>, String>(
    save = { ids -> ids.joinToString(",") { it.orEmpty() } },
    restore = { value -> parseRelicIds(value) }
)

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun HomeTabs(
    navController: NavController,
    username: String,
    displayName: String,
    imageUrl: String,
    stats: UserStats,
    onSignOut: () -> Unit,
    selectedRelicIds: List<String?>,
    onSelectedRelicIdsChange: (List<String?>) -> Unit
) {
    val pagerState = rememberPagerState(initialPage = 2) { 5 }
    val scope = rememberCoroutineScope()
    val shopState = LocalShopState.current

    val pageNames = listOf(
        "Shop",
        "Tutorial",
        "Adventure",
        "About Us",
        "Settings"
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        topBar = { HomeTopBar(gold = shopState?.gold) },
        bottomBar = {
            NavigationBar(containerColor = DarkSurface) {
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
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedTextColor = EnchantedGold,
                            selectedIconColor = EnchantedGold,
                            indicatorColor = EnchantedGold.copy(alpha = 0.18f),
                            unselectedTextColor = TextMuted,
                            unselectedIconColor = TextMuted
                        )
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
                modifier = Modifier.weight(1f)
            ) { page ->

                when (page) {
                    0 -> shopState?.let { ShopScreen(shop = it) }
                    1 -> HowToPlayScreen(
                        onStartInteractiveTutorial = {
                            navController.navigate(gameplayRoute(emptyList(), isTutorial = true))
                        }
                    )
                    2 -> AdventureScreen(navController, selectedRelicIds, onSelectedRelicIdsChange)
                    3 -> AboutUsScreen()
                    4 -> SettingsScreen(
                        displayName = displayName,
                        username = username,
                        imageUrl = imageUrl,
                        stats = stats,
                        onSignOut = onSignOut
                    )
                }
            }
        }
    }
}
