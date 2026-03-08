package com.abdala.sleeptight

import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.work.*
import java.time.Duration
import java.time.LocalTime
import java.util.concurrent.TimeUnit

class SleepSchedulerWorker(context: Context, workerParams: WorkerParameters) :
    Worker(context, workerParams) {

    override fun doWork(): Result {
        val intent = Intent(applicationContext, LockOverlayService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            applicationContext.startForegroundService(intent)
        } else {
            applicationContext.startService(intent)
        }
        
        // Reschedule for the next day
        scheduleNext()
        
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "SleepTightScheduler"

        fun scheduleNext(context: Context? = null) {
            val targetTime = LocalTime.of(23, 45) // 11:45 PM
            var delay = Duration.between(LocalTime.now(), targetTime)
            
            if (delay.isNegative) {
                delay = delay.plusDays(1)
            }

            val workRequest = OneTimeWorkRequestBuilder<SleepSchedulerWorker>()
                .setInitialDelay(delay.toMillis(), TimeUnit.MILLISECONDS)
                .addTag(WORK_NAME)
                .build()

            context?.let {
                WorkManager.getInstance(it).enqueueUniqueWork(
                    WORK_NAME,
                    ExistingWorkPolicy.REPLACE,
                    workRequest
                )
            }
        }
    }
    
    private fun scheduleNext() {
        scheduleNext(applicationContext)
    }
}
