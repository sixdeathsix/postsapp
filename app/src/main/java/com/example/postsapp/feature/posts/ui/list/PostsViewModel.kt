package com.example.postsapp.feature.posts.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.postsapp.core.error.AppResult
import com.example.postsapp.feature.posts.domain.PostRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PostsViewModel @Inject constructor(
    private val repository: PostRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<PostsUiState>(PostsUiState.Loading)
    val uiState: StateFlow<PostsUiState> = _uiState.asStateFlow()

    private var currentPage = 0
    private var loadJob: Job? = null

    init {
        loadPosts()
    }

    fun loadPosts() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = PostsUiState.Loading
            when (val result = repository.getPosts(page = 1, limit = PAGE_SIZE)) {
                is AppResult.Success -> {
                    currentPage = 1
                    _uiState.value = PostsUiState.Content(
                        posts = result.data.items,
                        hasMore = result.data.hasMore,
                    )
                }
                is AppResult.Error -> {
                    _uiState.value = PostsUiState.Error(result.error)
                }
            }
        }
    }

    fun refreshPosts() {
        val current = _uiState.value as? PostsUiState.Content ?: return
        if (current.isRefreshing) return

        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { state ->
                if (state is PostsUiState.Content) {
                    state.copy(
                        isRefreshing = true,
                        isLoadingMore = false,
                        appendError = null,
                        refreshError = null,
                    )
                } else {
                    state
                }
            }

            when (val result = repository.getPosts(page = 1, limit = PAGE_SIZE)) {
                is AppResult.Success -> {
                    currentPage = 1
                    _uiState.value = PostsUiState.Content(
                        posts = result.data.items,
                        hasMore = result.data.hasMore,
                    )
                }
                is AppResult.Error -> {
                    _uiState.update { state ->
                        if (state is PostsUiState.Content) {
                            state.copy(
                                isRefreshing = false,
                                refreshError = result.error,
                            )
                        } else {
                            state
                        }
                    }
                }
            }
        }
    }

    fun loadNextPage() {
        val current = _uiState.value as? PostsUiState.Content ?: return
        if (
            current.isRefreshing ||
            current.isLoadingMore ||
            !current.hasMore ||
            current.appendError != null
        ) {
            return
        }

        val nextPage = currentPage + 1
        loadJob = viewModelScope.launch {
            _uiState.update { state ->
                if (state is PostsUiState.Content) {
                    state.copy(isLoadingMore = true, appendError = null)
                } else {
                    state
                }
            }

            when (val result = repository.getPosts(page = nextPage, limit = PAGE_SIZE)) {
                is AppResult.Success -> {
                    currentPage = nextPage
                    _uiState.update { state ->
                        if (state is PostsUiState.Content) {
                            state.copy(
                                posts = (state.posts + result.data.items).distinctBy { it.id },
                                hasMore = result.data.hasMore,
                                isLoadingMore = false,
                            )
                        } else {
                            state
                        }
                    }
                }
                is AppResult.Error -> {
                    _uiState.update { state ->
                        if (state is PostsUiState.Content) {
                            state.copy(
                                isLoadingMore = false,
                                appendError = result.error,
                            )
                        } else {
                            state
                        }
                    }
                }
            }
        }
    }

    fun retryNextPage() {
        _uiState.update { state ->
            if (state is PostsUiState.Content) {
                state.copy(appendError = null)
            } else {
                state
            }
        }
        loadNextPage()
    }

    fun clearRefreshError() {
        _uiState.update { state ->
            if (state is PostsUiState.Content) {
                state.copy(refreshError = null)
            } else {
                state
            }
        }
    }

    companion object {
        private const val PAGE_SIZE = 10
    }
}