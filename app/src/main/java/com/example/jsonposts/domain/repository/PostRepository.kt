package com.example.jsonposts.domain.repository

import com.example.jsonposts.domain.model.Post
import com.example.jsonposts.domain.model.PostDetail

interface PostRepository {
    suspend fun getPosts(): Result<List<Post>>
    suspend fun getPostsByUser(userId: Int): Result<List<Post>>
    suspend fun getPost(id: Int): Result<PostDetail>
}
