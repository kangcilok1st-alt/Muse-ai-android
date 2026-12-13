package id.arul.museclone100;

import android.content.Context;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Properties;

/** Slot metadata stored as one properties file per slot (cross-process safe). */
public class SlotStore {
    public static class Slot {
        public int number;
        public String name;
        public String note;
        public boolean pinned;
        public boolean hasSession;
        public boolean pcMode;

        public String modeLabel() {
            return pcMode ? "PC" : "HP";
        }
    }

    private final File dir;

    public SlotStore(Context ctx) {
        dir = new File(ctx.getFilesDir(), "slots");
        //noinspection ResultOfMethodCallIgnored
        dir.mkdirs();
    }

    private File file(int n) {
        return new File(dir, "slot_" + n + ".properties");
    }

    public Slot load(int n) {
        Slot s = new Slot();
        s.number = n;
        s.name = "Akun Muse " + n;
        s.note = "";
        s.pinned = false;
        s.hasSession = false;
        s.pcMode = false;
        File f = file(n);
        if (f.exists()) {
            Properties p = new Properties();
            try (FileInputStream in = new FileInputStream(f)) {
                p.load(in);
                s.name = p.getProperty("name", s.name);
                s.note = p.getProperty("note", "");
                s.pinned = "1".equals(p.getProperty("pinned", "0"));
                s.hasSession = "1".equals(p.getProperty("session", "0"));
                s.pcMode = "1".equals(p.getProperty("pcmode", "0"));
            } catch (Exception ignored) {
            }
        }
        return s;
    }

    public void save(Slot s) {
        Properties p = new Properties();
        p.setProperty("name", s.name);
        p.setProperty("note", s.note);
        p.setProperty("pinned", s.pinned ? "1" : "0");
        p.setProperty("session", s.hasSession ? "1" : "0");
        p.setProperty("pcmode", s.pcMode ? "1" : "0");
        try (FileOutputStream out = new FileOutputStream(file(s.number))) {
            p.store(out, null);
        } catch (Exception ignored) {
        }
    }

    /** Called from the slot's own process when a login cookie is present. */
    public void markSession(int n, boolean active) {
        Slot s = load(n);
        if (s.hasSession != active) {
            s.hasSession = active;
            save(s);
        }
    }

    /** Toggle HP/PC mode for a slot; returns the new pcMode value. */
    public boolean toggleMode(int n) {
        Slot s = load(n);
        s.pcMode = !s.pcMode;
        save(s);
        return s.pcMode;
    }
}
