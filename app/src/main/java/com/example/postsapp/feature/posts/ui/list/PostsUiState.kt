package com.example.postsapp.feature.posts.ui.list

import com.example.postsapp.core.error.AppError
import com.example.postsapp.feature.posts.domain.Post

sealed interface PostsUiState {
    data object Loading : PostsUiState

    data class Content(
        val posts: List<Post>,
        val hasMore: Boolean = true,
        val isRefreshing: Boolean = false,
        val isLoadingMore: Boolean = false,
        val appendError: AppError? = null,
        val refreshError: AppError? = null,
    ) : PostsUiState

    data class Error(val error: AppError) : PostsUiState
}