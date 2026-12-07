package com.example.postsapp.feature.posts.data.remote

import com.example.postsapp.feature.posts.domain.Post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PostDto(
    @SerialName("id") val id: Int,
    @SerialName("userId") val userId: Int,
    @SerialName("title") val title: String,
    @SerialName("body") val body: String,
)

fun PostDto.toDomain(): Post = Post(
    id = id,
    userId = userId,
    title = title.trim(),
    body = body.trim(),
)