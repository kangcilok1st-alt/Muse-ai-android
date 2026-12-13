package id.arul.museclone100;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Switch;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Muse Clone 100 — 100 isolated Muse account slots.
 * Matches the original v1 behaviour: navy header with "No. 1-100" + "Menu",
 * search by number/name/note, filters Semua/Sesi/Kosong/Pin, pinned slots
 * sorted to the top, per-slot Reset/Edit/Buka, HP/PC mode label, and the
 * exact Edit / Reset dialogs.
 */
public class MainActivity extends Activity {
    // Kaguya theme: Shuchiin academy ink-navy, ribbon red, thin gold.
    private static final int NAVY = Color.parseColor("#0B1026");
    private static final int BLUE = Color.parseColor("#C81E3A"); // ribbon red (primary)
    private static final int BG = Color.parseColor("#0E1226");
    private static final int CARD = Color.argb(216, 23, 29, 56); // semi-transparent over Kaguya bg
    private static final int CARD_LINE = Color.parseColor("#2A3358");
    private static final int GOLD = Color.parseColor("#C9A227");
    private static final int IVORY = Color.parseColor("#F5F0E6");
    private static final int MUTED = Color.parseColor("#A7AEC7");
    private static final int RED = Color.parseColor("#FF5C73");
    private static final int GREEN = Color.parseColor("#5FD68B");
    private static final int GREEN_BG = Color.parseColor("#123524");
    private static final int DARK = IVORY;

