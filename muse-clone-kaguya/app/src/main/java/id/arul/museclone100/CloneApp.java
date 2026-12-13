package id.arul.museclone100;

import android.app.Application;
import android.os.Build;
import android.webkit.WebView;

/**
 * Each slot runs in its own process (:s1 .. :s100). On Android 9+ the
 * WebView data directory suffix isolates cookies/storage per slot, so
 * 100 Muse accounts stay logged in independently.
 */
public class CloneApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        String proc = currentProcessName();
        if (proc != null && proc.contains(":s") && Build.VERSION.SDK_INT >= 28) {
            String suffix = proc.substring(proc.indexOf(":s") + 1); // "s12"
            try {
                WebView.setDataDirectorySuffix(suffix);
            } catch (IllegalStateException ignored) {
                // WebView already initialized in this process; suffix stays default.
            }
        }
    }

    private String currentProcessName() {
        if (Build.VERSION.SDK_INT >= 28) {
            return Application.getProcessName();
        }
        try {
            java.io.BufferedReader r = new java.io.BufferedReader(
                    new java.io.FileReader("/proc/self/cmdline"));
            String line = r.readLine();
            r.close();
            return line == null ? null : line.trim();
        } catch (Exception e) {
            return null;
        }
    }
}
