package com.velotube.app.data.models

data class VideoItem(
    val id: String,
    val url: String,
    val title: String,
    val channelName: String,
    val channelUrl: String,
    val channelAvatarUrl: String?,
    val thumbnailUrl: String,
    val durationSeconds: Long,
    val viewCount: Long,
    val uploadedText: String
)

data class StreamQualityOption(
    val label: String,
    val url: String,
    val isVideoOnly: Boolean
)

data class SponsorSegment(
    val category: String,
    val startSeconds: Double,
    val endSeconds: Double
)

data class StreamDetail(
    val id: String,
    val url: String,
    val title: String,
    val description: String,
    val channelName: String,
    val channelUrl: String,
    val channelAvatarUrl: String?,
    val subscriberCount: Long,
    val thumbnailUrl: String,
    val viewCount: Long,
    val likeCount: Long,
    val bestVideoUrl: String?,
    val bestAudioUrl: String?,
    val hlsUrl: String?,
    val qualityOptions: List<StreamQualityOption>,
    val relatedVideos: List<VideoItem>,
    val sponsorSegments: List<SponsorSegment> = emptyList()
)

fun formatDuration(seconds: Long): String {
    if (seconds <= 0L) return "LIVE"
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return if (h > 0) String.format("%d:%02d:%02d", h, m, s)
    else String.format("%d:%02d", m, s)
}

fun formatViews(count: Long): String {
    if (count < 0) return ""
    return when {
        count >= 1_000_000 -> String.format("%.1f jt x ditonton", count / 1_000_000.0)
        count >= 1_000 -> String.format("%d rb x ditonton", count / 1_000)
        else -> "$count x ditonton"
    }
}
