package com.example.ui

data class Notification(
    val id: String,
    val type: NotificationType,
    val username: String,
    val userId: String = "",
    val avatarUrl: String,
    val content: String,
    val time: String,
    val isRead: Boolean = false,
    val postId: String? = null,
    val storyId: String? = null,
    val channelId: String? = null,
    val commentId: String? = null,
    val contentType: String? = null,
    val postThumbnail: String? = null,
    val timestamp: String = "",
    val timestampMillis: Long = 0L
)

enum class NotificationType {
    LIKE, COMMENT, FOLLOW, MENTION, REPLY, SHARE, STORY, STORY_MENTION, VERIFICATION, COLLABORATION_REQUEST, COLLABORATION_ACCEPTED, COLLABORATION_DECLINED, COLLABORATION_REMOVED, NEW_POST, CHANNEL_UPDATE, MESSAGE, FOLLOW_REQUEST, FOLLOW_ACCEPTED, LIVE, NOTE_REPLY
}
