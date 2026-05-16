package com.gramayatri.app.data.local

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import com.gramayatri.app.data.local.entities.AlertEntity
import com.gramayatri.app.data.local.entities.PingEntity
import com.gramayatri.app.data.local.entities.RouteEntity

@Database(
    entities = [RouteEntity::class, AlertEntity::class, PingEntity::class],
    version = 1,
    exportSchema = false
)
abstract class GramaYatriDatabase : RoomDatabase() {
    abstract fun routeDao(): RouteDao
    abstract fun alertDao(): AlertDao
    abstract fun pingDao(): PingDao

    companion object {
        const val DATABASE_NAME = "grama_yatri_db"
    }
}
