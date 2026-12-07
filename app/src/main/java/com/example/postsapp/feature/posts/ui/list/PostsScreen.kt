package com.example.postsapp.feature.posts.ui.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.postsapp.core.error.AppError
import com.example.postsapp.core.ui.components.ErrorView
import com.example.postsapp.core.ui.components.LoadingView
import com.example.postsapp.core.ui.components.toUserMessage
import com.example.postsapp.feature.posts.domain.Post

private const val PREFETCH_DISTANCE = 2

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostsScreen(
    viewModel: PostsViewModel,
    onPostClick: (Int) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val refreshError = (uiState as? PostsUiState.Content)?.refreshError
    LaunchedEffect(refreshError) {
        if (refreshError != null) {
            snackbarHostState.showSnackbar(refreshError.toUserMessage())
            viewModel.clearRefreshError()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(text = "Публикации") })
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        when (val state = uiState) {
            PostsUiState.Loading -> LoadingView(modifier = Modifier.padding(innerPadding))
            is PostsUiState.Error -> ErrorView(
                error = state.error,
                onRetry = viewModel::loadPosts,
                modifier = Modifier.padding(innerPadding),
            )
            is PostsUiState.Content -> PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = viewModel::refreshPosts,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                PostsList(
                    state = state,
                    onPostClick = onPostClick,
                    onLoadMore = viewModel::loadNextPage,
                    onRetryNextPage = viewModel::retryNextPage,
                )
            }
        }
    }
}

@Composable
private fun PostsList(
    state: PostsUiState.Content,
    onPostClick: (Int) -> Unit,
    onLoadMore: () -> Unit,
    onRetryNextPage: () -> Unit,
) {
    val listState = rememberLazyListState()

    val shouldLoadMore by remember(listState) {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            val lastVisibleIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index
                ?: return@derivedStateOf false
            totalItems > 0 && lastVisibleIndex >= totalItems - PREFETCH_DISTANCE
        }
    }

    LaunchedEffect(shouldLoadMore, state.hasMore, state.isLoadingMore, state.appendError) {
        if (
            shouldLoadMore &&
            state.hasMore &&
            !state.isLoadingMore &&
            state.appendError == null
        ) {
            onLoadMore()
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 8.dp,
            bottom = 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (state.posts.isEmpty()) {
            item(key = "empty_state", contentType = "empty_state") {
                Box(
                    modifier = Modifier
                        .fillParentMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Список публикаций пуст",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            items(
                items = state.posts,
                key = { it.id },
                contentType = { "post" },
            ) { post ->
                PostCard(
                    post = post,
                    onClick = { onPostClick(post.id) },
                )
            }

            when {
                state.isLoadingMore -> {
                    item(key = "loading_footer", contentType = "loading_footer") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(28.dp),
                                strokeWidth = 2.5.dp,
                            )
                        }
                    }
                }
                state.appendError != null -> {
                    item(key = "error_footer", contentType = "error_footer") {
                        AppendErrorFooter(
                            error = state.appendError,
                            onRetry = onRetryNextPage,
                        )
                    }
                }
                !state.hasMore -> {
                    item(key = "end_footer", contentType = "end_footer") {
                        Text(
                            text = "Показаны все публикации",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppendErrorFooter(
    error: AppError,
    onRetry: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = error.toUserMessage(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(onClick = onRetry) {
            Text(text = "Загрузить ещё")
        }
    }
}

@Composable
private fun PostCard(
    post: Post,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = post.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = post.body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}