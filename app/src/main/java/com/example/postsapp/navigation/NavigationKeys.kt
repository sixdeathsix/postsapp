package com.example.postsapp.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object PostsListKey : NavKey

@Serializable
data class PostDetailKey(val postId: Int) : NavKey