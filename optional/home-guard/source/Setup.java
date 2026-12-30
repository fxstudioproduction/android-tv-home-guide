package local.tvhome.homeguard;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
public final class Setup extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        RecoveryJob.schedule(this);
        startForegroundService(new Intent(this, Guard.class));
        finish();
    }
}
