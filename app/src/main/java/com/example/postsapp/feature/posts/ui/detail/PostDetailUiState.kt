package com.example.postsapp.feature.posts.ui.detail

import com.example.postsapp.core.error.AppError
import com.example.postsapp.feature.posts.domain.Post

sealed interface PostDetailUiState {
    data object Loading : PostDetailUiState
    data class Content(val post: Post) : PostDetailUiState
    data class Error(val error: AppError) : PostDetailUiState
}