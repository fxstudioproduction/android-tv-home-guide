package local.tvhome.homeguard;
import android.content.*;
public final class Boot extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction()) ||
                Intent.ACTION_LOCKED_BOOT_COMPLETED.equals(intent.getAction()))
            context.startForegroundService(new Intent(context, Guard.class));
    }
}
