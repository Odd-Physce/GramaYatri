package com.gramayatri.app.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

// ─── Firebase / Domain Models ────────────────────────────────────────────────

data class Route(
    val routeId: String = "",
    val name: String = "",
    val source: String = "",
    val destination: String = "",
    val polylineEncoded: String = "",
    val stops: Map<String, Stop> = emptyMap(),
    val isActive: Boolean = true,
    val totalDistanceKm: Double = 0.0
)

data class Stop(
    val stopId: String = "",
    val name: String = "",
    val order: Int = 0,
    val avgTravelTimeToNext: Long = 0, // minutes
    val lat: Double = 0.0,
    val lng: Double = 0.0
)

data class Ping(
    val pingId: String = "",
    val userId: String = "",
    val stopId: String = "",
    val timestamp: Long = 0L,
    val reporterName: String = "",
    val pingType: String = "PASSED_ME", // PASSED_ME | ON_BUS | DELAYED | CANCELED
    val delayMinutes: Int = 0,
    val confidence: Float = 1.0f
)

data class UserProfile(
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val village: String = "",
    val photoUrl: String = "",
    val reputationScore: Int = 100,
    val contributionCount: Int = 0,
    val favoriteRoutes: List<String> = emptyList(),
    val badge: String = "Newcomer", // Newcomer | Contributor | Trusted | Champion
    val joinedAt: Long = System.currentTimeMillis(),
    val isAdmin: Boolean = false
)

data class Alert(
    val alertId: String = "",
    val routeId: String = "",
    val routeName: String = "",
    val type: String = "DELAY",        // DELAY | CANCEL | BREAKDOWN | DIVERSION | TRAFFIC | WEATHER
    val message: String = "",
    val reportedBy: String = "",
    val reporterName: String = "",
    val timestamp: Long = 0L,
    val isActive: Boolean = true,
    val severity: String = "MEDIUM"   // LOW | MEDIUM | HIGH | CRITICAL
)

data class RouteSubscription(
    val routeId: String = "",
    val fcmToken: String = ""
)

data class EtaInfo(
    val stopName: String = "",
    val etaMinutes: Long = 0,
    val confidence: Float = 0f,
    val lastReportedBy: String = "",
    val lastPingTime: Long = 0L
)

// ─── Route Report / Community Feed ────────────────────────────────────────

data class CommunityReport(
    val reportId: String = "",
    val routeId: String = "",
    val stopId: String = "",
    val stopName: String = "",
    val type: String = "PASSED_ME",
    val reporterName: String = "",
    val timestamp: Long = 0L,
    val upvotes: Int = 0
)
