package com.example.postsapp.feature.posts.domain

data class PostsPage(
    val items: List<Post>,
    val hasMore: Boolean,
)