package com.gramayatri.app.data.utils

import com.google.firebase.database.FirebaseDatabase
import com.gramayatri.app.data.models.Route
import com.gramayatri.app.data.models.Stop
import kotlinx.coroutines.tasks.await
import java.util.UUID
import kotlin.random.Random

object RouteSeeder {
    
    suspend fun seedRoutes(database: FirebaseDatabase) {
        val routesRef = database.getReference("routes")
        
        // Only seed if empty
        val snapshot = routesRef.limitToFirst(6).get().await()
        if (snapshot.exists() && snapshot.childrenCount > 5) {
            return // Already seeded
        }

        val villageNames = listOf(
            "Krishnagiri", "Veldurthi", "Dhone", "Bethamcherla", 
            "Peapully", "Banaganapalle", "Koilkuntla", "Nandyal",
            "Atmakur", "Nandikotkur", "Kurnool", "Adoni",
            "Yemmiganur", "Mantralayam", "Pattikonda", "Alur",
            "Chagalamarri", "Allagadda", "Gospadu", "Sirvel",
            "Mahanandi", "Velgode", "Pamulapadu", "Jupadu Bungalow"
        )

        for (i in 1..20) {
            val source = villageNames.random()
            var dest = villageNames.random()
            while (dest == source) dest = villageNames.random()
            
            val routeId = generateRandomId()
            val numStops = Random.nextInt(3, 8)
            
            val stops = mutableMapOf<String, Stop>()
            
            // Source Stop
            val srcStopId = generateRandomId()
            stops[srcStopId] = Stop(
                stopId = srcStopId,
                name = "$source Bus Stand",
                order = 0,
                avgTravelTimeToNext = Random.nextLong(10, 25),
                lat = 15.0 + Random.nextDouble(0.1, 0.9),
                lng = 77.0 + Random.nextDouble(0.1, 0.9)
            )

            // Intermediate Stops
            for (j in 1 until numStops - 1) {
                val stopId = generateRandomId()
                stops[stopId] = Stop(
                    stopId = stopId,
                    name = "${villageNames.random()} X Roads",
                    order = j,
                    avgTravelTimeToNext = Random.nextLong(10, 25),
                    lat = 15.0 + Random.nextDouble(0.1, 0.9),
                    lng = 77.0 + Random.nextDouble(0.1, 0.9)
                )
            }

            // Destination Stop
            val destStopId = generateRandomId()
            stops[destStopId] = Stop(
                stopId = destStopId,
                name = "$dest Main Center",
                order = numStops - 1,
                avgTravelTimeToNext = 0,
                lat = 15.0 + Random.nextDouble(0.1, 0.9),
                lng = 77.0 + Random.nextDouble(0.1, 0.9)
            )

            val route = Route(
                routeId = routeId,
                name = "$source - $dest Express",
                source = source,
                destination = dest,
                stops = stops,
                isActive = true,
                totalDistanceKm = Random.nextDouble(15.0, 80.0)
            )

            routesRef.child(routeId).setValue(route).await()
        }
    }

    private fun generateRandomId(): String = UUID.randomUUID().toString().take(8)
}
