package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "streams")
data class StreamItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val playlistId: Int, // references Playlist.id. 0 is manual/quick connect.
    val name: String,
    val url: String,
    val category: String, // e.g. "Live TV", "Movies", "Series", "Sports"
    val logo: String? = null,
    val isLive: Boolean = false,
    val isFavorite: Boolean = false,
    val lastWatched: Long? = null, // timestamp
    val resumePosition: Long = 0, // last position in ms
    val duration: Long = 0, // duration in ms
    val resolution: String? = null, // "1080p", "4K", etc.
    val bitrate: String? = null,
    val audioCodec: String? = null,
    val videoCodec: String? = null,
    val isMock: Boolean = false,
    val cookieValue: String? = null,
    val refererValue: String? = null,
    val originValue: String? = null,
    val drmLicenceUrl: String? = null,
    val userAgent: String? = null,
    val drmScheme: String? = null // "none", "widevine", "clearkey"
)
