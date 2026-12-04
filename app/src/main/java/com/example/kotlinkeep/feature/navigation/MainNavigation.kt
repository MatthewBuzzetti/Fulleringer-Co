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
import com.example.emptyactivity.feature.gameplay.models.relics.RelicRegistry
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
    // The account handed to the shop: starts with an instant offline fallback,
    // then switches to Database as soon as observeUser connects.
    var account by remember {
        mutableStateOf<AccountSource?>(AccountSource.Offline(User(username = username, displayName = username)))
    }

    // Fetch database relics once on startup so shop prices/info update without constant reads
    LaunchedEffect(Unit) {
        val relicMaps = userProvider.firestoreRepository.getRelics()
        if (relicMaps.isNotEmpty()) {
            RelicRegistry.updateFromMaps(relicMaps)
        }
    }

    // The player's wallet lives here (above both the home tabs and the gameplay screen) so the
    // shop and the adventure screen read it, and a finished run can pay gold into it.
    val shopState = remember(username) {
        account?.let {
            ShopState(
                account = it,
                storage = ShopStorage(context, username),
                repository = userProvider.firestoreRepository,
                scope = scope
            )
        }
    }

    // Follow the account document in real time. The snapshot listener delivers the initial state
    // immediately (eliminating the separate findUserResult read) and updates on changes.
    LaunchedEffect(shopState) {
        val shop = shopState ?: return@LaunchedEffect
        userProvider.firestoreRepository.observeUser(username)
            .catch {
                // Keep the wallet already loaded; pending changes are pushed on their own.
            }
            .collectLatest { databaseAccount ->
                if (databaseAccount != null) {
                    account = AccountSource.Database(databaseAccount)
                    shop.applyDatabaseAccount(databaseAccount)
                }
            }
    }

    // The relic slots picked on the adventure screen live here, above the home tabs and the
    // gameplay screen, so switching pages or leaving for a run and coming back keeps them.
    var selectedRelicIds by rememberSaveable(stateSaver = RelicSlotIdsSaver) {
        mutableStateOf(List<String?>(RELIC_SLOT_COUNT) { null })
    }

    CompositionLocalProvider(LocalShopState provides shopState) {
        NavHost(navController = navController, startDestination = "home") {
            composable("home") {
                // the player's own name, falling back to the account until the profile loads
                HomeTabs(
                    navController = navController,
                    username = username,
                    displayName = playerName(
                        authName = userProvider.authRepository.currentUser?.displayName,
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
                    // the gold a finished run earned goes straight into the player's wallet
                    onGoldEarned = { gold -> shopState?.earnGold(gold) },
                    onRunCompleted = { runStats ->
                        scope.launch {
                            // Optimistically update local account stats instantly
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
                                account = when (account) {
                                    is AccountSource.Database -> AccountSource.Database(updatedUser)
                                    is AccountSource.Offline -> AccountSource.Offline(updatedUser)
                                    null -> null
                                }
                            }
                            userProvider.firestoreRepository.recordRunStats(username, runStats)
                        }
                    },
                    // after a run, go back to the adventure screen to pick relics again
                    onRunOver = { navController.popBackStack() }
                )
            }
        }
    }
}

/**
 * The name shown for the signed-in player: the Firebase profile name first (set when the account
 * was created), then the name saved in Firestore, and the username as a last resort. Anything with
 * an "@" in it is an email address and is skipped, so the settings page never greets you by email.
 */
private fun playerName(authName: String?, storedName: String?, username: String): String =
    listOf(authName, storedName)
        .firstOrNull { !it.isNullOrBlank() && '@' !in it }
        ?: username.substringBefore("@")

private const val GAMEPLAY_ROUTE = "gameplay"
private const val RELICS_ARG = "relics"
private const val TUTORIAL_ARG = "tutorial"

/**
 * Route that starts a run with the relics picked on the adventure screen.
 * Each slot is written in order, empty slots as nothing, e.g. "gameplay?relics=lucky_coin, smoke_bomb".
 * Relic ids are plain snake_case words, so they're safe to put in the route as they are.
 */
fun gameplayRoute(relicIds: List<String?>, isTutorial: Boolean = false): String =
    "$GAMEPLAY_ROUTE?$RELICS_ARG=" + relicIds.joinToString(",") { it.orEmpty() } + "&$TUTORIAL_ARG=$isTutorial"

/** Reads the relic slots back out of the route (blank = empty slot). */
private fun parseRelicIds(value: String): List<String?> =
    if (value.isEmpty()) emptyList() else value.split(",").map { it.ifBlank { null } }

/**
 * Saves the adventure screen's picked relics as one comma-separated string, so the selection
 * is restored after a configuration change instead of resetting.
 */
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
    val shopState = LocalShopState.current // provided by MainNavigation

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
