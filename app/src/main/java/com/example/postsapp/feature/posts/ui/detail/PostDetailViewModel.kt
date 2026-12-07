package com.example.postsapp.feature.posts.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.postsapp.core.error.AppResult
import com.example.postsapp.feature.posts.domain.PostRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = PostDetailViewModel.Factory::class)
class PostDetailViewModel @AssistedInject constructor(
    @Assisted private val postId: Int,
    private val repository: PostRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<PostDetailUiState>(PostDetailUiState.Loading)
    val uiState: StateFlow<PostDetailUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadPost()
    }

    fun loadPost() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = PostDetailUiState.Loading
            _uiState.value = when (val result = repository.getPostById(postId)) {
                is AppResult.Success -> PostDetailUiState.Content(result.data)
                is AppResult.Error -> PostDetailUiState.Error(result.error)
            }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(postId: Int): PostDetailViewModel
    }
}