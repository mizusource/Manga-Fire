package com.fire.mangareader.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavController
import androidx.navigation.rememberNavController
import com.fire.mangareader.model.MangaItem
import com.fire.mangareader.ui.screens.HomeScreen
import com.fire.mangareader.ui.screens.DetailsScreen
import com.fire.mangareader.ui.screens.ReaderScreen
import com.fire.mangareader.ui.screens.SettingsScreen
import com.fire.mangareader.ui.MangaViewModel
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

object Destinations {
    const val HOME = "home"
    const val DETAILS = "details"
    const val READER = "reader"
    const val FAVORITES = "favorites"
    const val SETTINGS = "settings"
}

@Composable
fun MangaApp(viewModel: MangaViewModel, navController: NavController = rememberNavController()) {
    val selectedManga by remember { mutableStateOf<MangaItem?>(null) }
    var currentMangaDetails by remember { mutableStateOf<MangaDetails?>(null) }
    var selectedChapter by remember { mutableStateOf<Chapter?>(null) }

    val cloudflareUrl by viewModel.cloudflareTargetUrl.collectAsState()
    val selectedSource by viewModel.selectedSource.collectAsState()

    NavHost(
        navController = navController,
        startDestination = Destinations.HOME,
        modifier = Modifier.fillMaxSize()
    ) {
        composable(Destinations.HOME) {
            HomeScreen(
                viewModel = viewModel,
                onMangaClick = { manga ->
                    selectedManga = manga
                    viewModel.loadMangaDetails(manga)
                    navController.navigate(Destinations.DETAILS)
                }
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
            // Simple favorites placeholder
            Box(modifier = Modifier.fillMaxSize()) {
                Text(
                    text = "قائمتك المفضلة",
                    style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }
        }
    }
}
