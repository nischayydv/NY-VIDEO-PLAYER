package com.example.data.repository

import com.example.data.local.StreamDao
import com.example.data.model.Playlist
import com.example.data.model.StreamItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.URL

class StreamRepository(private val streamDao: StreamDao) {

    val allPlaylists: Flow<List<Playlist>> = streamDao.getAllPlaylists()
    val allStreams: Flow<List<StreamItem>> = streamDao.getAllStreams()
    val favorites: Flow<List<StreamItem>> = streamDao.getFavorites()
    val recentStreams: Flow<List<StreamItem>> = streamDao.getRecentStreams()

    fun getStreamsForPlaylist(playlistId: Int): Flow<List<StreamItem>> =
        streamDao.getStreamsForPlaylist(playlistId)

    suspend fun getStreamById(id: Int): StreamItem? = streamDao.getStreamById(id)

    suspend fun insertPlaylist(playlist: Playlist): Long = streamDao.insertPlaylist(playlist)

    suspend fun deletePlaylist(playlistId: Int) {
        streamDao.deleteStreamsByPlaylistId(playlistId)
        streamDao.deletePlaylistById(playlistId)
    }

    suspend fun insertStream(stream: StreamItem): Long = streamDao.insertStream(stream)

    suspend fun updateStream(stream: StreamItem) = streamDao.updateStream(stream)

    fun searchStreams(query: String): Flow<List<StreamItem>> =
        streamDao.searchStreams("%$query%")

    // Prepopulate a gorgeous set of real streaming links
    suspend fun prepopulateIfEmpty() {
        val currentPlaylists = allPlaylists.first()
        if (currentPlaylists.isEmpty()) {
            val defaultPlaylistId = streamDao.insertPlaylist(
                Playlist(
                    name = "NY Premium Stream Feed",
                    url = "https://nyplayer.premiumpredict.json",
                    type = "JSON",
                    count = 8,
                    isLocal = false
                )
            ).toInt()

            val defaultStreams = listOf(
                StreamItem(
                    playlistId = defaultPlaylistId,
                    name = "NASA Live Space Mission HD",
                    url = "https://playertest.longtailvideo.com/adaptive/wowzaid3/playlist.m3u8",
                    category = "Live TV",
                    logo = "https://images.unsplash.com/photo-1451187580459-43490279c0fa?w=400&q=80",
                    isLive = true,
                    isFavorite = true,
                    resolution = "1080p",
                    bitrate = "4.2 Mbps",
                    audioCodec = "AAC Dual ST",
                    videoCodec = "H.264 High Profile"
                ),
                StreamItem(
                    playlistId = defaultPlaylistId,
                    name = "Big Buck Bunny Cinema Experience",
                    url = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                    category = "Movies",
                    logo = "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=400&q=80",
                    isLive = false,
                    isFavorite = true,
                    resolution = "1080p",
                    bitrate = "8.4 Mbps",
                    audioCodec = "AC-3 5.1",
                    videoCodec = "MPEG-4 AVC"
                ),
                StreamItem(
                    playlistId = defaultPlaylistId,
                    name = "Sintel Open Source Cinematic",
                    url = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
                    category = "Movies",
                    logo = "https://images.unsplash.com/photo-1574267431647-c02c5e51381c?w=400&q=80",
                    isLive = false,
                    resolution = "1080p",
                    bitrate = "7.2 Mbps",
                    audioCodec = "AAC Stereo",
                    videoCodec = "H.264"
                ),
                StreamItem(
                    playlistId = defaultPlaylistId,
                    name = "Tears of Steel 4K UHD",
                    url = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
                    category = "Movies",
                    logo = "https://images.unsplash.com/photo-1485846234645-a62644f84728?w=400&q=80",
                    isLive = false,
                    resolution = "4K UHD",
                    bitrate = "12.1 Mbps",
                    audioCodec = "AAC 5.1",
                    videoCodec = "HEVC"
                ),
                StreamItem(
                    playlistId = defaultPlaylistId,
                    name = "Multi-Rate HLS Adaptive Test Stream",
                    url = "https://playertest.longtailvideo.com/adaptive/bipbop/bipbopall.m3u8",
                    category = "Live TV",
                    logo = "https://images.unsplash.com/photo-1518173946687-a4c8a383392e?w=400&q=80",
                    isLive = true,
                    resolution = "Auto (Adaptive)",
                    bitrate = "3.1 Mbps",
                    audioCodec = "MP3 Audio",
                    videoCodec = "H.264 Baseline"
                ),
                StreamItem(
                    playlistId = defaultPlaylistId,
                    name = "Dynamic Multi-Resolution Test",
                    url = "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8",
                    category = "Sports",
                    logo = "https://images.unsplash.com/photo-1461896836934-ffe607ba8211?w=400&q=80",
                    isLive = true,
                    resolution = "1080p 60FPS",
                    bitrate = "6.5 Mbps",
                    audioCodec = "AAC Stereo",
                    videoCodec = "H.264 Main"
                )
            )
            streamDao.insertStreams(defaultStreams)
        }
    }

