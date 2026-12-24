package com.example.ui

private val isVideoUriCache = java.util.concurrent.ConcurrentHashMap<String, Boolean>()

fun isVideoUri(context: android.content.Context, uri: android.net.Uri): Boolean {
    val cacheKey = uri.toString()
    isVideoUriCache[cacheKey]?.let { return it }
    val mimeType = try { context.contentResolver.getType(uri) } catch (_: Exception) { null } ?: ""
    val result = when {
        mimeType.startsWith("video/") -> true
        mimeType.startsWith("image/") -> false
        else -> {
            val uriStr = cacheKey.lowercase()
            if (uriStr.endsWith(".jpg") || uriStr.endsWith(".jpeg") || uriStr.endsWith(".png") || uriStr.endsWith(".webp") || uriStr.endsWith(".gif")) {
                false
            } else if (uriStr.endsWith(".mp4") || uriStr.endsWith(".mov") || uriStr.endsWith(".mkv") || uriStr.endsWith(".webm") || uriStr.endsWith(".3gp")) {
                true
            } else {
                var imgDetected = false
                try {
                    val opts = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    if (uri.scheme == "file" && uri.path != null) {
                        android.graphics.BitmapFactory.decodeFile(uri.path, opts)
                    } else {
                        context.contentResolver.openInputStream(uri)?.use { stream ->
                            android.graphics.BitmapFactory.decodeStream(stream, null, opts)
                        }
                    }
                    if (opts.outWidth > 0 && opts.outHeight > 0 && !opts.outMimeType.isNullOrBlank()) {
                        imgDetected = true
                    }
                } catch (_: Exception) {}
                if (imgDetected) {
                    false
                } else {
                    try {
                        val retriever = android.media.MediaMetadataRetriever()
                        if (uri.scheme == "file" && uri.path != null) {
                            retriever.setDataSource(uri.path)
                        } else {
                            retriever.setDataSource(context, uri)
                        }
                        val hasVideo = retriever.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_HAS_VIDEO)
                        retriever.release()
                        hasVideo == "yes"
                    } catch (_: Exception) {
                        uriStr.contains("video")
                    }
                }
            }
        }
    }
    if (isVideoUriCache.size > 128) isVideoUriCache.clear()
    isVideoUriCache[cacheKey] = result
    return result
}
