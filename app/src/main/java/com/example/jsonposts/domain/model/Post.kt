package com.example.jsonposts.domain.model

data class Post(
    val id: Int,
    val userId: Int,
    val title: String,
    val preview: String
)
