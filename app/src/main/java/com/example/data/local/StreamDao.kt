package com.example.data.local

import androidx.room.*
import com.example.data.model.Playlist
import com.example.data.model.StreamItem
import kotlinx.coroutines.flow.Flow

@Dao
interface StreamDao {
    // Playlists
    @Query("SELECT * FROM playlists ORDER BY timestamp DESC")
    fun getAllPlaylists(): Flow<List<Playlist>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(playlist: Playlist): Long

    @Query("DELETE FROM playlists WHERE id = :playlistId")
    suspend fun deletePlaylistById(playlistId: Int)

    // Streams
    @Query("SELECT * FROM streams ORDER BY id DESC")
    fun getAllStreams(): Flow<List<StreamItem>>

    @Query("SELECT * FROM streams WHERE playlistId = :playlistId ORDER BY name ASC")
    fun getStreamsForPlaylist(playlistId: Int): Flow<List<StreamItem>>

    @Query("SELECT * FROM streams WHERE isFavorite = 1")
    fun getFavorites(): Flow<List<StreamItem>>

    @Query("SELECT * FROM streams WHERE lastWatched IS NOT NULL ORDER BY lastWatched DESC LIMIT 15")
    fun getRecentStreams(): Flow<List<StreamItem>>

    @Query("SELECT * FROM streams WHERE id = :id")
    suspend fun getStreamById(id: Int): StreamItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStream(stream: StreamItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStreams(streams: List<StreamItem>)

    @Update
    suspend fun updateStream(stream: StreamItem)

    @Query("DELETE FROM streams WHERE playlistId = :playlistId")
    suspend fun deleteStreamsByPlaylistId(playlistId: Int)

    @Query("SELECT * FROM streams WHERE name LIKE :query OR category LIKE :query")
    fun searchStreams(query: String): Flow<List<StreamItem>>
}
