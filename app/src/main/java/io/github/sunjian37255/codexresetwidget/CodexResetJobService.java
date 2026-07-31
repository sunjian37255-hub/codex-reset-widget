package io.github.sunjian37255.codexresetwidget;

import android.app.job.JobParameters;
import android.app.job.JobService;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class CodexResetJobService extends JobService {
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private volatile boolean stopped;

    @Override
    public boolean onStartJob(JobParameters params) {
        stopped = false;
        EXECUTOR.execute(() -> {
            try {
                CodexResetRepository repository = new CodexResetRepository(getApplicationContext());
                repository.refresh();
            } catch (Exception error) {
                new CodexResetRepository(getApplicationContext()).recordError(error);
            }
            if (!stopped) {
                WidgetUpdater.renderCached(getApplicationContext());
                jobFinished(params, false);
            }
        });
        return true;
    }

    @Override
    public boolean onStopJob(JobParameters params) {
        stopped = true;
        return true;
    }
}
