package com.example.postsapp.feature.posts.data.repository

import com.example.postsapp.core.error.AppResult
import com.example.postsapp.core.network.safeApiCall
import com.example.postsapp.feature.posts.data.remote.PostApi
import com.example.postsapp.feature.posts.data.remote.toDomain
import com.example.postsapp.feature.posts.domain.Post
import com.example.postsapp.feature.posts.domain.PostRepository
import com.example.postsapp.feature.posts.domain.PostsPage
import retrofit2.HttpException
import javax.inject.Inject

class PostRepositoryImpl @Inject constructor(
    private val api: PostApi,
) : PostRepository {

    override suspend fun getPosts(page: Int, limit: Int): AppResult<PostsPage> = safeApiCall {
        val response = api.getPosts(page = page, limit = limit)
        if (!response.isSuccessful) {
            throw HttpException(response)
        }

        val items = response.body().orEmpty().map { it.toDomain() }
        val totalCount = response.headers()["X-Total-Count"]?.toIntOrNull()
        val hasMore = if (totalCount != null) {
            page * limit < totalCount
        } else {
            items.size >= limit
        }

        PostsPage(
            items = items,
            hasMore = hasMore,
        )
    }

    override suspend fun getPostById(id: Int): AppResult<Post> = safeApiCall {
        api.getPostById(id).toDomain()
    }
}