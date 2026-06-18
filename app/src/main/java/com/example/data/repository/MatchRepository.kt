package com.example.data.repository

import com.example.data.database.CameraAngle
import com.example.data.database.MatchDao
import com.example.data.database.MatchState
import kotlinx.coroutines.flow.Flow

class MatchRepository(private val matchDao: MatchDao) {

    val matchState: Flow<MatchState?> = matchDao.getMatchStateFlow()
    
    val cameraAngles: Flow<List<CameraAngle>> = matchDao.getCameraAnglesFlow()

    suspend fun getMatchStateDirect(): MatchState? {
        return matchDao.getMatchStateDirect()
    }

    suspend fun saveMatchState(state: MatchState) {
        matchDao.insertOrUpdateMatchState(state)
    }

    suspend fun updateAngleConnection(id: String, isConnected: Boolean) {
        matchDao.updateCameraAngleConnection(id, isConnected)
    }

    suspend fun updateActiveAngle(angleId: String) {
        matchDao.updateActiveAngle(angleId)
    }

    suspend fun insertCameraAngle(angle: CameraAngle) {
        matchDao.insertCameraAngles(listOf(angle))
    }
}
