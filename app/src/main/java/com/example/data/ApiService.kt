package com.example.data

import kotlinx.coroutines.delay

/**
 * Platzhalter für Cloud-/Backend-Synchronisation.
 */
class ApiService {
    suspend fun syncProgress(payload: ProgressSyncPayload) {
        delay(300L)
    }
}
