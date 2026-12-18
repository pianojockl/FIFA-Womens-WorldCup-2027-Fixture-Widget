package org.pianojockl.worldcupbrazil2027;

import android.app.job.JobParameters;
import android.app.job.JobService;

public final class WorldCupUpdateJobService extends JobService {
    @Override
    public boolean onStartJob(final JobParameters params) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                boolean shouldReschedule = false;
                FixtureRepository repository = new FixtureRepository(WorldCupUpdateJobService.this);
                try {
                    repository.refreshIfStale();
                } catch (Exception exception) {
                    shouldReschedule = true;
                    repository.saveError(exception.getMessage());
                }
                jobFinished(params, shouldReschedule);
            }
        }).start();
        return true;
    }

    @Override
    public boolean onStopJob(JobParameters params) {
        return true;
    }
}
