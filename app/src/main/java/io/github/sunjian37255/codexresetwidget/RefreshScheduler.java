package io.github.sunjian37255.codexresetwidget;

import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.content.ComponentName;
import android.content.Context;

public final class RefreshScheduler {
    private static final int JOB_ID = 0x43445852;

    private RefreshScheduler() {
    }

    public static void enqueue(Context context) {
        Context appContext = context.getApplicationContext();
        JobScheduler scheduler = (JobScheduler) appContext.getSystemService(Context.JOB_SCHEDULER_SERVICE);
        if (scheduler == null) {
            return;
        }
        JobInfo job = new JobInfo.Builder(
                JOB_ID,
                new ComponentName(appContext, CodexResetJobService.class))
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                .setOverrideDeadline(2_000L)
                .build();
        scheduler.schedule(job);
    }
}
