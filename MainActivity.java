package com.linkchoice.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.role.RoleManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    private static final int ROLE_REQUEST = 41;
    private SharedPreferences prefs;
    private LinearLayout page;
    private boolean dark;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("linkchoice", MODE_PRIVATE);
        dark = prefs.getBoolean("dark", false);
        String incoming = getIntent() != null ? getIntent().getDataString() : null;
        if (incoming != null && (incoming.startsWith("http://") || incoming.startsWith("https://"))) {
            showBrowserPicker(incoming);
        } else {
            showHome();
        }
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        String url = intent != null ? intent.getDataString() : null;
        if (url != null) showBrowserPicker(url);
    }

    private int bg() { return dark ? Color.rgb(17,24,39) : Color.rgb(245,247,251); }
    private int panel() { return dark ? Color.rgb(31,41,55) : Color.WHITE; }
    private int ink() { return dark ? Color.rgb(243,244,246) : Color.rgb(25,35,55); }
    private int muted() { return dark ? Color.rgb(156,163,175) : Color.rgb(105,116,137); }
    private int accent() { return Color.rgb(79,100,245); }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(radius); return d;
    }

    private TextView text(String value, int size, boolean bold, int color) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private void showHome() {
        page = column();
        page.setPadding(22, 34, 22, 24);
        page.setBackgroundColor(bg());

        TextView logo = text("◉  LinkChoice", 27, true, ink());
        page.addView(logo);
        TextView subtitle = text("Satu tautan, browser pilihanmu.", 14, false, muted());
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.topMargin = 7; page.addView(subtitle, sp);

        LinearLayout hero = column();
        hero.setPadding(20, 22, 20, 22);
        hero.setBackground(shape(dark ? Color.rgb(37,50,86) : Color.rgb(232,237,255), 24));
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, -2);
        hp.topMargin = 28; page.addView(hero, hp);
        hero.addView(text("Kamu yang menentukan.", 21, true, dark ? Color.WHITE : Color.rgb(38,55,125)));
        TextView hdesc = text("Setiap tautan bisa dibuka dengan browser berbeda. Tidak perlu mengubah pilihan browser terus-menerus.", 14, false, dark ? Color.rgb(220,226,255) : Color.rgb(69,83,135));
        hdesc.setLineSpacing(5, 1f);
        LinearLayout.LayoutParams hd = new LinearLayout.LayoutParams(-1, -2); hd.topMargin = 10;
        hero.addView(hdesc, hd);

        addSection("MULAI PAKAI");
        addAction("🌐", "Jadikan LinkChoice pemilih tautan", "Atur LinkChoice sebagai aplikasi browser default", () -> requestBrowserRole());
        addAction("↗", "Coba pilih browser", "Lihat browser yang tersedia di perangkat", () -> showBrowserPicker("https://www.google.com"));
        addSection("PENGATURAN");
        addAction("🌙", "Mode gelap", dark ? "Aktif — ketuk untuk mode terang" : "Nonaktif — ketuk untuk mode gelap", () -> {
            dark = !dark; prefs.edit().putBoolean("dark", dark).apply(); showHome();
        });
        addAction("🛡", "Privasi", "Riwayat tautan tidak disimpan oleh aplikasi", () -> new AlertDialog.Builder(this)
                .setTitle("Privasi LinkChoice")
                .setMessage("LinkChoice tidak menyimpan riwayat tautan, alamat yang dibuka, atau aktivitas browsing. Tautan diteruskan langsung ke browser yang kamu pilih.")
                .setPositiveButton("Mengerti", null).show());

        TextView foot = text("LINKCHOICE  •  Versi 1.0", 11, true, muted());
        foot.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams fp = new LinearLayout.LayoutParams(-1, -2); fp.topMargin = 28;
        page.addView(foot, fp);
        setContentView(page);
        getWindow().setStatusBarColor(bg());
        getWindow().setNavigationBarColor(bg());
        if (Build.VERSION.SDK_INT >= 23) getWindow().getDecorView().setSystemUiVisibility(dark ? 0 : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
    }

    private void addSection(String name) {
        TextView t = text(name, 11, true, muted());
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = 25; p.bottomMargin = 9; page.addView(t, p);
    }

    private void addAction(String emoji, String title, String desc, Runnable action) {
        LinearLayout card = new LinearLayout(this);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(15, 14, 14, 14);
        card.setBackground(shape(panel(), 18));
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
        cp.bottomMargin = 9; page.addView(card, cp);
        TextView ico = text(emoji, 23, false, accent());
        card.addView(ico);
        LinearLayout words = column();
        LinearLayout.LayoutParams wp = new LinearLayout.LayoutParams(0, -2, 1);
        wp.leftMargin = 14; card.addView(words, wp);
        words.addView(text(title, 15, true, ink()));
        TextView d = text(desc, 12, false, muted());
        LinearLayout.LayoutParams dp = new LinearLayout.LayoutParams(-1, -2); dp.topMargin = 4;
        words.addView(d, dp);
        TextView arrow = text("›", 26, false, muted()); card.addView(arrow);
        card.setOnClickListener(v -> action.run());
    }

    private void requestBrowserRole() {
        if (Build.VERSION.SDK_INT >= 29) {
            RoleManager rm = (RoleManager) getSystemService(ROLE_SERVICE);
            if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_BROWSER)) {
                if (rm.isRoleHeld(RoleManager.ROLE_BROWSER)) {
                    new AlertDialog.Builder(this).setMessage("LinkChoice sudah menjadi aplikasi browser default.").setPositiveButton("OK", null).show();
                } else startActivityForResult(rm.createRequestRoleIntent(RoleManager.ROLE_BROWSER), ROLE_REQUEST);
                return;
            }
        }
        new AlertDialog.Builder(this)
            .setTitle("Atur browser default")
            .setMessage("Buka Pengaturan Android → Aplikasi → Aplikasi default → Aplikasi browser, lalu pilih LinkChoice.")
            .setPositiveButton("Mengerti", null).show();
    }

    private void showBrowserPicker(String url) {
        List<ResolveInfo> browsers = findBrowsers();
        if (browsers.isEmpty()) {
            new AlertDialog.Builder(this).setTitle("Browser tidak ditemukan")
                .setMessage("Pasang browser terlebih dahulu, lalu coba lagi.")
                .setPositiveButton("OK", (d,w) -> showHome()).show();
            return;
        }
        String host;
        try { host = Uri.parse(url).getHost(); if (host == null) host = url; }
        catch (Exception e) { host = url; }
        String[] names = new String[browsers.size()];
        for (int i=0; i<browsers.size(); i++) names[i] = browsers.get(i).loadLabel(getPackageManager()).toString();

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Buka dengan browser")
            .setMessage(host + "\n\nPilih aplikasi untuk membuka tautan ini.")
            .setAdapter(new android.widget.ArrayAdapter<String>(this, android.R.layout.select_dialog_item, names), (dialog, which) -> {
                ResolveInfo ri = browsers.get(which);
                Intent open = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                open.setComponent(new ComponentName(ri.activityInfo.packageName, ri.activityInfo.name));
                open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                try { startActivity(open); }
                catch (Exception e) { Toast.makeText(this, "Browser tidak bisa dibuka.", Toast.LENGTH_SHORT).show(); showHome(); }
            })
            .setNegativeButton("Batal", (d,w) -> showHome())
            .setOnCancelListener(d -> showHome());
        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(v -> {
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(accent());
        });
        dialog.show();
    }

    private List<ResolveInfo> findBrowsers() {
        Intent query = new Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com"));
        query.addCategory(Intent.CATEGORY_BROWSABLE);
        List<ResolveInfo> all = getPackageManager().queryIntentActivities(query, PackageManager.MATCH_DEFAULT_ONLY);
        List<ResolveInfo> result = new ArrayList<>();
        for (ResolveInfo ri : all) {
            if (ri.activityInfo != null && !ri.activityInfo.packageName.equals(getPackageName())) {
                boolean duplicate = false;
                for (ResolveInfo old : result) if (old.activityInfo.packageName.equals(ri.activityInfo.packageName)) duplicate = true;
                if (!duplicate) result.add(ri);
            }
        }
        return result;
    }
}
