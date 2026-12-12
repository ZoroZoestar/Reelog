package com.kelompok3.reelog.ui.navigation

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.kelompok3.reelog.core.ReelogAppContainer
import com.kelompok3.reelog.domain.model.UserSession
import com.kelompok3.reelog.ui.components.ReelogBottomTab
import com.kelompok3.reelog.ui.screens.auth.AuthViewModel
import com.kelompok3.reelog.ui.screens.auth.LoginScreen
import com.kelompok3.reelog.ui.screens.auth.RegisterScreen
import com.kelompok3.reelog.ui.screens.explore.ExploreScreen
import com.kelompok3.reelog.ui.screens.explore.ExploreViewModel
import com.kelompok3.reelog.ui.screens.explore.SearchScreen
import com.kelompok3.reelog.ui.screens.watchlist.WatchlistScreen
import com.kelompok3.reelog.ui.screens.watchlist.WatchlistViewModel
import com.kelompok3.reelog.ui.theme.PeachDark
import com.kelompok3.reelog.ui.theme.WarmCream
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

object ReelogRoutes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val EXPLORE = "explore"
    const val SEARCH = "search"
    const val WATCHLIST = "watchlist" // [CANTIKA]
}

@Composable
fun ReelogApp(
    appContainer: ReelogAppContainer,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val initialSession by produceState<UserSession?>(
        initialValue = null,
        key1 = appContainer
    ) {
        value = runCatching {
            appContainer.sessionManager.sessionFlow.first()
        }.getOrDefault(UserSession())
    }

    val session = initialSession
    if (session == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(WarmCream),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = PeachDark)
        }
        return
    }

    val startDestination = if (session.isLoggedIn) {
        ReelogRoutes.EXPLORE
    } else {
        ReelogRoutes.LOGIN
    }

    ReelogNavHost(
        appContainer = appContainer,
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    )
}

@Composable
fun ReelogNavHost(
    appContainer: ReelogAppContainer,
    navController: NavHostController,
    startDestination: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(ReelogRoutes.LOGIN) {
            val authViewModel: AuthViewModel = viewModel(
                factory = AuthViewModel.factory(appContainer.authRepository)
            )
            LoginScreen(
                viewModel = authViewModel,
                onNavigateToExplore = {
                    navController.navigate(ReelogRoutes.EXPLORE) {
                        popUpTo(ReelogRoutes.LOGIN) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(ReelogRoutes.REGISTER)
                }
            )
        }

        composable(ReelogRoutes.REGISTER) {
            val authViewModel: AuthViewModel = viewModel(
                factory = AuthViewModel.factory(appContainer.authRepository)
            )
            RegisterScreen(
                viewModel = authViewModel,
                onNavigateToExplore = {
                    navController.navigate(ReelogRoutes.EXPLORE) {
                        popUpTo(ReelogRoutes.LOGIN) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(ReelogRoutes.EXPLORE) {
            val exploreViewModel: ExploreViewModel = viewModel(
                factory = ExploreViewModel.factory(
                    movieRepository = appContainer.movieRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            // [CANTIKA] SEMENTARA, sampai halaman Detail (F2) jadi:
            // ketuk poster di Jelajah = film masuk Watchlist
            val watchlistVm: WatchlistViewModel = viewModel(
                factory = WatchlistViewModel.factory(
                    repository = appContainer.watchlistRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            val scope = rememberCoroutineScope()
            ExploreScreen(
                viewModel = exploreViewModel,
                onNavigateToSearch = {
                    navController.navigate(ReelogRoutes.SEARCH)
                },
                onNavigateToMovieDetail = { movieId ->
                    // [CANTIKA] SEMENTARA - nanti diganti Rayhan dengan navigasi ke Detail
                    val film = exploreViewModel.uiState.value.movies.firstOrNull { it.id == movieId }
                    if (film != null) {
                        scope.launch {
                            Toast.makeText(context, watchlistVm.tambahFilm(film), Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                onBottomTabSelected = { tab ->
                    when (tab) {
                        ReelogBottomTab.JELAJAH -> Unit
                        // [CANTIKA] tab Watchlist sekarang membuka halaman Watchlist
                        ReelogBottomTab.WATCHLIST -> navController.bukaTab(ReelogRoutes.WATCHLIST)
                        ReelogBottomTab.DIARY -> {
                            Toast.makeText(
                                context,
                                "Fitur ${tab.label} dalam pengembangan",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            )
        }

        // [CANTIKA] Halaman Watchlist (F4)
        composable(ReelogRoutes.WATCHLIST) {
            val watchlistViewModel: WatchlistViewModel = viewModel(
                factory = WatchlistViewModel.factory(
                    repository = appContainer.watchlistRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            WatchlistScreen(
                viewModel = watchlistViewModel,
                keJelajah = { navController.bukaTab(ReelogRoutes.EXPLORE) },
                pilihTabBawah = { tab ->
                    when (tab) {
                        ReelogBottomTab.JELAJAH -> navController.bukaTab(ReelogRoutes.EXPLORE)
                        ReelogBottomTab.WATCHLIST -> Unit
                        ReelogBottomTab.DIARY -> Toast.makeText(
                            context,
                            "Fitur ${tab.label} dalam pengembangan",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            )
        }

        composable(ReelogRoutes.SEARCH) { backStackEntry ->
            val exploreEntry = remember(backStackEntry) {
                try {
                    navController.getBackStackEntry(ReelogRoutes.EXPLORE)
                } catch (_: Exception) {
                    backStackEntry
                }
            }
            val exploreViewModel: ExploreViewModel = viewModel(
                viewModelStoreOwner = exploreEntry,
                factory = ExploreViewModel.factory(
                    movieRepository = appContainer.movieRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            SearchScreen(
                viewModel = exploreViewModel,
                onMovieClick = { movieId ->
                    showMovieDetailToast(context, movieId)
                },
                onBackClick = {
                    exploreViewModel.clearSearch()
                    navController.popBackStack()
                }
            )
        }
    }
}

private fun showMovieDetailToast(context: Context, movieId: Int) {
    Toast.makeText(
        context,
        "Detail film ID: $movieId (dalam pengembangan)",
        Toast.LENGTH_SHORT
    ).show()
}

// [CANTIKA] Pindah tab di bottom bar. Jelajah selalu jadi dasar, jadi tombol Back
// dari Watchlist kembali ke Jelajah dan halaman tidak menumpuk.
private fun NavHostController.bukaTab(route: String) {
    navigate(route) {
        popUpTo(ReelogRoutes.EXPLORE) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
