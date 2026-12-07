package com.example.newsapplication.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.newsapplication.designsystem.component.NewsLoading
import com.example.newsapplication.designsystem.theme.NewsTheme
import com.example.newsapplication.presentation.article.ArticleRoute
import com.example.newsapplication.presentation.auth.login.LoginRoute
import com.example.newsapplication.presentation.auth.register.RegisterRoute
import com.example.newsapplication.presentation.bookmarks.BookmarksRoute
import com.example.newsapplication.presentation.news.NewsRoute
import com.example.newsapplication.presentation.profile.ProfileRoute
import com.example.newsapplication.presentation.session.SessionViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun NewsApp(
    sessionViewModel: SessionViewModel = koinViewModel(),
    navController: NavHostController = rememberNavController()
) {
    val sessionState by sessionViewModel.state.collectAsStateWithLifecycle()
    NewsTheme(themeMode = sessionState.themeMode) {
        if (sessionState.isChecking) {
            NewsLoading()
            return@NewsTheme
        }
        val startDestination = if (sessionState.isLoggedIn) Routes.NEWS else Routes.LOGIN
        NavHost(
            navController = navController,
            startDestination = startDestination
        ) {
            composable(Routes.LOGIN) {
                LoginRoute(
                    onLoggedIn = { navController.navigateToMain() },
                    onRegister = { navController.navigate(Routes.REGISTER) }
                )
            }
            composable(Routes.REGISTER) {
                RegisterRoute(
                    onRegistered = { navController.navigateToMain() },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Routes.NEWS) {
                NewsRoute(
                    onOpenArticle = { navController.navigate(Routes.article(it)) },
                    onOpenBookmarks = { navController.navigateBottom(Routes.BOOKMARKS) },
                    onOpenProfile = { navController.navigateBottom(Routes.PROFILE) }
                )
            }
            composable(Routes.BOOKMARKS) {
                BookmarksRoute(
                    onOpenArticle = { navController.navigate(Routes.article(it)) },
                    onOpenNews = { navController.navigateBottom(Routes.NEWS) },
                    onOpenProfile = { navController.navigateBottom(Routes.PROFILE) }
                )
            }
            composable(Routes.PROFILE) {
                ProfileRoute(
                    onOpenNews = { navController.navigateBottom(Routes.NEWS) },
                    onOpenBookmarks = { navController.navigateBottom(Routes.BOOKMARKS) },
                    onLoggedOut = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable(
                route = Routes.ARTICLE,
                arguments = listOf(navArgument(Routes.ARTICLE_ID) { type = NavType.StringType })
            ) {
                ArticleRoute(onBack = { navController.popBackStack() })
            }
        }
    }
}

private fun NavHostController.navigateToMain() {
    navigate(Routes.NEWS) {
        popUpTo(graph.findStartDestination().id) { inclusive = true }
        launchSingleTop = true
    }
}

private fun NavHostController.navigateBottom(route: String) {
    navigate(route) {
        popUpTo(Routes.NEWS) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
