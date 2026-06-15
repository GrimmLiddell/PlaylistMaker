package com.example.playlistmaker.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.playlistmaker.domain.repository.PlaylistsRepository
import com.example.playlistmaker.domain.repository.SearchHistoryRepository
import com.example.playlistmaker.domain.repository.TracksRepository
import com.example.playlistmaker.ui.favorites.FavoritesScreen
import com.example.playlistmaker.ui.favorites.FavoritesViewModel
import com.example.playlistmaker.ui.main.MainScreen
import com.example.playlistmaker.ui.playlists.CreatePlaylistScreen
import com.example.playlistmaker.ui.playlists.PlaylistScreen
import com.example.playlistmaker.ui.playlists.PlaylistViewModel
import com.example.playlistmaker.ui.playlists.PlaylistsScreen
import com.example.playlistmaker.ui.playlists.PlaylistsViewModel
import com.example.playlistmaker.ui.search.SearchScreen
import com.example.playlistmaker.ui.search.SearchViewModel
import com.example.playlistmaker.ui.settings.SettingsScreen
import com.example.playlistmaker.ui.track.TrackDetailsScreen
import com.example.playlistmaker.ui.track.TrackDetailsViewModel

@Composable
fun PlaylistHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    tracksRepository: TracksRepository,
    playlistsRepository: PlaylistsRepository,
    searchHistoryRepository: SearchHistoryRepository
) {
    fun navigateTo(destination: Destination) {
        navController.navigate(destination.name)
    }

    NavHost(
        navController = navController,
        startDestination = Destination.MAIN.name,
        modifier = modifier
    ) {
        composable(Destination.MAIN.name) {
            MainScreen(
                onSearchClick = { navigateTo(Destination.SEARCH) },
                onPlaylistsClick = { navigateTo(Destination.PLAYLISTS) },
                onFavoritesClick = { navigateTo(Destination.FAVORITES) },
                onSettingsClick = { navigateTo(Destination.SETTINGS) }
            )
        }

        composable(Destination.SEARCH.name) {
            val searchViewModel: SearchViewModel = viewModel(
                factory = SearchViewModel.factory(
                    tracksRepository = tracksRepository,
                    searchHistoryRepository = searchHistoryRepository
                )
            )

            SearchScreen(
                viewModel = searchViewModel,
                onBackClick = { navController.popBackStack() },
                onTrackClick = { track ->
                    navController.navigate("${Destination.TRACK_DETAILS.name}/${track.id}")
                }
            )
        }

        composable(
            route = "${Destination.TRACK_DETAILS.name}/{trackId}",
            arguments = listOf(
                navArgument("trackId") {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->
            val trackId = backStackEntry.arguments?.getLong("trackId") ?: 0L

            val trackDetailsViewModel: TrackDetailsViewModel = viewModel(
                factory = TrackDetailsViewModel.factory(
                    trackId = trackId,
                    tracksRepository = tracksRepository,
                    playlistsRepository = playlistsRepository
                )
            )

            TrackDetailsScreen(
                viewModel = trackDetailsViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Destination.PLAYLISTS.name) {
            val playlistsViewModel: PlaylistsViewModel = viewModel(
                factory = PlaylistsViewModel.factory(playlistsRepository)
            )

            PlaylistsScreen(
                viewModel = playlistsViewModel,
                onBackClick = { navController.popBackStack() },
                onCreatePlaylistClick = {
                    navigateTo(Destination.CREATE_PLAYLIST)
                },
                onPlaylistClick = { playlistId ->
                    navController.navigate("${Destination.PLAYLIST_DETAILS.name}/$playlistId")
                }
            )
        }

        composable(Destination.CREATE_PLAYLIST.name) {
            val playlistsViewModel: PlaylistsViewModel = viewModel(
                factory = PlaylistsViewModel.factory(playlistsRepository)
            )

            CreatePlaylistScreen(
                onBackClick = { navController.popBackStack() },
                onSaveClick = { name, description ->
                    playlistsViewModel.createPlaylist(
                        name = name,
                        description = description,
                        onCreated = {
                            navController.popBackStack()
                        }
                    )
                }
            )
        }

        composable(
            route = "${Destination.PLAYLIST_DETAILS.name}/{playlistId}",
            arguments = listOf(
                navArgument("playlistId") {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->
            val playlistId = backStackEntry.arguments?.getLong("playlistId") ?: 0L

            val playlistViewModel: PlaylistViewModel = viewModel(
                factory = PlaylistViewModel.factory(
                    playlistId = playlistId,
                    playlistsRepository = playlistsRepository,
                    tracksRepository = tracksRepository
                )
            )

            PlaylistScreen(
                viewModel = playlistViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Destination.FAVORITES.name) {
            val favoritesViewModel: FavoritesViewModel = viewModel(
                factory = FavoritesViewModel.factory(tracksRepository)
            )

            FavoritesScreen(
                viewModel = favoritesViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Destination.SETTINGS.name) {
            SettingsScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}