package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [MatchState::class, CameraAngle::class], version = 1, exportSchema = false)
abstract class MatchDatabase : RoomDatabase() {
    abstract fun matchDao(): MatchDao

    companion object {
        @Volatile
        private var INSTANCE: MatchDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): MatchDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MatchDatabase::class.java,
                    "match_database"
                )
                .fallbackToDestructiveMigration()
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        // Prepopulate default match state and camera angles on initial creation
                        scope.launch(Dispatchers.IO) {
                            val dao = getDatabase(context, scope).matchDao()
                            dao.insertOrUpdateMatchState(MatchState())
                            dao.insertCameraAngles(listOf(
                                CameraAngle("main_cam", "Main Broadcaster (Your Camera)", "LOCAL", true, "Stadium Center Press Box"),
                                CameraAngle("pitch_cam", "Pitch Side Zoom (Cam 2)", "PITCH", true, "Deep Square Leg Boundary"),
                                CameraAngle("wicket_cam", "Stump Microphone Angle (Cam 3)", "WICKET", false, "Bowling Crease End"),
                                CameraAngle("boundary_cam", "Sightscreen Wide Angle (Cam 4)", "BOUNDARY", true, "North Stand Pavilion")
                            ))
                        }
                    }
                })
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
