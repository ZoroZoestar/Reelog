package com.kelompok3.reelog.ui.screens.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewModelScope
import com.kelompok3.reelog.BuildConfig
import com.kelompok3.reelog.core.NetworkResult
import com.kelompok3.reelog.core.SessionManager
import com.kelompok3.reelog.data.repository.MovieRepository
import com.kelompok3.reelog.domain.model.Movie
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

import com.kelompok3.reelog.core.NetworkModule

enum class ExploreCategory(val label: String, val sectionTitle: String) {
    TRENDING(label = "Trending", sectionTitle = "Trending minggu ini"),
    POPULAR(label = "Populer", sectionTitle = "Film populer"),
    NOW_PLAYING(label = "Terbaru", sectionTitle = "Sedang tayang"),
    INDONESIA(label = "Indonesia", sectionTitle = "Film Indonesia")
}

data class ExploreUiState(
    val userName: String = "Pengguna",
    val selectedCategory: ExploreCategory = ExploreCategory.TRENDING,
    val movies: List<Movie> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val isTmdbApiKeyMissing: Boolean = NetworkModule.sanitizeConfigString(BuildConfig.TMDB_API_KEY).isBlank(),
    val searchQuery: String = "",
    val searchResults: List<Movie> = emptyList(),
    val isSearching: Boolean = false,
    val searchErrorMessage: String? = null,
    val hasSearched: Boolean = false
)

class ExploreViewModel(
    private val movieRepository: MovieRepository,
    private val sessionManager: SessionManager,
    isTmdbApiKeyMissing: Boolean = NetworkModule.sanitizeConfigString(BuildConfig.TMDB_API_KEY).isBlank()
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ExploreUiState(isTmdbApiKeyMissing = isTmdbApiKeyMissing)
    )
    val uiState: StateFlow<ExploreUiState> = _uiState.asStateFlow()

    private var categoryJob: Job? = null
    private var searchJob: Job? = null

    init {
        observeUserSession()
        loadMovies(category = ExploreCategory.TRENDING, isRefresh = false)
    }

    private fun observeUserSession() {
        viewModelScope.launch {
            sessionManager.sessionFlow.collect { session ->
                val resolvedName = session.userName.trim().ifBlank { "Pengguna" }
                _uiState.update { it.copy(userName = resolvedName) }
            }
        }
    }

    fun selectCategory(category: ExploreCategory) {
        if (_uiState.value.selectedCategory == category && _uiState.value.movies.isNotEmpty()) {
            return
        }
        _uiState.update { it.copy(selectedCategory = category) }
        loadMovies(category = category, isRefresh = false)
    }

    fun refreshMovies() {
        loadMovies(category = _uiState.value.selectedCategory, isRefresh = true)
    }

    fun retryLoadMovies() {
        loadMovies(category = _uiState.value.selectedCategory, isRefresh = false)
    }

    private fun loadMovies(category: ExploreCategory, isRefresh: Boolean) {
        categoryJob?.cancel()
        categoryJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = !isRefresh,
                    isRefreshing = isRefresh,
                    errorMessage = null
                )
            }

            val result = when (category) {
                ExploreCategory.TRENDING -> movieRepository.getTrendingMovies()
                ExploreCategory.POPULAR -> movieRepository.getPopularMovies()
                ExploreCategory.NOW_PLAYING -> movieRepository.getNowPlayingMovies()
                ExploreCategory.INDONESIA -> movieRepository.getIndonesianMovies()
            }

            when (result) {
                is NetworkResult.Success -> {
                    _uiState.update {
                        it.copy(
                            movies = result.data,
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = null
                        )
                    }
                }
                is NetworkResult.Error -> {
                    _uiState.update { state ->
                        val message = if (state.isTmdbApiKeyMissing) {
                            "TMDB API key belum diisi di local.properties. Tambahkan TMDB_API_KEY untuk memuat daftar film."
                        } else {
                            result.message
                        }
                        state.copy(
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = message
                        )
                    }
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query, searchErrorMessage = null) }
        searchJob?.cancel()

        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            _uiState.update {
                it.copy(
                    searchResults = emptyList(),
                    isSearching = false,
                    searchErrorMessage = null,
                    hasSearched = false
                )
            }
            return
        }

        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            executeSearch(trimmed)
        }
    }

    fun retrySearch() {
        val trimmed = _uiState.value.searchQuery.trim()
        if (trimmed.isEmpty()) return
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            executeSearch(trimmed)
        }
    }

    fun clearSearch() {
        searchJob?.cancel()
        _uiState.update {
            it.copy(
                searchQuery = "",
                searchResults = emptyList(),
                isSearching = false,
                searchErrorMessage = null,
                hasSearched = false
            )
        }
    }

    private suspend fun executeSearch(query: String) {
        _uiState.update { it.copy(isSearching = true, searchErrorMessage = null) }
        when (val result = movieRepository.searchMovies(query)) {
            is NetworkResult.Success -> {
                _uiState.update {
                    it.copy(
                        searchResults = result.data,
                        isSearching = false,
                        searchErrorMessage = null,
                        hasSearched = true
                    )
                }
            }
            is NetworkResult.Error -> {
                _uiState.update { state ->
                    val message = if (state.isTmdbApiKeyMissing) {
                        "TMDB API key belum diisi di local.properties."
                    } else {
                        result.message
                    }
                    state.copy(
                        isSearching = false,
                        searchErrorMessage = message,
                        hasSearched = true
                    )
                }
            }
        }
    }

    companion object {
        private const val SEARCH_DEBOUNCE_MS = 380L

        fun factory(
            movieRepository: MovieRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(ExploreViewModel::class.java)) {
                    return ExploreViewModel(movieRepository, sessionManager) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }

            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                if (modelClass.isAssignableFrom(ExploreViewModel::class.java)) {
                    return ExploreViewModel(movieRepository, sessionManager) as T
                }
                return super.create(modelClass, extras)
            }
        }
    }
}
