package local.tvhome.launcher;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityEvent;

public final class FilmButton extends AccessibilityService {
    private static final int TCL_FILM_BUTTON = 4057;

    private static final int TCL_YOUTUBE_BUTTON = 4065;

    @Override protected void onServiceConnected() {
        if (!android.os.Build.DEVICE.startsWith("G10")) return;
        int bootCount = Settings.Global.getInt(getContentResolver(), Settings.Global.BOOT_COUNT, -1);
        android.content.SharedPreferences prefs = getSharedPreferences("startup", MODE_PRIVATE);
        if (bootCount < 0 || bootCount == prefs.getInt("lastBoot", -1)) return;
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (bootCount == prefs.getInt("lastBoot", -1)) return;
            startActivity(new Intent(this, Home.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            prefs.edit().putInt("lastBoot", bootCount).apply();
        }, 4000);
    }

    @Override protected boolean onKeyEvent(KeyEvent event) {
        boolean youtube = ((event.getKeyCode() == KeyEvent.KEYCODE_BUTTON_3
                && event.getScanCode() == 240)
            || (event.getKeyCode() == TCL_YOUTUBE_BUTTON && event.getScanCode() == 245))
            && event.getDevice() != null
            && event.getDevice().getName().equals("BT_RC833A_B5 Consumer Control");
        if (youtube) {
            Intent smartTube = getPackageManager().getLeanbackLaunchIntentForPackage("org.smarttube.stable");
            if (smartTube == null) return false;
            if (event.getAction() == KeyEvent.ACTION_UP && !event.isCanceled()) {
                startActivity(smartTube.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            }
            return true;
        }
        if (event.getKeyCode() != TCL_FILM_BUTTON) return false;
        if (event.getAction() == KeyEvent.ACTION_UP && !event.isCanceled()) {
            Intent browser = getPackageManager().getLeanbackLaunchIntentForPackage("com.phlox.tvwebbrowser.gecko");
            if (browser != null) startActivity(browser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        }
        return true;
    }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) {}
    @Override public void onInterrupt() {}
}
