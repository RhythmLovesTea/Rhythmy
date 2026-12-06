package com.metrolist.android.update

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.metrolist.android.BuildConfig
import com.metrolist.shared.settings.Settings
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import java.util.concurrent.TimeUnit

class UpdateCheckWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        if (!BuildConfig.UPDATER_ENABLED || !Settings.shared.checkForUpdates) {
            return Result.success()
        }

        AppUpdateManager.ensureNotificationChannel(applicationContext)
        AppUpdateManager.check(
            context = applicationContext,
            notify = Settings.shared.updateNotifications,
            preserveInstallError = true,
        )

        val current = AppUpdateManager.state.value
        return if (
            current is AppUpdateState.Error &&
            current.failure == UpdateFailure.CHECK &&
            runAttemptCount < MAX_RETRY_ATTEMPTS
        ) {
            Result.retry()
        } else {
            Result.success()
        }
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "rhythmy_periodic_update_check"
        private const val CHECK_INTERVAL_HOURS = 12L
        private const val MAX_RETRY_ATTEMPTS = 3

        fun syncSchedule(context: Context) {
            val workManager = WorkManager.getInstance(context.applicationContext)
            if (!BuildConfig.UPDATER_ENABLED || !Settings.shared.checkForUpdates) {
                workManager.cancelUniqueWork(UNIQUE_WORK_NAME)
                return
            }

            val constraints =
                Constraints
                    .Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()

            val request =
                PeriodicWorkRequestBuilder<UpdateCheckWorker>(
                    CHECK_INTERVAL_HOURS,
                    TimeUnit.HOURS,
                ).setConstraints(constraints)
                    .build()

            workManager.enqueueUniquePeriodicWork(
                UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request,
            )
        }
    }
}

internal fun observeNetworkAvailability(context: Context): Flow<Boolean> =
    callbackFlow {
        val connectivityManager = context.applicationContext.getSystemService(ConnectivityManager::class.java)
        if (connectivityManager == null) {
            trySend(true)
            close()
            return@callbackFlow
        }

        fun hasValidatedInternet(): Boolean {
            val activeNetwork = connectivityManager.activeNetwork ?: return false
            val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return false
            return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        }

        trySend(hasValidatedInternet())

        val callback =
            object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    trySend(hasValidatedInternet())
                }

                override fun onLost(network: Network) {
                    trySend(hasValidatedInternet())
                }

                override fun onCapabilitiesChanged(
                    network: Network,
                    networkCapabilities: NetworkCapabilities,
                ) {
                    trySend(
                        networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                            networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED),
                    )
                }

                override fun onUnavailable() {
                    trySend(false)
                }
            }

        val registered =
            runCatching {
                connectivityManager.registerDefaultNetworkCallback(callback)
                true
            }.getOrDefault(false)

        if (!registered) {
            trySend(true)
            close()
            return@callbackFlow
        }

        awaitClose {
            runCatching { connectivityManager.unregisterNetworkCallback(callback) }
        }
    }.distinctUntilChanged()
