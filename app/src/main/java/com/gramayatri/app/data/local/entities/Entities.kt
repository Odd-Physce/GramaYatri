package com.gramayatri.app.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "routes")
data class RouteEntity(
    @PrimaryKey val routeId: String,
    val name: String,
    val source: String,
    val destination: String,
    val stopsJson: String, // JSON serialized stops
    val lastSynced: Long = System.currentTimeMillis()
)

@Entity(tableName = "alerts")
data class AlertEntity(
    @PrimaryKey val alertId: String,
    val routeId: String,
    val routeName: String,
    val type: String,
    val message: String,
    val reportedBy: String,
    val reporterName: String,
    val timestamp: Long,
    val isActive: Boolean,
    val severity: String,
    val lastSynced: Long = System.currentTimeMillis()
)

@Entity(tableName = "pings")
data class PingEntity(
    @PrimaryKey val pingId: String,
    val routeId: String,
    val userId: String,
    val stopId: String,
    val timestamp: Long,
    val reporterName: String,
    val pingType: String,
    val isSynced: Boolean = false // for offline queuing
)
