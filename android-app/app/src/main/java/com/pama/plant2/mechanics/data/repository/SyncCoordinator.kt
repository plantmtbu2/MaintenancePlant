package com.pama.plant2.mechanics.data.repository

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.pama.plant2.mechanics.data.remote.GoogleSheetsApiService
import com.pama.plant2.mechanics.data.remote.SheetConnectionStatus
import com.pama.plant2.mechanics.domain.model.SyncStatus
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncCoordinator @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: MaintenanceRepository,
    private val sheetsApi: GoogleSheetsApiService
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var debouncedPushJob: Job? = null
    private var pollingJob: Job? = null
    private val isSyncingFlag = AtomicBoolean(false)

    @Volatile
    private var lastLocalMutationMs: Long = 0L

    @Volatile
    private var activeFormDialogOpen: Boolean = false

    private val _syncStatus = MutableStateFlow(SyncStatus.IDLE)
    val syncStatus: StateFlow<SyncStatus> = _syncStatus.asStateFlow()

    private val _lastSyncMessage = MutableStateFlow<String?>(null)
    val lastSyncMessage: StateFlow<String?> = _lastSyncMessage.asStateFlow()

    fun setFormModalOpen(isOpen: Boolean) {
        activeFormDialogOpen = isOpen
    }

    fun markLocalMutation() {
        lastLocalMutationMs = System.currentTimeMillis()
    }

    fun scheduleDebouncedPush() {
        markLocalMutation()
        debouncedPushJob?.cancel()
        debouncedPushJob = scope.launch {
            delay(350L)
            val pushRes = pushAllNow()
            if (pushRes.isFailure) {
                enqueueWorkManagerPush()
            }
        }
    }

    fun startPeriodicPolling(intervalSeconds: Int = 30) {
        pollingJob?.cancel()
        val safeIntervalMs = (intervalSeconds.coerceIn(15, 300)) * 1000L
        pollingJob = scope.launch {
            while (true) {
                delay(safeIntervalMs)
                val withinConflictWindow = (System.currentTimeMillis() - lastLocalMutationMs) < 60_000L
                if (!activeFormDialogOpen && !withinConflictWindow && !isSyncingFlag.get()) {
                    pullAllNow(forceReplace = false)
                }
            }
        }
    }

    fun stopPeriodicPolling() {
        pollingJob?.cancel()
        pollingJob = null
    }

    fun schedulePeriodicBackgroundSync() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = PeriodicWorkRequestBuilder<BackgroundSyncWorker>(15, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "plant2_periodic_sheet_sync",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    private fun enqueueWorkManagerPush() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = OneTimeWorkRequestBuilder<BackgroundSyncWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            "plant2_pending_sheet_push",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    suspend fun testConnection(
        overrideSheetId: String? = null,
        overrideWebAppUrl: String? = null,
        overrideSheetName: String? = null
    ): SheetConnectionStatus = sheetsApi.testConnection(overrideSheetId, overrideWebAppUrl, overrideSheetName)

    suspend fun pullAllNow(forceReplace: Boolean = true): Result<Int> {
        if (!isSyncingFlag.compareAndSet(false, true)) {
            return Result.failure(IllegalStateException("Sinkronisasi sedang berjalan"))
        }
        return try {
            if (!forceReplace) {
                val withinConflictWindow = (System.currentTimeMillis() - lastLocalMutationMs) < 60_000L
                if (activeFormDialogOpen || withinConflictWindow) {
                    return Result.success(0)
                }
            }
            _syncStatus.value = SyncStatus.SYNCING
            val result = sheetsApi.pullAll()
            result.fold(
                onSuccess = { bundle ->
                    val totalPulled = bundle.codeUnits.size + bundle.bapList.size +
                        bundle.dailyRigidList.size + bundle.dailyArticList.size +
                        bundle.backlogs.size + bundle.activities.size +
                        bundle.molList.size + bundle.busList.size + bundle.midlifeList.size
                    if (totalPulled > 0 || forceReplace) {
                        repository.replaceFromPulledSheets(bundle)
                    }
                    _syncStatus.value = SyncStatus.SYNCED
                    _lastSyncMessage.value = "Sync Pull berhasil ($totalPulled baris data)"
                    Result.success(totalPulled)
                },
                onFailure = { err ->
                    _syncStatus.value = SyncStatus.ERROR
                    _lastSyncMessage.value = err.message ?: "Gagal menarik data dari Google Sheet"
                    Result.failure(err)
                }
            )
        } finally {
            isSyncingFlag.set(false)
        }
    }

    suspend fun pushAllNow(): Result<Boolean> {
        if (!isSyncingFlag.compareAndSet(false, true)) {
            return Result.failure(IllegalStateException("Sinkronisasi sedang berjalan"))
        }
        return try {
            _syncStatus.value = SyncStatus.SYNCING
            val snap = repository.getAllSnapshot()
            val result = sheetsApi.pushAll(
                codeUnits = snap.codeUnits,
                bapList = snap.bapList,
                dailyRigidList = snap.dailyRigidList,
                dailyArticList = snap.dailyArticList,
                backlogs = snap.backlogs,
                activities = snap.activities,
                molList = snap.molList,
                busList = snap.busList,
                midlifeList = snap.midlifeList
            )
            result.fold(
                onSuccess = {
                    _syncStatus.value = SyncStatus.SYNCED
                    _lastSyncMessage.value = "Sync Push berhasil ke Google Sheet"
                    Result.success(true)
                },
                onFailure = { err ->
                    _syncStatus.value = SyncStatus.OFFLINE
                    _lastSyncMessage.value = err.message ?: "Gagal mengirim data ke Google Sheet"
                    Result.failure(err)
                }
            )
        } finally {
            isSyncingFlag.set(false)
        }
    }
}

@HiltWorker
class BackgroundSyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val syncCoordinator: SyncCoordinator
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val res = syncCoordinator.pushAllNow()
        return if (res.isSuccess) Result.success() else Result.retry()
    }
}
