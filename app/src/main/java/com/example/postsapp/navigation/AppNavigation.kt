package com.example.postsapp.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.postsapp.feature.posts.ui.detail.PostDetailScreen
import com.example.postsapp.feature.posts.ui.detail.PostDetailViewModel
import com.example.postsapp.feature.posts.ui.list.PostsScreen
import com.example.postsapp.feature.posts.ui.list.PostsViewModel

@Composable
fun AppNavigation() {
    val backStack = rememberNavBackStack(PostsListKey)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<PostsListKey> {
                val viewModel = hiltViewModel<PostsViewModel>()
                PostsScreen(
                    viewModel = viewModel,
                    onPostClick = { postId ->
                        val target = PostDetailKey(postId)
                        if (backStack.lastOrNull() != target) {
                            backStack.add(target)
                        }
                    },
                )
            }
            entry<PostDetailKey> { key ->
                val viewModel = hiltViewModel<PostDetailViewModel, PostDetailViewModel.Factory>(
                    creationCallback = { factory -> factory.create(key.postId) },
                )
                PostDetailScreen(
                    viewModel = viewModel,
                    onBackClick = { backStack.removeLastOrNull() },
                )
            }
        },
    )
}