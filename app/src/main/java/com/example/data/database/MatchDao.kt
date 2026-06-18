package com.example.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MatchDao {
    @Query("SELECT * FROM match_state WHERE id = 1 LIMIT 1")
    fun getMatchStateFlow(): Flow<MatchState?>

    @Query("SELECT * FROM match_state WHERE id = 1 LIMIT 1")
    suspend fun getMatchStateDirect(): MatchState?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateMatchState(state: MatchState)

    @Query("SELECT * FROM camera_angles")
    fun getCameraAnglesFlow(): Flow<List<CameraAngle>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCameraAngles(angles: List<CameraAngle>)

    @Query("UPDATE camera_angles SET isConnected = :connected WHERE id = :id")
    suspend fun updateCameraAngleConnection(id: String, connected: Boolean)
    
    @Query("UPDATE match_state SET activeAngleId = :angleId WHERE id = 1")
    suspend fun updateActiveAngle(angleId: String)
}
