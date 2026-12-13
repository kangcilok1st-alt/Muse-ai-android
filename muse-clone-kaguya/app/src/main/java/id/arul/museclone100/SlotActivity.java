package id.arul.museclone100;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebStorage;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * One isolated Muse session. Launched through activity-aliases
 * Slot001..Slot100, each in its own process (:s1..:s100) with its own
 * WebView data directory, so cookies never mix between slots.
 *
 * A floating chip ("#014 • HP ▾") sits at the top-right, matching the
 * original v1. Tapping it opens the slot panel: previous/next slot,
 * HP/PC mode toggle (desktop vs mobile User-Agent), Reload, Beranda,
 * Reset Sesi Ini, Daftar 100 Akun, and a quick-switch search + list.
 */
public class SlotActivity extends Activity {
    private static final String HOME = "https://muse.ai";
    private static final String DESKTOP_UA =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 "
                    + "(KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36";
    // Kaguya theme: ink-navy, ribbon red, thin gold, ivory text.
    private static final int BLUE = Color.parseColor("#C81E3A");
    private static final int GOLD = Color.parseColor("#C9A227");
    private static final int CARD = Color.parseColor("#171D38");
    private static final int LINE = Color.parseColor("#2A3358");
    private static final int RED = Color.parseColor("#FF5C73");
    private static final int MUTED = Color.parseColor("#A7AEC7");
    private static final int DARK = Color.parseColor("#F5F0E6");

    private WebView web;
    private boolean pcMode;
    private TextView chip;
    private int slot;
    private SlotStore store;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        slot = getIntent().getIntExtra("slot", 1);
        boolean reset = getIntent().getBooleanExtra("reset", false);
        store = new SlotStore(this);

        web = new WebView(this);

