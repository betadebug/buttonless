package com.buttonless.app.widget

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.provider.Settings

/**
 * JobService triggered by Android JobScheduler whenever [Settings.System.CONTENT_URI] changes.
 * Allows the volume widget to update even when the app process is idle or terminated.
 */
class VolumeWidgetJobService : JobService() {

    override fun onStartJob(params: JobParameters?): Boolean {
        VolumeWidgetProvider.updateAllWidgets(applicationContext)
        VolumeObserverManager.startObserving(applicationContext)
        // Re-arm trigger for future adjustments
        schedule(applicationContext)
        jobFinished(params, false)
        return false
    }

    override fun onStopJob(params: JobParameters?): Boolean {
        return false
    }

    companion object {
        private const val JOB_ID = 2001

        fun schedule(context: Context) {
            val jobScheduler = context.getSystemService(Context.JOB_SCHEDULER_SERVICE) as? JobScheduler ?: return
            val componentName = ComponentName(context, VolumeWidgetJobService::class.java)

            val builder = JobInfo.Builder(JOB_ID, componentName)
                .addTriggerContentUri(
                    JobInfo.TriggerContentUri(
                        Settings.System.CONTENT_URI,
                        JobInfo.TriggerContentUri.FLAG_NOTIFY_FOR_DESCENDANTS
                    )
                )
                .setTriggerContentUpdateDelay(200L)
                .setTriggerContentMaxDelay(1000L)

            jobScheduler.schedule(builder.build())
        }

        fun cancel(context: Context) {
            val jobScheduler = context.getSystemService(Context.JOB_SCHEDULER_SERVICE) as? JobScheduler ?: return
            jobScheduler.cancel(JOB_ID)
        }
    }
}
