package com.example.readvox.data

import com.example.readvox.model.SyncStatus

data class SyncMetadata(
    val isFromCache: Boolean = false,
    val hasPendingWrites: Boolean = false
) {
    fun toSyncStatus(isOnline: Boolean): SyncStatus = when {
        hasPendingWrites -> SyncStatus.PENDING_SYNC
        isFromCache && !isOnline -> SyncStatus.OFFLINE_CACHE
        else -> SyncStatus.SYNCED
    }
}

sealed interface DataState<out T> {
    data object Idle : DataState<Nothing>
    data object Loading : DataState<Nothing>
    data class Success<T>(
        val data: T,
        val syncMetadata: SyncMetadata = SyncMetadata()
    ) : DataState<T>
    data class Error(val message: String) : DataState<Nothing>
}