        FrameLayout root = new FrameLayout(this);
        root.addView(web, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        chip = new TextView(this);
        chip.setTextColor(Color.parseColor("#F5F0E6"));
        chip.setTextSize(13);
        chip.setTypeface(Typeface.DEFAULT_BOLD);
        GradientDrawable chipBg = new GradientDrawable();
        chipBg.setColor(Color.argb(225, 11, 16, 38)); chipBg.setStroke(dp(1), GOLD);
        chipBg.setCornerRadius(dp(16));
        chip.setBackground(chipBg);
        chip.setPadding(dp(12), dp(6), dp(12), dp(6));
        FrameLayout.LayoutParams chipLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        chipLp.gravity = Gravity.TOP | Gravity.END;
        chipLp.topMargin = dp(10);
        chipLp.rightMargin = dp(10);
        chip.setLayoutParams(chipLp);
        chip.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { showPanel(); }
        });
        root.addView(chip);
        setContentView(root);
        updateChip();

        CookieManager cm = CookieManager.getInstance();
        cm.setAcceptCookie(true);
        cm.setAcceptThirdPartyCookies(web, true);

        if (reset) {
            clearSessionData();
            Toast.makeText(this, "Slot " + slot + " direset", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        WebSettings ws = web.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setDatabaseEnabled(true);
        ws.setSupportZoom(true);
        ws.setBuiltInZoomControls(true);
        ws.setDisplayZoomControls(false);
        ws.setMediaPlaybackRequiresUserGesture(false);
        applyMode(store.load(slot).pcMode);

        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                injectViewport();
            }
            @Override
            public void onPageFinished(WebView view, String url) {
                injectViewport();
                CookieManager.getInstance().flush();
                String cookies = CookieManager.getInstance().getCookie(HOME);
                boolean loggedIn = cookies != null && cookies.length() > 20
                        && url != null && !url.contains("/login") && !url.contains("/access");
                if (loggedIn) {
                    store.markSession(slot, true);
                }
            }
        });

        if (savedInstanceState != null) {
            web.restoreState(savedInstanceState);
        } else {
            web.loadUrl(HOME);
        }
    }

    private void updateChip() {
        chip.setText("🎀 #" + String.format(Locale.ROOT, "%03d", slot)
                + " • " + store.load(slot).modeLabel() + " ▾");
    }

    /**
     * HP/PC mode. Changing only the User-Agent is NOT enough: muse.ai
     * picks its layout from the viewport width (meta viewport
     * width=device-width + CSS media queries), so a phone-width viewport
     * stays mobile even with a desktop UA. PC mode therefore also forces
     * a 1280px layout viewport (injectViewport) with wide-viewport +
     * overview zoom-out; HP mode restores device-width.
     */
    private void applyMode(boolean pc) {
        pcMode = pc;
        WebSettings ws = web.getSettings();
        ws.setUserAgentString(pc ? DESKTOP_UA
                : WebSettings.getDefaultUserAgent(this));
        ws.setUseWideViewPort(pc);
        ws.setLoadWithOverviewMode(pc);
        ws.setSupportZoom(true);
        ws.setBuiltInZoomControls(true);
        ws.setDisplayZoomControls(false);
        if (!pc) web.setInitialScale(0);
        injectViewport();
    }

    /** Force the page layout width: 1280 (desktop) in PC mode. */
    private void injectViewport() {
        if (web == null) return;
        String content = pcMode ? "width=1280" : "width=device-width, initial-scale=1";
        web.evaluateJavascript(
                "(function(){var m=document.querySelector('meta[name=viewport]');"
                + "if(!m){m=document.createElement('meta');m.name='viewport';"
                + "(document.head||document.documentElement).appendChild(m);}"
                + "if(m.getAttribute('content')!=='" + content + "')"
                + "m.setAttribute('content','" + content + "');})();", null);
    }

    private void clearSessionData() {
        CookieManager cm = CookieManager.getInstance();
        cm.removeAllCookies(null);
        cm.flush();
        WebStorage.getInstance().deleteAllData();
        web.clearCache(true);
        web.clearHistory();
        store.markSession(slot, false);
    }

    private void openSlot(int number) {
        Intent intent = new Intent();
        intent.setClassName(getPackageName(),
                "id.arul.museclone100.Slot" + String.format(Locale.ROOT, "%03d", number));
        intent.putExtra("slot", number);
        startActivity(intent);
        finish();
    }

    private void showPanel() {
        final SlotStore.Slot current = store.load(slot);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(16), dp(20), dp(8));

        TextView title = text("🎀 #" + String.format(Locale.ROOT, "%03d", slot)
                + " • " + current.name, 18, DARK, true);
        box.addView(title);

        LinearLayout navRow = row(dp(12));
        navRow.addView(panelButton("◀ Sebelumnya", DARK, CARD,
                new View.OnClickListener() {
                    public void onClick(View v) { openSlot(slot == 1 ? 100 : slot - 1); }
                }), weightLp(0));
        navRow.addView(panelButton("Berikutnya ▶", DARK, CARD,
                new View.OnClickListener() {
                    public void onClick(View v) { openSlot(slot == 100 ? 1 : slot + 1); }
                }), weightLp(dp(8)));
        box.addView(navRow);

        LinearLayout midRow = row(dp(8));
        final Button modeBtn = panelButton(
                "Mode: " + current.modeLabel() + " (Ganti " + (current.pcMode ? "HP" : "PC") + ")",
                BLUE, CARD, null);
        midRow.addView(modeBtn, weightLp(0));
        midRow.addView(panelButton("Reload", DARK, CARD,
                new View.OnClickListener() {
                    public void onClick(View v) { web.reload(); }
                }), weightLp(dp(8)));
        midRow.addView(panelButton("Beranda", DARK, CARD,
                new View.OnClickListener() {
                    public void onClick(View v) { web.loadUrl(HOME); }
                }), weightLp(dp(8)));
        box.addView(midRow);

        LinearLayout actRow = row(dp(8));
        actRow.addView(panelButton("Reset Sesi Ini", RED, CARD,
                new View.OnClickListener() {
                    public void onClick(View v) {
                        clearSessionData();
                        Toast.makeText(SlotActivity.this,
                                "Sesi slot " + slot + " direset", Toast.LENGTH_SHORT).show();
                        web.loadUrl(HOME);
                    }
                }), weightLp(0));
        actRow.addView(panelButton("Daftar 100 Akun", Color.WHITE, BLUE,
                new View.OnClickListener() {
                    public void onClick(View v) {
                        Intent intent = new Intent(SlotActivity.this, MainActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                        startActivity(intent);
                        finish();
                    }
                }), weightLp(dp(8)));
        box.addView(actRow);

        final EditText quick = new EditText(this);
        quick.setHint("Pindah cepat: ketik nomor (1-100) atau nama...");
        quick.setSingleLine(true);
        quick.setTextSize(14); quick.setTextColor(DARK); quick.setHintTextColor(MUTED);
        GradientDrawable quickBg = new GradientDrawable();
        quickBg.setColor(CARD);
        quickBg.setCornerRadius(dp(12));
        quickBg.setStroke(dp(1), GOLD);
        quick.setBackground(quickBg);
        quick.setPadding(dp(14), dp(11), dp(14), dp(11));
        LinearLayout.LayoutParams quickLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        quickLp.topMargin = dp(14);
        quick.setLayoutParams(quickLp);
        box.addView(quick);

        final List<SlotStore.Slot> all = new ArrayList<>();
        for (int i = 1; i <= 100; i++) all.add(store.load(i));
        final List<SlotStore.Slot> shown = new ArrayList<>(all);

        ListView list = new ListView(this);
        list.setDividerHeight(dp(1)); list.setDivider(new android.graphics.drawable.ColorDrawable(LINE));
        LinearLayout.LayoutParams listLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(260));
        listLp.topMargin = dp(6);
        list.setLayoutParams(listLp);
        final BaseAdapter listAdapter = new BaseAdapter() {
            public int getCount() { return shown.size(); }
            public Object getItem(int pos) { return shown.get(pos); }
            public long getItemId(int pos) { return shown.get(pos).number; }
            public View getView(int pos, View convertView, ViewGroup parent) {
                SlotStore.Slot s = shown.get(pos);
                LinearLayout item = new LinearLayout(SlotActivity.this);
                item.setOrientation(LinearLayout.VERTICAL);
                item.setPadding(dp(6), dp(10), dp(6), dp(10));
                item.addView(text("#" + String.format(Locale.ROOT, "%03d", s.number)
                        + " " + s.name, 16, DARK, false));
                item.addView(text((s.hasSession ? "Sesi tersimpan" : "Kosong")
                        + " • " + s.modeLabel(), 13, MUTED, false));
                return item;
            }
        };
        list.setAdapter(listAdapter);
        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> parent, View view, int pos, long id) {
                int target = shown.get(pos).number;
                if (target != slot) openSlot(target);
            }
        });
        box.addView(list);

        quick.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {
                String q = s.toString().trim().toLowerCase(Locale.ROOT);
                shown.clear();
                for (SlotStore.Slot sl : all) {
                    if (q.isEmpty()
                            || (sl.number + " " + sl.name).toLowerCase(Locale.ROOT).contains(q)) {
                        shown.add(sl);
                    }
                }
                listAdapter.notifyDataSetChanged();
            }
            public void afterTextChanged(Editable s) {}
        });

        final AlertDialog dialog = new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert)
                .setView(box)
                .setPositiveButton("TUTUP", null)
                .create();

        modeBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                boolean pc = store.toggleMode(slot);
                applyMode(pc);
                updateChip();
                modeBtn.setText("Mode: " + (pc ? "PC" : "HP")
                        + " (Ganti " + (pc ? "HP" : "PC") + ")");
                web.reload();
                Toast.makeText(SlotActivity.this,
                        "Mode " + (pc ? "PC (Desktop)" : "HP"), Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }

    private LinearLayout row(int topMargin) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = topMargin;
        r.setLayoutParams(lp);
        return r;
    }

    private LinearLayout.LayoutParams weightLp(int leftMargin) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        lp.leftMargin = leftMargin;
        return lp;
    }

    private Button panelButton(String label, int fg, int bg, View.OnClickListener click) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(14);
        b.setTextColor(fg);
        GradientDrawable g = new GradientDrawable();
        g.setColor(bg);
        g.setCornerRadius(dp(10)); g.setStroke(dp(1), bg == BLUE ? GOLD : LINE);
        b.setBackground(g);
        if (click != null) b.setOnClickListener(click);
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

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (web != null) web.saveState(outState);
    }

    @Override
    protected void onPause() {
        super.onPause();
        CookieManager.getInstance().flush();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK && web != null && web.canGoBack()) {
            web.goBack();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }
}
