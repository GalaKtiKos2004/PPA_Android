package com.example.jsonposts.data.remote

import com.example.jsonposts.data.remote.dto.PostDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

const val JSON_PLACEHOLDER_BASE_URL = "https://jsonplaceholder.typicode.com/"

interface JsonPlaceholderApi {

    @GET("posts")
    suspend fun getPosts(): List<PostDto>

    @GET("posts")
    suspend fun getPostsByUser(@Query("userId") userId: Int): List<PostDto>

    @GET("posts/{id}")
    suspend fun getPost(@Path("id") id: Int): PostDto
}
