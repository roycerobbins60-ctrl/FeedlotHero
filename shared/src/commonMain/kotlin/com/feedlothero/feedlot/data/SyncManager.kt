package com.feedlothero.feedlot.data

import com.feedlothero.feedlot.db.FeedlotHeroDatabase
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.realtime.realtime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
class SyncManager(
    private val db: FeedlotHeroDatabase,
    private val supabase: SupabaseClient
) {
    private val scope = CoroutineScope(Dispatchers.IO)
    private val queries = db.feedlotHeroDatabaseQueries
    private var isCloudSyncEnabled = false

    fun setCloudSyncEnabled(enabled: Boolean) {
        isCloudSyncEnabled = enabled
        if (enabled) {
            startRealtimeListener()
        }
    }

    private fun startRealtimeListener() {
        scope.launch {
            // supabase.realtime.connect()
        }
    }

    fun startSyncLoop() {
        scope.launch {
            while (true) {
                if (isCloudSyncEnabled) {
                    syncPendingItems()
                }
                delay(10000)
            }
        }
    }

    private suspend fun syncPendingItems() {
        val items = queries.getSyncQueue().executeAsList()
        if (items.isEmpty()) return

        items.forEach { item ->
            try {
                queries.deleteSyncItem(item.id)
            } catch (e: Exception) {
            }
        }
    }

    fun queueSync(operation: String, entityType: String, payload: String) {
        queries.insertSyncItem(
            operation, 
            entityType, 
            payload, 
            Clock.System.now().toEpochMilliseconds()
        )
    }
}
