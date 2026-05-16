package com.gramayatri.app.data.local

import androidx.room.*
import com.gramayatri.app.data.local.entities.AlertEntity
import com.gramayatri.app.data.local.entities.PingEntity
import com.gramayatri.app.data.local.entities.RouteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RouteDao {
    @Query("SELECT * FROM routes ORDER BY name ASC")
    fun getAllRoutes(): Flow<List<RouteEntity>>

    @Query("SELECT * FROM routes WHERE routeId = :routeId")
    suspend fun getRouteById(routeId: String): RouteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutes(routes: List<RouteEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoute(route: RouteEntity)

    @Query("DELETE FROM routes")
    suspend fun clearAll()
}

@Dao
interface AlertDao {
    @Query("SELECT * FROM alerts ORDER BY timestamp DESC")
    fun getAllAlerts(): Flow<List<AlertEntity>>

    @Query("SELECT * FROM alerts WHERE routeId = :routeId ORDER BY timestamp DESC")
    fun getAlertsForRoute(routeId: String): Flow<List<AlertEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlerts(alerts: List<AlertEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: AlertEntity)

    @Query("DELETE FROM alerts WHERE timestamp < :cutoff")
    suspend fun deleteOldAlerts(cutoff: Long)
}

@Dao
interface PingDao {
    @Query("SELECT * FROM pings WHERE routeId = :routeId ORDER BY timestamp DESC LIMIT 20")
    fun getPingsForRoute(routeId: String): Flow<List<PingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPing(ping: PingEntity)

    @Query("SELECT * FROM pings WHERE isSynced = 0")
    suspend fun getUnsyncedPings(): List<PingEntity>

    @Query("UPDATE pings SET isSynced = 1 WHERE pingId = :pingId")
    suspend fun markSynced(pingId: String)
}
