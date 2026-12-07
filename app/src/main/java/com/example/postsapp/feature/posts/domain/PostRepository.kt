package com.example.postsapp.feature.posts.domain

import com.example.postsapp.core.error.AppResult

interface PostRepository {
    suspend fun getPosts(page: Int, limit: Int): AppResult<PostsPage>
    suspend fun getPostById(id: Int): AppResult<Post>
}