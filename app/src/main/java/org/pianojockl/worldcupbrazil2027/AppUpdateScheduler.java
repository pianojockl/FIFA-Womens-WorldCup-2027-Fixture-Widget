package org.pianojockl.worldcupbrazil2027;

import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.content.ComponentName;
import android.content.Context;
import android.os.Build;

final class AppUpdateScheduler {
    private static final int JOB_ID = 20270624;
    private static final long MIN_PERIODIC_MS = 15L * 60L * 1000L;

    private AppUpdateScheduler() {
    }

    static void schedule(Context context) {
        JobScheduler scheduler = (JobScheduler) context.getSystemService(Context.JOB_SCHEDULER_SERVICE);
        if (scheduler == null) {
            return;
        }

        long interval = Math.max(MIN_PERIODIC_MS, FixtureRepository.updateIntervalMs());
        JobInfo.Builder builder = new JobInfo.Builder(
                JOB_ID,
                new ComponentName(context, WorldCupUpdateJobService.class)
        )
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                .setPeriodic(interval)
                .setPersisted(false);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            builder.setRequiresBatteryNotLow(true);
        }

        scheduler.schedule(builder.build());
    }
}
