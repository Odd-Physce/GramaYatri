package com.gramayatri.app.data.sync

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.gramayatri.app.data.local.PingDao
import com.gramayatri.app.data.models.Ping
import com.gramayatri.app.data.repository.RouteRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val routeRepository: RouteRepository,
    private val pingDao: PingDao
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val unsynced = pingDao.getUnsyncedPings()
            if (unsynced.isEmpty()) return Result.success()

            Log.d("SyncWorker", "Syncing ${unsynced.size} offline reports")
            
            unsynced.forEach { entity ->
                val ping = Ping(
                    userId = entity.userId,
                    stopId = entity.stopId,
                    timestamp = entity.timestamp,
                    reporterName = entity.reporterName,
                    pingType = entity.pingType
                )
                val syncResult = routeRepository.addPing(entity.routeId, ping)
                if (syncResult.isSuccess) {
                    pingDao.markSynced(entity.pingId)
                }
            }
            Result.success()
        } catch (e: Exception) {
            Log.e("SyncWorker", "Sync failed", e)
            Result.retry()
        }
    }
}
