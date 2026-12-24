package com.example.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp

@Composable
fun ChatUserAvatar(
    userId: String,
    avatarUrl: String?,
    username: String,
    displayName: String = "",
    size: Dp,
    modifier: Modifier = Modifier,
    onOpenProfile: (() -> Unit)? = null,
    enableStoryTap: Boolean = true
) {
    com.example.ui.components.StoryAvatar(
        userId = userId,
        size = size,
        avatarUrl = avatarUrl,
        username = username,
        displayName = displayName,
        enableStoryTap = enableStoryTap,
        onOpenProfile = onOpenProfile,
        modifier = modifier
    )
}
