package com.velotube.app.data

import com.velotube.app.data.models.SponsorSegment
import com.velotube.app.data.models.StreamDetail
import com.velotube.app.data.models.StreamQualityOption
import com.velotube.app.data.models.VideoItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.stream.StreamInfo
import org.schabi.newpipe.extractor.stream.StreamInfoItem
import java.util.concurrent.TimeUnit

class VideoRepository {

    private val youtube = ServiceList.YouTube
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    suspend fun getHomeFeed(category: String = "Semua"): Result<List<VideoItem>> =
        withContext(Dispatchers.IO) {
            runCatching {
                if (category == "Semua") {
                    val kioskId = youtube.kioskList.defaultKioskId
                    val extractor = youtube.kioskList.getExtractorById(kioskId, null)
                    extractor.fetchPage()
                    extractor.initialPage.items
                        .filterIsInstance<StreamInfoItem>()
                        .mapNotNull { it.toVideoItem() }
                } else {
                    searchVideos("$category Indonesia").getOrThrow()
                }
            }
        }

    suspend fun searchVideos(query: String): Result<List<VideoItem>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val extractor = youtube.getSearchExtractor(query)
                extractor.fetchPage()
                extractor.initialPage.items
                    .filterIsInstance<StreamInfoItem>()
                    .mapNotNull { it.toVideoItem() }
            }
        }

    suspend fun getStreamDetail(videoUrl: String): Result<StreamDetail> =
        withContext(Dispatchers.IO) {
            runCatching {
                val info = StreamInfo.getInfo(youtube, videoUrl)
                val combinedStreams = info.videoStreams
                    .filter { !it.content.isNullOrBlank() }
                    .sortedByDescending { it.height }

                val audioStreams = info.audioStreams
                    .filter { !it.content.isNullOrBlank() }
                    .sortedByDescending { it.averageBitrate }

                val qualityOptions = combinedStreams.map {
                    StreamQualityOption(
                        label = "${it.resolution}",
                        url = it.content,
                        isVideoOnly = false
                    )
                }

                val related = info.relatedItems
                    .filterIsInstance<StreamInfoItem>()
                    .mapNotNull { it.toVideoItem() }

                val sponsorSegments = fetchSponsorSegments(info.id)

                StreamDetail(
                    id = info.id,
                    url = info.url,
                    title = info.name,
                    description = info.description.content ?: "",
                    channelName = info.uploaderName,
                    channelUrl = info.uploaderUrl,
                    channelAvatarUrl = info.uploaderAvatars.lastOrNull()?.url,
                    subscriberCount = info.uploaderSubscriberCount,
                    thumbnailUrl = info.thumbnails.lastOrNull()?.url ?: "",
                    viewCount = info.viewCount,
                    likeCount = info.likeCount,
                    bestVideoUrl = combinedStreams.firstOrNull()?.content,
                    bestAudioUrl = audioStreams.firstOrNull()?.content,
                    hlsUrl = info.hlsUrl.takeIf { !it.isNullOrBlank() },
                    qualityOptions = qualityOptions,
                    relatedVideos = related,
                    sponsorSegments = sponsorSegments
                )
            }
        }

    private fun fetchSponsorSegments(videoId: String): List<SponsorSegment> {
        return try {
            val url =
                "https://sponsor.ajay.app/api/skipSegments?videoID=$videoId&categories=["sponsor","selfpromo","intro","outro"]"
            val request = Request.Builder().url(url).build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return emptyList()
                val body = response.body?.string() ?: return emptyList()
                val arr = JSONArray(body)
                buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        val seg = obj.getJSONArray("segment")
                        add(
                            SponsorSegment(
                                category = obj.optString("category", "sponsor"),
                                startSeconds = seg.getDouble(0),
                                endSeconds = seg.getDouble(1)
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun StreamInfoItem.toVideoItem(): VideoItem? {
        val rawUrl = url ?: return null
        val videoId = rawUrl.substringAfter("v=").substringBefore("&")
        return VideoItem(
            id = videoId,
            url = rawUrl,
            title = name ?: "Tanpa Judul",
            channelName = uploaderName ?: "Channel",
            channelUrl = uploaderUrl ?: "",
            channelAvatarUrl = uploaderAvatars.lastOrNull()?.url,
            thumbnailUrl = thumbnails.lastOrNull()?.url ?: "",
            durationSeconds = duration,
            viewCount = viewCount,
            uploadedText = textualUploadDate ?: ""
        )
    }
}