    private SlotStore store;
    private final List<SlotStore.Slot> all = new ArrayList<>();
    private final List<SlotStore.Slot> shown = new ArrayList<>();
    private String query = "";
    private int filter = 0; // 0 Semua, 1 Sesi, 2 Kosong, 3 Pin
    private TextView subtitle;
    private final Button[] chips = new Button[4];
    private SlotAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        store = new SlotStore(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundResource(R.drawable.kaguya_bg);

        // Header
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setBackground(headerGradient());
        header.setPadding(dp(16), dp(18), dp(16), dp(14));

        LinearLayout titleRow = new LinearLayout(this);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = text("♥ Muse Clone Kaguya", 21, IVORY, true);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        titleRow.addView(title);
        TextView range = text("No. 1-100", 13, Color.WHITE, true);
        range.setBackground(roundedStroke(BLUE, GOLD, dp(10)));
        range.setPadding(dp(12), dp(7), dp(12), dp(7));
        titleRow.addView(range);
        Button menu = new Button(this);
        menu.setText("Menu");
        menu.setAllCaps(false);
        menu.setTextSize(13);
        menu.setTextColor(NAVY);
        menu.setBackground(roundedStroke(GOLD, GOLD, dp(10)));
        menu.setPadding(dp(14), dp(4), dp(14), dp(4));
        LinearLayout.LayoutParams menuLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        menuLp.leftMargin = dp(8);
        menu.setLayoutParams(menuLp);
        menu.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { showMenu(); }
        });
        titleRow.addView(menu);
        header.addView(titleRow);

        subtitle = text("", 13, Color.parseColor("#D8C98A"), false);
        subtitle.setPadding(0, dp(4), 0, dp(2));
        header.addView(subtitle);
        TextView tagline = text("♡ Perang cinta dimulai dari strategi — gengsi boleh, kalah jangan.",
                11, Color.parseColor("#E8A7B4"), false);
        tagline.setTypeface(Typeface.DEFAULT, Typeface.ITALIC);
        tagline.setPadding(0, 0, 0, dp(12));
        header.addView(tagline);

        EditText search = new EditText(this);
        search.setHint("Cari nomor (1-100), nama akun, atau catatan...");
        search.setSingleLine(true);
        search.setTextSize(14);
        search.setTextColor(IVORY); search.setHintTextColor(MUTED); search.setBackground(roundedStroke(CARD, GOLD, dp(12)));
        search.setPadding(dp(14), dp(11), dp(14), dp(11));
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {
                query = s.toString().trim().toLowerCase(Locale.ROOT);
                refresh();
            }
            public void afterTextChanged(Editable s) {}
        });
        header.addView(search);
        root.addView(header);

        // Filter chips
        LinearLayout chipRow = new LinearLayout(this);
        chipRow.setOrientation(LinearLayout.HORIZONTAL);
        chipRow.setPadding(dp(12), dp(10), dp(12), dp(4));
        String[] labels = {"Semua", "Sesi", "Kosong", "Pin"};
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            Button chip = new Button(this);
            chip.setText(labels[i]);
            chip.setAllCaps(false);
            chip.setTextSize(13);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = dp(8);
            chip.setLayoutParams(lp);
            chip.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { filter = idx; refresh(); } });
            chips[i] = chip;
            chipRow.addView(chip);
        }
        root.addView(chipRow);

        ListView list = new ListView(this);
        list.setDivider(null);
        list.setPadding(dp(12), dp(4), dp(12), dp(12));
        list.setClipToPadding(false);
        adapter = new SlotAdapter();
        list.setAdapter(adapter);
        root.addView(list, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        reload();
    }

    private void showMenu() {
        int sessions = 0, pins = 0;
        for (SlotStore.Slot s : all) {
            if (s.hasSession) sessions++;
            if (s.pinned) pins++;
        }
        final int sCount = sessions, pCount = pins;
        new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle("♥ Menu")
                .setItems(new CharSequence[]{"Segarkan daftar", "Tentang aplikasi"},
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface d, int which) {
                                if (which == 0) {
                                    reload();
                                } else {
                                    new AlertDialog.Builder(MainActivity.this, android.R.style.Theme_Material_Dialog_Alert)
                                            .setTitle("♥ Muse Clone Kaguya")
                                            .setMessage("100 Slot Terisolasi • " + sCount + " Sesi Aktif • "
                                                    + (100 - sCount) + " Kosong • " + pCount + " Pin\n\n"
                                                    + "Setiap slot punya proses dan penyimpanan WebView sendiri, "
                                                    + "jadi 100 akun Muse bisa login bersamaan tanpa tercampur.")
                                            .setPositiveButton("TUTUP", null)
                                            .show();
                                }
                            }
                        })
                .show();
    }

    private void reload() {
        all.clear();
        for (int i = 1; i <= 100; i++) all.add(store.load(i));
        refresh();
    }

    private void refresh() {
        int sessions = 0, pins = 0;
        for (SlotStore.Slot s : all) {
            if (s.hasSession) sessions++;
            if (s.pinned) pins++;
        }
        subtitle.setText("100 Slot Terisolasi • " + sessions + " Sesi Aktif • "
                + (100 - sessions) + " Kosong • " + pins + " Pin");
        String[] labels = {"Semua (100)", "Sesi (" + sessions + ")",
                "Kosong (" + (100 - sessions) + ")", "Pin (" + pins + ")"};
        for (int i = 0; i < 4; i++) {
            chips[i].setText(labels[i]);
            boolean active = filter == i;
            chips[i].setBackground(roundedStroke(active ? BLUE : CARD, active ? GOLD : CARD_LINE, dp(20)));
            chips[i].setTextColor(active ? Color.WHITE : MUTED);
        }
        shown.clear();
        for (SlotStore.Slot s : all) {
            if (filter == 1 && !s.hasSession) continue;
            if (filter == 2 && s.hasSession) continue;
            if (filter == 3 && !s.pinned) continue;
            if (!query.isEmpty()) {
                String hay = (s.number + " " + s.name + " " + s.note).toLowerCase(Locale.ROOT);
                if (!hay.contains(query)) continue;
            }
            shown.add(s);
        }
        // Pinned slots float to the top; the rest stay in number order.
        Collections.sort(shown, new Comparator<SlotStore.Slot>() {
            public int compare(SlotStore.Slot a, SlotStore.Slot b) {
                if (a.pinned != b.pinned) return a.pinned ? -1 : 1;
                return a.number - b.number;
            }
        });
        adapter.notifyDataSetChanged();
    }

    private void openSlot(SlotStore.Slot s, boolean reset) {
        Intent intent = new Intent();
        intent.setClassName(getPackageName(),
                "id.arul.museclone100.Slot" + String.format(Locale.ROOT, "%03d", s.number));
        intent.putExtra("slot", s.number);
        intent.putExtra("reset", reset);
        startActivity(intent);
    }

    private void confirmReset(final SlotStore.Slot s) {
        new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle("🎀 Reset Data #" + String.format(Locale.ROOT, "%03d", s.number))
                .setMessage("Hapus seluruh cookie & storage WebView untuk \"" + s.name
                        + "\"? Slot lain tidak akan terpengaruh.")
                .setPositiveButton("RESET", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) { openSlot(s, true); }
                })
                .setNegativeButton("BATAL", null)
                .show();
    }

    private void editSlot(final SlotStore.Slot s) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(24), dp(12), dp(24), 0);

        box.addView(text("Nama Akun", 14, GOLD, true));
        final EditText name = new EditText(this);
        name.setSingleLine(true); name.setTextColor(IVORY);
        name.setText(s.name);
        name.setSelection(name.getText().length());
        box.addView(name);

        TextView noteLabel = text("Catatan Opsional (mis. email / label)", 14,
                GOLD, true);
        noteLabel.setPadding(0, dp(14), 0, 0);
        box.addView(noteLabel);
        final EditText note = new EditText(this);
        note.setSingleLine(true); note.setTextColor(IVORY);
        note.setText(s.note);
        box.addView(note);

        final CheckBox pin = new CheckBox(this);
        pin.setText("Pin akun ini ke posisi teratas (★)");
        pin.setTextSize(15); pin.setTextColor(IVORY);
        pin.setChecked(s.pinned);
        LinearLayout.LayoutParams pinLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pinLp.topMargin = dp(14);
        pin.setLayoutParams(pinLp);
        box.addView(pin);

        LinearLayout pcRow = new LinearLayout(this);
        pcRow.setOrientation(LinearLayout.HORIZONTAL);
        pcRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams pcLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pcLp.topMargin = dp(10);
        pcRow.setLayoutParams(pcLp);
        TextView pcLabel = text("Gunakan Mode PC (Desktop Browser)", 15, DARK, false);
        pcLabel.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        pcRow.addView(pcLabel);
        final Switch pc = new Switch(this);
        pc.setChecked(s.pcMode);
        pcRow.addView(pc);
        box.addView(pcRow);

        new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle("🎀 Edit #" + String.format(Locale.ROOT, "%03d", s.number))
                .setView(box)
                .setPositiveButton("SIMPAN", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        String n = name.getText().toString().trim();
                        s.name = n.isEmpty() ? "Akun Muse " + s.number : n;
                        s.note = note.getText().toString().trim();
                        s.pinned = pin.isChecked();
                        s.pcMode = pc.isChecked();
                        store.save(s);
                        refresh();
                    }
                })
                .setNegativeButton("BATAL", null)
                .show();
    }

    private class SlotAdapter extends BaseAdapter {
        public int getCount() { return shown.size(); }
        public Object getItem(int pos) { return shown.get(pos); }
        public long getItemId(int pos) { return shown.get(pos).number; }

        public View getView(int pos, View convertView, ViewGroup parent) {
            final SlotStore.Slot s = shown.get(pos);
            LinearLayout card = new LinearLayout(MainActivity.this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(roundedStroke(CARD, s.pinned ? GOLD : CARD_LINE, dp(16))); card.setElevation(dp(3));
            card.setPadding(dp(14), dp(12), dp(14), dp(12));
            LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cardLp.bottomMargin = dp(10);
            card.setLayoutParams(cardLp);

            LinearLayout top = new LinearLayout(MainActivity.this);
            top.setOrientation(LinearLayout.HORIZONTAL);
            top.setGravity(Gravity.CENTER_VERTICAL);

            TextView badge = text(String.format(Locale.ROOT, "%03d", s.number), 15,
                    s.hasSession ? GREEN : GOLD, true);
            badge.setBackground(rounded(s.hasSession ? GREEN_BG
                    : Color.parseColor("#2A1A2E"), dp(8)));
            badge.setPadding(dp(9), dp(7), dp(9), dp(7));
            top.addView(badge);

            LinearLayout mid = new LinearLayout(MainActivity.this);
            mid.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams midLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            midLp.leftMargin = dp(12);
            mid.setLayoutParams(midLp);
            mid.addView(text(s.name, 16, DARK, true));
            mid.addView(text(s.hasSession ? "● Sesi tersimpan" : "○ Belum login",
                    13, s.hasSession ? GREEN : MUTED, false));
            top.addView(mid);

            TextView mode = text(s.modeLabel(), 12, MUTED, true);
            mode.setBackground(roundedStroke(Color.parseColor("#101736"), GOLD, dp(8))); mode.setTextColor(GOLD);
            mode.setPadding(dp(9), dp(5), dp(9), dp(5));
            top.addView(mode);
            card.addView(top);

            LinearLayout actions = new LinearLayout(MainActivity.this);
            actions.setOrientation(LinearLayout.HORIZONTAL);
            actions.setGravity(Gravity.END);
            actions.setPadding(0, dp(10), 0, 0);
            actions.addView(actionButton("Reset", RED, Color.parseColor("#241426"),
                    new View.OnClickListener() { public void onClick(View v) { confirmReset(s); } }));
            actions.addView(actionButton("Edit", IVORY,
                    Color.parseColor("#232B4D"), new View.OnClickListener() { public void onClick(View v) { editSlot(s); } }));
            actions.addView(actionButton("Buka", Color.WHITE, BLUE, new View.OnClickListener() { public void onClick(View v) { openSlot(s, false); } }));
            card.addView(actions);
            return card;
        }
    }

    private Button actionButton(String label, int fg, int bg, View.OnClickListener click) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(14);
        b.setTextColor(fg);
        b.setBackground(roundedStroke(bg, bg == BLUE ? GOLD : CARD_LINE, dp(10)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = dp(8);
        b.setLayoutParams(lp);
        b.setOnClickListener(click);
        return b;
    }

    private TextView text(String value, int sp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private GradientDrawable headerGradient() {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{Color.argb(205, 11, 16, 38), Color.argb(190, 27, 16, 53),
                        Color.argb(205, 58, 15, 36)});
        g.setStroke(dp(1), GOLD);
        return g;
    }

    private GradientDrawable roundedStroke(int color, int stroke, int radius) {
        GradientDrawable g = rounded(color, radius);
        g.setStroke(dp(1), stroke);
        return g;
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(radius);
        return g;
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
