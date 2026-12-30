package local.tvhome.homeguard;

import android.app.*;
import android.content.Intent;
import android.os.*;
import android.provider.Settings;

public final class Guard extends Service {
    private static final String SERVICE =
        "dev.vodik7.tvquickactions.free/dev.vodik7.tvquickactions.KeyAccessibilityService";
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable check = this::checkService;

    @Override public void onCreate() {
        super.onCreate();
        NotificationManager manager = getSystemService(NotificationManager.class);
        manager.createNotificationChannel(new NotificationChannel(
            "home-guard", "Ripristino del tasto Home", NotificationManager.IMPORTANCE_LOW));
        startForeground(1, new Notification.Builder(this, "home-guard")
            .setSmallIcon(android.R.drawable.ic_menu_manage)
            .setContentTitle("TV Home · Tasto Home")
            .setContentText("Controllo locale di tvQuickActions")
            .setOngoing(true).build());
        handler.post(check);
    }

    private void checkService() {
        try {
            String services = Settings.Secure.getString(getContentResolver(),
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
            boolean knownServices = SERVICE.equals(services);
            if (services != null) {
                java.util.Set<android.content.ComponentName> enabled = new java.util.HashSet<>();
                for (String name : services.split(":"))
                    enabled.add(android.content.ComponentName.unflattenFromString(name));
                knownServices |= enabled.size() == 2 &&
                    enabled.contains(android.content.ComponentName.unflattenFromString(SERVICE)) &&
                    enabled.contains(android.content.ComponentName.unflattenFromString("local.tvhome.launcher/.FilmButton"));
            }
            if (knownServices && Settings.Secure.getInt(getContentResolver(),
                    Settings.Secure.ACCESSIBILITY_ENABLED, 0) == 0) {
                Settings.Secure.putInt(getContentResolver(), Settings.Secure.ACCESSIBILITY_ENABLED, 1);
                android.util.Log.i("TvHomeGuard", "tvQuickActions ripristinato");
            }
        } catch (SecurityException ignored) {
            // The TV's setup must grant this permission explicitly.
        }
        handler.postDelayed(check, 15000);
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override public IBinder onBind(Intent intent) { return null; }

    @Override public void onDestroy() {
        handler.removeCallbacks(check);
        super.onDestroy();
    }
}
