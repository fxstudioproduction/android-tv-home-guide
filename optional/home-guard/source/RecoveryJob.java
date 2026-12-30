package local.tvhome.homeguard;

import android.app.job.*;
import android.content.*;

public final class RecoveryJob extends JobService {
    static void schedule(Context context) {
        JobScheduler scheduler = context.getSystemService(JobScheduler.class);
        scheduler.schedule(new JobInfo.Builder(1, new ComponentName(context, RecoveryJob.class))
            .setPersisted(true).setPeriodic(15 * 60 * 1000L).build());
    }

    @Override public boolean onStartJob(JobParameters params) {
        startForegroundService(new Intent(this, Guard.class));
        return false;
    }

    @Override public boolean onStopJob(JobParameters params) { return false; }
}
