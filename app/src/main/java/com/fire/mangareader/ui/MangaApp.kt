package com.fire.mangareader.ui

import androidx.compose.animation.AnimatedNavHost
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontal
import androidx.compose.animation.slideOutHorizontal
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomNavigation
import androidx.compose.material3.BottomNavigationItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.fire.mangareader.model.Chapter
import com.fire.mangareader.model.MangaDetails
import com.fire.mangareader.model.MangaItem
import com.fire.mangareader.model.MangaSourceId
import com.fire.mangareader.ui.components.CloudflareResolverDialog
import com.fire.mangareader.ui.screens.DetailsScreen
import com.fire.mangareader.ui.screens.FavoritesScreen
import com.fire.mangareader.ui.screens.HomeScreen
import com.fire.mangareader.ui.screens.ReaderScreen
import com.fire.mangareader.ui.screens.SettingsScreen
import com.fire.mangareader.ui.theme.MaterialTheme
import com.fire.mangareader.ui.theme.PrimaryRed
import com.fire.mangareader.ui.theme.TextSecondary
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Settings

object Destinations {
    const val HOME = "home"
    const val DETAILS = "details"
    const val READER = "reader"
    const val FAVORITES = "favorites"
    const val SETTINGS = "settings"
}

@Composable
fun MangaApp(viewModel: MangaViewModel) {
    val navController = rememberNavController()
    var selectedManga by remember { mutableStateOf<MangaItem?>(null) }
    var currentMangaDetails by remember { mutableStateOf<MangaDetails?>(null) }
    var selectedChapter by remember { mutableStateOf<Chapter?>(null) }

    val cloudflareUrl by viewModel.cloudflareTargetUrl.collectAsState()
    val selectedSource by viewModel.selectedSource.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomNav = currentRoute != Destinations.READER && currentRoute != Destinations.DETAILS

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            bottomBar = {
                if (showBottomNav) {
                    BottomNavigation(
                        backgroundColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        BottomNavigationItem(
                            icon = { Icon(imageVector = Icons.Default.Home, contentDescription = null) },
                            label = { Text("الرئيسية") },
                            selected = currentRoute == Destinations.HOME,
                            onClick = {
                                navController.popBackStack(Destinations.HOME) { inclusive = false }
                                navController.navigate(Destinations.HOME) {
                                    popUpTo(Destinations.HOME) { inclusive = true }
                                }
                            },
                            colors = androidx.compose.material3.BottomNavigationDefaults.colors(
                                selectedContainerColor = PrimaryRed.copy(alpha = 0.15f),
                                selectedIconColor = PrimaryRed,
                                selectedLabelColor = PrimaryRed,
                                unselectedIconColor = TextSecondary,
                                unselectedLabelColor = TextSecondary
                            )
                        )
                        BottomNavigationItem(
                            icon = { Icon(imageVector = Icons.Default.Bookmark, contentDescription = null) },
                            label = { Text("المفضلة") },
                            selected = currentRoute == Destinations.FAVORITES,
                            onClick = {
                                navController.popBackStack(Destinations.FAVORITES) { inclusive = false }
                                navController.navigate(Destinations.FAVORITES) {
                                    popUpTo(Destinations.FAVORITES) { inclusive = true }
                                }
                            },
                            colors = androidx.compose.material3.BottomNavigationDefaults.colors(
                                selectedContainerColor = PrimaryRed.copy(alpha = 0.15f),
                                selectedIconColor = PrimaryRed,
                                selectedLabelColor = PrimaryRed,
                                unselectedIconColor = TextSecondary,
                                unselectedLabelColor = TextSecondary
                            )
                        )
                        BottomNavigationItem(
                            icon = { Icon(imageVector = Icons.Default.Settings, contentDescription = null) },
                            label = { Text("الإعدادات") },
                            selected = currentRoute == Destinations.SETTINGS,
                            onClick = {
                                navController.popBackStack(Destinations.SETTINGS) { inclusive = false }
                                navController.navigate(Destinations.SETTINGS) {
                                    popUpTo(Destinations.SETTINGS) { inclusive = true }
                                }
                            },
                            colors = androidx.compose.material3.BottomNavigationDefaults.colors(
                                selectedContainerColor = PrimaryRed.copy(alpha = 0.15f),
                                selectedIconColor = PrimaryRed,
                                selectedLabelColor = PrimaryRed,
                                unselectedIconColor = TextSecondary,
                                unselectedLabelColor = TextSecondary
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            AnimatedNavHost(
                navController = navController,
                startDestination = Destinations.HOME,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                enterTransition = { fadeIn(animationSpec = slideInHorizontal(initialOffsetX = { it })) },
                exitTransition = { fadeOut(animationSpec = slideOutHorizontal(targetOffsetX = { it })) }
            ) {
                composable(Destinations.HOME) {
                    HomeScreen(
                        viewModel = viewModel,
                        onMangaClick = { manga ->
                            selectedManga = manga
                            viewModel.loadMangaDetails(manga)
                            navController.navigate(Destinations.DETAILS)
                        },
                        onBack = { /* في الشاشة الرئيسية لا نخرج عند الرجوع */ }
                    )
                }

                composable(Destinations.DETAILS) {
                    val manga = selectedManga
                    if (manga != null) {
                        DetailsScreen(
                            manga = manga,
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            onMangaClick = { m ->
                                selectedManga = m
                                viewModel.loadMangaDetails(m)
                            },
                            onChapterClick = { chapter, details ->
                                selectedChapter = chapter
                                currentMangaDetails = details
                                viewModel.loadChapterPages(chapter, details)
                                navController.navigate(Destinations.READER)
                            }
                        )
                    }
                }

                composable(Destinations.READER) {
                    val manga = currentMangaDetails
                    val chapter = selectedChapter
                    if (manga != null && chapter != null) {
                        ReaderScreen(
                            manga = manga,
                            initialChapter = chapter,
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }

                composable(Destinations.FAVORITES) {
                    FavoritesScreen(
                        viewModel = viewModel,
                        onBack = { /* في الشاشة الرئيسية لا نخرج عند الرجوع */ },
                        onMangaClick = { manga ->
                            selectedManga = manga
                            viewModel.loadMangaDetails(manga)
                            navController.navigate(Destinations.DETAILS)
                        }
                    )
                }

                composable(Destinations.SETTINGS) {
                    SettingsScreen(
                        viewModel = viewModel,
                        onBack = { /* في الإعدادات لا نخرج عند الرجوع */ },
                        onSourceChanged = { source ->
                            viewModel.setSelectedSource(source)
                            // العودة إلى الرئيسية بعد تغيير المصدر
                            navController.popBackStack(Destinations.HOME) { inclusive = false }
                            navController.navigate(Destinations.HOME) {
                                popUpTo(Destinations.HOME) { inclusive = true }
                            }
                        }
                    )
                }
            }

            // حوار Cloudflare عالمي
            cloudflareUrl?.let { url ->
                CloudflareResolverDialog(
                    targetUrl = url,
                    onSuccess = { viewModel.onCloudflareResolved() },
                    onDismiss = { viewModel.dismissCloudflare() }
                )
            }
        }
    }
}
