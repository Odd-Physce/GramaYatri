package com.gramayatri.app.data.repository

import android.util.Log
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.gramayatri.app.data.local.PingDao
import com.gramayatri.app.data.local.RouteDao
import com.gramayatri.app.data.local.entities.PingEntity
import com.gramayatri.app.data.local.entities.RouteEntity
import com.gramayatri.app.data.models.Ping
import com.gramayatri.app.data.models.Route
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton
import com.gramayatri.app.data.utils.RouteSeeder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

@Singleton
class RouteRepository @Inject constructor(
    private val database: FirebaseDatabase,
    private val routeDao: RouteDao,
    private val pingDao: PingDao
) {
    private val routesRef = database.getReference("routes")
    private val pingsRef  = database.getReference("pings")

    init {
        CoroutineScope(Dispatchers.IO).launch {
            RouteSeeder.seedRoutes(database)
        }
    }

    // ── Route Fetching ──────────────────────────────────────────────────────

    fun getRoutes(): Flow<List<Route>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val routes = snapshot.children.mapNotNull { child ->
                    try {
                        val route = child.getValue(Route::class.java)
                        if (route != null) {
                            val stopsWithId = route.stops.mapValues { (key, stop) -> stop.copy(stopId = key) }
                            route.copy(routeId = child.key ?: "", stops = stopsWithId)
                        } else null
                    } catch (e: Exception) {
                        Log.e("RouteRepository", "Parse error: ${child.key}", e)
                        null
                    }
                }
                // Cache to Room
                launch {
                    routeDao.insertRoutes(routes.map { it.toEntity() })
                }
                trySend(routes)
            }
            override fun onCancelled(error: DatabaseError) {
                Log.e("RouteRepository", "Firebase error: ${error.message}")
                close(error.toException())
            }
        }
        routesRef.addValueEventListener(listener)
        awaitClose { routesRef.removeEventListener(listener) }
    }

    suspend fun saveRoute(route: Route) = runCatching {
        val ref = if (route.routeId.isEmpty()) routesRef.push() else routesRef.child(route.routeId)
        val id = ref.key ?: return@runCatching
        ref.setValue(route.copy(routeId = id)).await()
    }

    /** Offline-first: return local cache while syncing */
    fun getRoutesOffline(): Flow<List<Route>> = routeDao.getAllRoutes().map { entities ->
        entities.map { it.toDomain() }
    }

    // ── Pings ──────────────────────────────────────────────────────────────

    fun getPingsForRoute(routeId: String): Flow<List<Ping>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                try {
                    val pings = snapshot.children.mapNotNull { child ->
                        child.getValue(Ping::class.java)?.copy(pingId = child.key ?: "")
                    }.sortedByDescending { it.timestamp }
                    // Cache locally
                    launch {
                        pings.forEach { ping ->
                            pingDao.insertPing(
                                PingEntity(
                                    pingId = ping.pingId,
                                    routeId = routeId,
                                    userId = ping.userId,
                                    stopId = ping.stopId,
                                    timestamp = ping.timestamp,
                                    reporterName = ping.reporterName,
                                    pingType = ping.pingType,
                                    isSynced = true
                                )
                            )
                        }
                    }
                    trySend(pings)
                } catch (e: Exception) {
                    Log.e("RouteRepository", "Ping parse error", e)
                }
            }
            override fun onCancelled(error: DatabaseError) { close(error.toException()) }
        }
        pingsRef.child(routeId).addValueEventListener(listener)
        awaitClose { pingsRef.child(routeId).removeEventListener(listener) }
    }

    fun addPing(routeId: String, ping: Ping) = runCatching {
        val newRef = pingsRef.child(routeId).push()
        newRef.setValue(ping.copy(pingId = newRef.key ?: ""))
    }

    /** Queue ping locally (offline-first) */
    suspend fun queuePingOffline(routeId: String, ping: Ping) = runCatching {
        pingDao.insertPing(
            PingEntity(
                pingId = ping.pingId.ifEmpty { System.currentTimeMillis().toString() },
                routeId = routeId,
                userId = ping.userId,
                stopId = ping.stopId,
                timestamp = ping.timestamp,
                reporterName = ping.reporterName,
                pingType = ping.pingType,
                isSynced = false
            )
        )
    }

    // ── Favorites (stored in Firebase user node) ──────────────────────────

    fun toggleFavoriteRoute(userId: String, routeId: String, isFavorite: Boolean) {
        try {
            val ref = database.getReference("users/$userId/favoriteRoutes/$routeId")
            if (isFavorite) ref.setValue(true) else ref.removeValue()
        } catch (e: Exception) {
            Log.e("RouteRepository", "Favorite toggle error", e)
        }
    }
}

// ─── Extension mappers ────────────────────────────────────────────────────────

private fun Route.toEntity() = RouteEntity(
    routeId = routeId,
    name = name,
    source = source,
    destination = destination,
    stopsJson = try {
        val json = JSONObject()
        stops.forEach { (k, v) ->
            val stopJson = JSONObject()
            stopJson.put("stopId", v.stopId)
            stopJson.put("name", v.name)
            stopJson.put("order", v.order)
            stopJson.put("avgTravelTimeToNext", v.avgTravelTimeToNext)
            stopJson.put("lat", v.lat)
            stopJson.put("lng", v.lng)
            json.put(k, stopJson)
        }
        json.toString()
    } catch (e: Exception) { "{}" }
)

private fun RouteEntity.toDomain(): Route {
    val stopsMap = mutableMapOf<String, com.gramayatri.app.data.models.Stop>()
    try {
        val json = JSONObject(stopsJson)
        json.keys().forEach { key ->
            val s = json.getJSONObject(key)
            stopsMap[key] = com.gramayatri.app.data.models.Stop(
                stopId = s.optString("stopId"),
                name = s.optString("name"),
                order = s.optInt("order"),
                avgTravelTimeToNext = s.optLong("avgTravelTimeToNext"),
                lat = s.optDouble("lat"),
                lng = s.optDouble("lng")
            )
        }
    } catch (e: Exception) {
        Log.e("RouteRepository", "Offline stops parse error", e)
    }

    return Route(
        routeId = routeId,
        name = name,
        source = source,
        destination = destination,
        stops = stopsMap
    )
}