    // Parses a simple M3U content directly from URL or raw string
    suspend fun importM3UFromUrl(playlistName: String, m3uUrl: String) {
        val playlistId = streamDao.insertPlaylist(
            Playlist(name = playlistName, url = m3uUrl, type = "M3U", count = 0)
        ).toInt()

        val parsedStreams = mutableListOf<StreamItem>()
        try {
            val url = URL(m3uUrl)
            val connection = url.openConnection()
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            val reader = BufferedReader(InputStreamReader(connection.getInputStream()))
            
            var line: String?
            var currentName = ""
            var currentLogo: String? = null
            var currentCategory = "Imported Live TV"
            
            while (reader.readLine().also { line = it } != null) {
                val trimmed = line!!.trim()
                if (trimmed.startsWith("#EXTINF:")) {
                    // Extract channel info
                    // format: #EXTINF:-1 tvg-logo="http://logo.png" group-title="Category", Channel Name
                    currentLogo = extractAttribute(trimmed, "tvg-logo")
                    currentCategory = extractAttribute(trimmed, "group-title") ?: "Imported TV"
                    
                    val commaIdx = trimmed.lastIndexOf(',')
                    currentName = if (commaIdx != -1) {
                        trimmed.substring(commaIdx + 1).trim()
                    } else {
                        "Unnamed Stream"
                    }
                } else if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
                    if (currentName.isEmpty()) {
                        currentName = "Stream ${parsedStreams.size + 1}"
                    }
                    parsedStreams.add(
                        StreamItem(
                            playlistId = playlistId,
                            name = currentName,
                            url = trimmed,
                            category = currentCategory,
                            logo = currentLogo,
                            isLive = trimmed.contains(".m3u8") || trimmed.contains(".mpd") || trimmed.contains("live"),
                            resolution = "1080p",
                            bitrate = "2.5 Mbps",
                            audioCodec = "AAC Stereo",
                            videoCodec = "H.264"
                        )
                    )
                    // Reset
                    currentName = ""
                    currentLogo = null
                    currentCategory = "Imported Live TV"
                }
            }
            reader.close()
        } catch (e: Exception) {
            e.printStackTrace()
            // If failed, insert one placeholder stream in M3U playlist
            parsedStreams.add(
                StreamItem(
                    playlistId = playlistId,
                    name = "Imported Stream: $playlistName",
                    url = m3uUrl,
                    category = "Streams",
                    isLive = m3uUrl.contains(".m3u8") || m3uUrl.contains(".mpd"),
                    resolution = "1080p"
                )
            )
        }

        if (parsedStreams.isNotEmpty()) {
            streamDao.insertStreams(parsedStreams)
            // Update playlist item count
            streamDao.insertPlaylist(
                Playlist(
                    id = playlistId,
                    name = playlistName,
                    url = m3uUrl,
                    type = "M3U",
                    count = parsedStreams.size
                )
            )
        }
    }

    private fun extractAttribute(extinfText: String, attributeName: String): String? {
        val key = "$attributeName=\""
        val idx = extinfText.indexOf(key)
        if (idx != -1) {
            val start = idx + key.length
            val end = extinfText.indexOf("\"", start)
            if (end != -1) {
                return extinfText.substring(start, end)
            }
        }
        return null
    }
}
