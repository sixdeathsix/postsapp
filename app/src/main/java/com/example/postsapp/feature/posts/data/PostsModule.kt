package com.example.postsapp.feature.posts.data

import com.example.postsapp.feature.posts.data.remote.PostApi
import com.example.postsapp.feature.posts.data.repository.PostRepositoryImpl
import com.example.postsapp.feature.posts.domain.PostRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class PostsModule {

    @Binds
    @Singleton
    abstract fun bindPostRepository(impl: PostRepositoryImpl): PostRepository

    companion object {
        @Provides
        @Singleton
        fun providePostApi(retrofit: Retrofit): PostApi =
            retrofit.create(PostApi::class.java)
    }
}