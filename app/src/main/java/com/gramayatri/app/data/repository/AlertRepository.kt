package com.gramayatri.app.data.repository

import android.util.Log
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.gramayatri.app.data.local.AlertDao
import com.gramayatri.app.data.local.entities.AlertEntity
import com.gramayatri.app.data.models.Alert
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AlertRepository @Inject constructor(
    private val database: FirebaseDatabase,
    private val alertDao: AlertDao
) {
    private val alertsRef = database.getReference("alerts")

    fun getAlerts(): Flow<List<Alert>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val alerts = snapshot.children.mapNotNull { child ->
                    try {
                        child.getValue(Alert::class.java)?.copy(alertId = child.key ?: "")
                    } catch (e: Exception) {
                        Log.e("AlertRepository", "Parse error", e)
                        null
                    }
                }.sortedByDescending { it.timestamp }
                // Cache locally
                launch {
                    alertDao.insertAlerts(alerts.map { it.toEntity() })
                }
                trySend(alerts)
            }
            override fun onCancelled(error: DatabaseError) { close(error.toException()) }
        }
        alertsRef.addValueEventListener(listener)
        awaitClose { alertsRef.removeEventListener(listener) }
    }

    fun getAlertsForRoute(routeId: String): Flow<List<Alert>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val alerts = snapshot.children.mapNotNull { child ->
                    child.getValue(Alert::class.java)?.copy(alertId = child.key ?: "")
                }.filter { it.routeId == routeId }.sortedByDescending { it.timestamp }
                trySend(alerts)
            }
            override fun onCancelled(error: DatabaseError) { close(error.toException()) }
        }
        alertsRef.addValueEventListener(listener)
        awaitClose { alertsRef.removeEventListener(listener) }
    }

    suspend fun submitAlert(alert: Alert): Result<Unit> = runCatching {
        val newRef = alertsRef.push()
        newRef.setValue(alert.copy(alertId = newRef.key ?: "")).await()
    }

    fun getAlertsOffline(): Flow<List<Alert>> = alertDao.getAllAlerts().map { entities ->
        entities.map { it.toDomain() }
    }
}

// ─── Mappers ─────────────────────────────────────────────────────────────────

private fun Alert.toEntity() = AlertEntity(
    alertId = alertId,
    routeId = routeId,
    routeName = routeName,
    type = type,
    message = message,
    reportedBy = reportedBy,
    reporterName = reporterName,
    timestamp = timestamp,
    isActive = isActive,
    severity = severity
)

private fun AlertEntity.toDomain() = Alert(
    alertId = alertId,
    routeId = routeId,
    routeName = routeName,
    type = type,
    message = message,
    reportedBy = reportedBy,
    reporterName = reporterName,
    timestamp = timestamp,
    isActive = isActive,
    severity = severity
)
