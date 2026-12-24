package com.example.ui

data class ExplorePost(
    val id: String,
    val mediaUrl: String,
    val thumbnailUrl: String = "",
    val isVideo: Boolean = true,
    val isCarousel: Boolean = false,
    val heightRatio: Float = 1.35f,
    val caption: String = "",
    val viewsCount: Int = 0,
    val creatorUsername: String = "User",
    val creatorAvatarUrl: String = ""
)
