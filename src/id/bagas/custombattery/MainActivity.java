package id.bagas.custombattery;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;

/**
 * Custom Battery v2.8 — UI "toko stiker" (opsi 1 pilihan Bagas).
 * Hierarki tegas: navigasi bawah = MENU UTAMA (Beranda, Karakter, Tema,
 * Atur, Bantuan); chip kategori = sub-menu filter di dalam Beranda/Karakter;
 * slider kalibrasi hanya di Atur, opasitas hanya di Tema. Tidak ada lagi
 * semua kontrol ditumpuk di satu layar.
 */
public class MainActivity extends Activity {

    private static final int REQ_IMPORT = 41;
    private static final int REQ_POST_NOTIF = 42;
    private static final int REQ_IMPORT_PET = 43;

    // Palet: krem hangat, tinta, satu primary hijau baterai, aksen koral.
    private static final int BG = Color.parseColor("#FFFBF3");
    private static final int SURFACE = Color.parseColor("#FFFFFF");
    private static final int INK = Color.parseColor("#23201B");
    private static final int MUTED = Color.parseColor("#6F6A5E");
    private static final int PRIMARY = Color.parseColor("#0B7A43");
    private static final int PRIMARY_TINT = Color.parseColor("#E4F2E9");
    private static final int CORAL = Color.parseColor("#D94F26");
    private static final int CORAL_TINT = Color.parseColor("#FDEEE7");
    private static final int DIVIDER = Color.parseColor("#EDE4D3");
    private static final int[] PASTELS = {
        Color.parseColor("#FDE8EF"), Color.parseColor("#FFF3CF"),
        Color.parseColor("#E2F4E4"), Color.parseColor("#E1EFFA"),
        Color.parseColor("#F1E9FA"), Color.parseColor("#FDEEE7"),
    };

    private static final String[] DESTINATIONS = {"Beranda", "Karakter", "Tema", "Atur", "Bantuan"};

    private final List<View> pages = new ArrayList<View>();
    private final List<NavItem> navItems = new ArrayList<NavItem>();
    private int activePage = 0;

    private BarView previewBar;      // Beranda
    private BarView themePreviewBar; // Tema
    private TextView selectedName;
    private TextView statusLine;
    private TextView serviceStatus;
    private Button enableBtn;
    private LinearLayout berandaChips;
    private LinearLayout karakterChips;
    private GridLayout berandaGrid;
    private GridLayout karakterGrid;
    private LinearLayout themeList;
    private GridLayout presetGrid;
    private final List<BarView> presetBars = new ArrayList<BarView>();
    private Switch livingSwitch;
    private Switch livingSwitch2;
    private LinearLayout undoRow;
    private Switch masterSwitch;
    private EditText searchField;
    private static final int[] TILE_PILLS = {
        0xFFF27CA7, 0xFFF5B921, 0xFF35C759, 0xFF4AA3DF,
        0xFFF5B921, 0xFF9B6DD6, 0xFFF08A3C, 0xFF35C759, 0xFF2C3038,
    };
    private Switch serviceSwitch;
    private TextView hideAppsLabel;
    private TextView diagLabel;
    private TextView islandDiagLabel;
    private TextView petDiagLabel;
    private GridLayout petGrid;
    private final Handler diagHandler = new Handler(Looper.getMainLooper());
    private final Runnable diagUpdater = new Runnable() {
        @Override public void run() {
            try { updateBehaviorLabels(); } catch (Throwable ignored) { }
            diagHandler.postDelayed(this, 1000);
        }
    };
    private TextView notifStatus;
    private Button notifAccessBtn;
    private String activeCategory = "Semua";
    private String searchQuery = "";
    private String previousSelection = null;
    private Battery lastBattery = new Battery();
    private BroadcastReceiver batteryReceiver;
    private final Map<String, java.util.List<SeekBar>> sliders =
            new HashMap<String, java.util.List<SeekBar>>();
    private final Map<String, Integer> sliderMins = new HashMap<String, Integer>();

    private String tr(String s) { return I18n.t(this, s); }

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    // Haptik lewat view feedback: ikut setelan sistem, tanpa izin VIBRATE.
    private void hapticTap(View v) {
        v.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK);
    }
    private void hapticConfirm(View v) {
        v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null)
            activePage = Math.max(0, Math.min(5, savedInstanceState.getInt("activePage", 0)));
        CrashLog.install(this);
        if (Prefs.isCustom(this) && !Stickers.fileFor(this, Prefs.customId(this)).exists()) {
            Prefs.saveSelection(this, "builtin:chibi_cat");
            Toast.makeText(this, tr("Stiker tidak ditemukan, kembali ke Kucing Oren"),
                    Toast.LENGTH_LONG).show();
        }
        setContentView(buildScreen());
        batteryReceiver = new BroadcastReceiver() {
            @Override public void onReceive(Context context, Intent intent) {
                lastBattery = Battery.fromIntent(intent);
                if (previewBar != null) previewBar.setBattery(lastBattery);
                if (themePreviewBar != null) themePreviewBar.setBattery(lastBattery);
                for (BarView b : presetBars) b.setBattery(lastBattery);
                updateSelectedName();
            }
        };
        registerReceiver(batteryReceiver, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        lastBattery = Battery.current(this);
        refreshAll();
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt("activePage", activePage);
    }

    @Override protected void onResume() {
        super.onResume(); refreshAll();
        diagHandler.removeCallbacks(diagUpdater);
        diagHandler.postDelayed(diagUpdater, 1000);
    }
    @Override protected void onPause() {
        diagHandler.removeCallbacks(diagUpdater);
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        try { unregisterReceiver(batteryReceiver); } catch (Exception ignored) { }
        super.onDestroy();
    }

    // ============================================================ kerangka
    private View buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(new MeshBackground());

        FrameLayout content = new FrameLayout(this);
        pages.clear();
        pages.add(buildBeranda());
        pages.add(buildKarakter());
        pages.add(buildTema());
        pages.add(buildAtur());
        pages.add(buildBantuan());
        pages.add(buildPet()); // halaman Pet (bukan nav utama)
        for (int i = 0; i < pages.size(); i++) {
            pages.get(i).setVisibility(i == activePage ? View.VISIBLE : View.GONE);
            content.addView(pages.get(i), new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT));
        }
        root.addView(content, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        root.addView(buildBottomNav());
        return root;
    }

    private void showPage(int index) {
        activePage = index;
        for (int i = 0; i < pages.size(); i++)
            pages.get(i).setVisibility(i == index ? View.VISIBLE : View.GONE);
        for (int i = 0; i < navItems.size(); i++) navItems.get(i).setActive(i == index);
        refreshAll();
    }

    /** Navigasi bawah = menu utama. Ikon digambar programatis, label jelas. */
    private View buildBottomNav() {
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setBackground(gradient(SURFACE, Color.parseColor("#FFF6E8"), 0));
        nav.setElevation(dp(8));
        nav.setPadding(dp(8), dp(6), dp(8), dp(8));
        // garis atas tipis
        View topLine = new View(this);
        topLine.setBackgroundColor(DIVIDER);
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.addView(topLine, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(1)));
        wrap.addView(nav);
        navItems.clear();
        for (int i = 0; i < DESTINATIONS.length; i++) {
            final int idx = i;
            NavItem item = new NavItem(this, i, DESTINATIONS[i]);
            item.setActive(i == activePage);
            pressable(item);
            item.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    if (idx != activePage) hapticTap(v);
                    showPage(idx);
                }
            });
            navItems.add(item);
            nav.addView(item, new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        }
        return wrap;
    }

    private class NavItem extends LinearLayout {
        private final NavIcon icon;
        private final TextView text;
        private final FrameLayout iconWrap;
        NavItem(Context c, int kind, String labelText) {
            super(c);
            setOrientation(VERTICAL);
            setGravity(Gravity.CENTER);
            setPadding(dp(4), dp(4), dp(4), dp(4));
            setMinimumHeight(dp(60));
            iconWrap = new FrameLayout(c);
            iconWrap.setPadding(dp(13), dp(4), dp(13), dp(4));
            icon = new NavIcon(c, kind);
            iconWrap.addView(icon, new FrameLayout.LayoutParams(dp(26), dp(26)));
            addView(iconWrap, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT));
            text = label(labelText, 12, MUTED, false);
            text.setGravity(Gravity.CENTER);
            text.setPadding(0, dp(1), 0, 0);
            addView(text);
        }
        void setActive(boolean active) {
            icon.setActive(active);
            text.setTextColor(active ? PRIMARY : MUTED);
            text.setTypeface(active ? Fonts.bold(getContext())
                    : Fonts.medium(getContext()));
            iconWrap.setBackground(active ? gradient(Color.parseColor("#EAF6EE"),
                    Color.parseColor("#CDEBD7"), 18) : null);
        }
    }

    /** Ikon menu: rumah, paw, palet, gir, bantuan — bentuk sederhana, dua warna. */
    private class NavIcon extends View {
        private final int kind;
        private boolean active;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        NavIcon(Context c, int kind) { super(c); this.kind = kind; }
        void setActive(boolean a) { active = a; invalidate(); }
        @Override protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight();
            int color = active ? PRIMARY : MUTED;
            p.setColor(color);
            p.setStyle(Paint.Style.FILL);
            if (kind == 0) { // rumah
                Path path = new Path();
                path.moveTo(w * 0.5f, h * 0.10f);
                path.lineTo(w * 0.92f, h * 0.48f);
                path.lineTo(w * 0.80f, h * 0.48f);
                path.lineTo(w * 0.80f, h * 0.90f);
                path.lineTo(w * 0.58f, h * 0.90f);
                path.lineTo(w * 0.58f, h * 0.62f);
                path.lineTo(w * 0.42f, h * 0.62f);
                path.lineTo(w * 0.42f, h * 0.90f);
                path.lineTo(w * 0.20f, h * 0.90f);
                path.lineTo(w * 0.20f, h * 0.48f);
                path.lineTo(w * 0.08f, h * 0.48f);
                path.close();
                canvas.drawPath(path, p);
            } else if (kind == 1) { // paw
                canvas.drawOval(new RectF(w * 0.26f, h * 0.48f, w * 0.74f, h * 0.92f), p);
                float[][] toes = {{0.16f, 0.34f}, {0.38f, 0.18f}, {0.62f, 0.18f}, {0.84f, 0.34f}};
                for (float[] t : toes)
                    canvas.drawCircle(w * t[0], h * t[1], w * 0.11f, p);
            } else if (kind == 2) { // palet
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(w * 0.09f);
                canvas.drawCircle(w * 0.5f, h * 0.52f, w * 0.38f, p);
                p.setStyle(Paint.Style.FILL);
                canvas.drawCircle(w * 0.36f, h * 0.36f, w * 0.09f, p);
                canvas.drawCircle(w * 0.62f, h * 0.32f, w * 0.09f, p);
                canvas.drawCircle(w * 0.68f, h * 0.60f, w * 0.09f, p);
                canvas.drawCircle(w * 0.40f, h * 0.66f, w * 0.09f, p);
            } else if (kind == 3) { // gir
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(w * 0.11f);
                canvas.drawCircle(w * 0.5f, h * 0.5f, w * 0.20f, p);
                p.setStyle(Paint.Style.FILL);
                for (int i = 0; i < 8; i++) {
                    double a = i * Math.PI / 4;
                    float cx = w * 0.5f + (float) Math.cos(a) * w * 0.38f;
                    float cy = h * 0.5f + (float) Math.sin(a) * h * 0.38f;
                    canvas.drawCircle(cx, cy, w * 0.085f, p);
                }
            } else { // bantuan: lingkaran + tanda tanya
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(w * 0.09f);
                canvas.drawCircle(w * 0.5f, h * 0.5f, w * 0.40f, p);
                p.setStyle(Paint.Style.FILL);
                p.setTypeface(Fonts.bold(getContext()));
                p.setTextSize(h * 0.52f);
                p.setTextAlign(Paint.Align.CENTER);
                Paint.FontMetrics fm = p.getFontMetrics();
                canvas.drawText("?", w * 0.5f,
                        h * 0.5f - (fm.ascent + fm.descent) / 2f, p);
            }
        }
    }

    private ScrollView pageScroll(LinearLayout column) {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.TRANSPARENT);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(dp(16), dp(14), dp(16), dp(20));
        scroll.addView(column);
        return scroll;
    }

    // ============================================================ Beranda
    private View buildBeranda() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        LinearLayout col = new LinearLayout(this);
        ScrollView scroll = pageScroll(col);

        // Header ala referensi: logo hijau, judul dua warna, cari + lonceng
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.addView(new LogoView(this), new LinearLayout.LayoutParams(dp(60), dp(60)));
        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.setPadding(dp(12), 0, dp(6), 0);
        TextView title = label("", 26, INK, true);
        SpannableString ts = new SpannableString("Stickery");
        ts.setSpan(new ForegroundColorSpan(Color.parseColor("#159947")),
                5, ts.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        title.setText(ts);
        title.setSingleLine(true);
        titles.addView(title);
        TextView subtitle = label("Stiker Baterai · status bar lucu, baterai gemas!", 12, MUTED, false);
        subtitle.setSingleLine(true);
        subtitle.setEllipsize(android.text.TextUtils.TruncateAt.END);
        titles.addView(subtitle);
        head.addView(titles, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        // Ikon bahasa (globe + ID/EN) di samping ikon cari
        LinearLayout langBtn = new LinearLayout(this);
        langBtn.setOrientation(LinearLayout.HORIZONTAL);
        langBtn.setGravity(Gravity.CENTER);
        langBtn.setPadding(dp(8), 0, dp(10), 0);
        langBtn.setBackground(ripple(gradient(Color.WHITE,
                Color.parseColor("#FFF1DE"), 22)));
        langBtn.setElevation(dp(3));
        langBtn.addView(new CircleIconView(this, 2),
                new LinearLayout.LayoutParams(dp(26), dp(26)));
        TextView langCode = label(
                "en".equals(Prefs.language(this)) ? "EN" : "ID",
                13, INK, true);
        langCode.setPadding(dp(2), 0, 0, 0);
        langBtn.addView(langCode);
        langBtn.setContentDescription(tr("Ganti bahasa"));
        pressable(langBtn);
        langBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                hapticTap(v);
                showLanguageDialog();
            }
        });
        LinearLayout.LayoutParams langLp =
                new LinearLayout.LayoutParams(dp(66), dp(44));
        langLp.rightMargin = dp(8);
        head.addView(langBtn, langLp);
        CircleIconView searchBtn = new CircleIconView(this, 0);
        searchBtn.setContentDescription(tr("Cari stiker"));
        pressable(searchBtn);
        searchBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                hapticTap(v);
                showPage(1);
                if (searchField != null) searchField.requestFocus();
            }
        });
        LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(dp(44), dp(44));
        sbLp.rightMargin = dp(8);
        head.addView(searchBtn, sbLp);
        CircleIconView bellBtn = new CircleIconView(this, 1);
        bellBtn.setContentDescription(tr("Bantuan dan pengaturan"));
        pressable(bellBtn);
        bellBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { hapticTap(v); showPage(3); }
        });
        head.addView(bellBtn, new LinearLayout.LayoutParams(dp(44), dp(44)));
        col.addView(head);

        // Kartu pratinjau live: panel hitam besar seperti referensi
        LinearLayout previewCard = card();
        previewCard.setPadding(dp(12), dp(12), dp(12), dp(8));
        LinearLayout.LayoutParams pcLp = matchWrap();
        pcLp.topMargin = dp(16);
        previewCard.setLayoutParams(pcLp);
        LinearLayout pcHead = new LinearLayout(this);
        pcHead.setOrientation(LinearLayout.HORIZONTAL);
        pcHead.setGravity(Gravity.CENTER_VERTICAL);
        TextView pcTitle = label("PRATINJAU STATUS BAR", 12, MUTED, true);
        pcTitle.setLetterSpacing(0.08f);
        pcHead.addView(pcTitle, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView live = label("\u25CF Live", 12, PRIMARY, true);
        live.setBackground(gradient(Color.parseColor("#EAF6EE"), PRIMARY_TINT, 12));
        live.setPadding(dp(10), dp(4), dp(10), dp(4));
        pcHead.addView(live);
        previewCard.addView(pcHead);
        previewBar = new BarView(this);
        previewBar.setBigPreview(true);
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(172));
        barLp.topMargin = dp(10);
        previewCard.addView(previewBar, barLp);
        selectedName = label("", 1, INK, false);
        selectedName.setVisibility(View.GONE);
        previewCard.addView(selectedName);
        LinearLayout footRow = new LinearLayout(this);
        footRow.setOrientation(LinearLayout.HORIZONTAL);
        footRow.setGravity(Gravity.CENTER_VERTICAL);
        footRow.setPadding(dp(4), dp(6), 0, 0);
        statusLine = label("", 12, MUTED, false);
        footRow.addView(statusLine, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        masterSwitch = new Switch(this);
        masterSwitch.setChecked(Prefs.barEnabled(this));
        masterSwitch.setMinHeight(dp(48));
        masterSwitch.setTypeface(Fonts.medium(this));
        masterSwitch.setContentDescription(tr("Tampilkan bar custom"));
        masterSwitch.setOnCheckedChangeListener(masterListener());
        footRow.addView(masterSwitch);
        previewCard.addView(footRow);
        col.addView(previewCard);

        // Pintu masuk Screen Pet standalone
        LinearLayout petEntry = card();
        LinearLayout.LayoutParams peLp = matchWrap();
        peLp.topMargin = dp(12);
        petEntry.setLayoutParams(peLp);
        LinearLayout peRow = new LinearLayout(this);
        peRow.setOrientation(LinearLayout.HORIZONTAL);
        peRow.setGravity(Gravity.CENTER_VERTICAL);
        ImageView peImg = new ImageView(this);
        peImg.setImageBitmap(petBitmap(Prefs.petId(this), "idle"));
        peRow.addView(peImg, new LinearLayout.LayoutParams(dp(56), dp(56)));
        LinearLayout peText = new LinearLayout(this);
        peText.setOrientation(LinearLayout.VERTICAL);
        peText.setPadding(dp(10), 0, 0, 0);
        peText.addView(label("Screen Pet", 17, INK, true));
        peText.addView(label("Teman kecil jalan di layar, bisa diseret & diketuk",
                12, MUTED, false));
        peRow.addView(peText, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        peRow.addView(label("\u203A", 20, MUTED, false));
        petEntry.addView(peRow);
        pressable(petEntry);
        petEntry.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { hapticTap(v); showPage(5); }
        });
        col.addView(petEntry);

        // Sub-menu: chip kategori
        berandaChips = chipRow();
        col.addView(chipScroll(berandaChips));

        LinearLayout gridHead = new LinearLayout(this);
        gridHead.setOrientation(LinearLayout.HORIZONTAL);
        gridHead.setGravity(Gravity.CENTER_VERTICAL);
        gridHead.setPadding(0, dp(14), 0, dp(4));
        gridHead.addView(label("Pilihan Stiker", 18, INK, true),
                new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView seeAll = label("Lihat Semua \u203A", 14, PRIMARY, true);
        seeAll.setMinHeight(dp(48));
        seeAll.setGravity(Gravity.CENTER_VERTICAL);
        seeAll.setPadding(dp(14), 0, dp(14), 0);
        seeAll.setBackground(ripple(gradient(
                Color.parseColor("#EAF6EE"), PRIMARY_TINT, 24)));
        seeAll.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { hapticTap(v); showPage(1); }
        });
        gridHead.addView(seeAll);
        col.addView(gridHead);

        Button berandaImport = importButton();
        LinearLayout.LayoutParams biLp = matchWrap();
        biLp.height = dp(52);
        biLp.topMargin = dp(4);
        biLp.bottomMargin = dp(6);
        col.addView(berandaImport, biLp);

        berandaGrid = new GridLayout(this);
        berandaGrid.setColumnCount(3);
        col.addView(berandaGrid);

        page.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        // Aksi utama selalu terlihat di Beranda
        LinearLayout applyWrap = new LinearLayout(this);
        applyWrap.setOrientation(LinearLayout.VERTICAL);
        applyWrap.setBackgroundColor(Color.TRANSPARENT);
        applyWrap.setPadding(dp(28), dp(8), dp(28), dp(10));
        Button apply = primaryButton("Terapkan Stiker  \u2192");
        apply.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                hapticConfirm(v);
                applySticker();
            }
        });
        applyWrap.addView(apply, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(60)));
        page.addView(applyWrap);
        return page;
    }

    private void applySticker() {
        if (!BarAccessibilityService.isEnabled(this)) {
            showDisclosure();
            return;
        }
        if (!Prefs.barEnabled(this)) {
            Prefs.saveBarEnabled(this, true);
            syncSwitches();
        }
        refreshAll();
        Toast.makeText(this, tr("Stiker diterapkan"), Toast.LENGTH_SHORT).show();
    }

    // ============================================================ Screen Pet
    private Bitmap petBitmap(String petId, String pose) {
        InputStream in = null;
        try {
            in = getAssets().open("pets/" + petId + "_" + pose + ".png");
            return BitmapFactory.decodeStream(in);
        } catch (Exception e) {
            return null;
        } finally {
            if (in != null) try { in.close(); } catch (Exception ignored) { }
        }
    }

    private void buildPetGrid() {
        if (petGrid == null) return;
        petGrid.removeAllViews();
        String selected = Prefs.petId(this);
        String[] petIds = PetView.petIds();
        String[] petNames = PetView.petNames();
        for (int i = 0; i < petIds.length; i++) {
            final String id = petIds[i];
            LinearLayout tile = new LinearLayout(this);
            tile.setOrientation(LinearLayout.VERTICAL);
            tile.setGravity(Gravity.CENTER_HORIZONTAL);
            tile.setPadding(dp(8), dp(10), dp(8), dp(10));
            boolean sel = id.equals(selected);
            tile.setBackground(gradient(PASTELS[i % PASTELS.length],
                    Color.WHITE, 18));
            if (sel) {
                GradientDrawable ring = new GradientDrawable();
                ring.setCornerRadius(dp(18));
                ring.setColor(Color.TRANSPARENT);
                ring.setStroke(dp(3), PRIMARY);
                tile.setForeground(ring);
            }
            ImageView img = new ImageView(this);
            img.setImageBitmap(petBitmap(id, "idle"));
            tile.addView(img, new LinearLayout.LayoutParams(dp(92), dp(92)));
            tile.addView(label(petNames[i], 14, INK, true));
            tile.addView(label(sel ? "Dipakai" : "Ketuk untuk pakai",
                    12, sel ? PRIMARY : MUTED, sel));
            tile.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    hapticConfirm(v);
                    Prefs.savePetId(MainActivity.this, id);
                    if (!Prefs.petEnabled(MainActivity.this))
                        Prefs.savePetEnabled(MainActivity.this, true);
                    buildPetGrid();
                    refreshAll();
                }
            });
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams(
                    GridLayout.spec(GridLayout.UNDEFINED, 1f),
                    GridLayout.spec(GridLayout.UNDEFINED, 1f));
            lp.width = 0;
            lp.setMargins(dp(5), dp(5), dp(5), dp(5));
            petGrid.addView(tile, lp);
        }
        // Pet dari gambar sendiri (Petku): tersimpan lokal, tekan lama hapus
        java.util.List<java.io.File> customs = CustomPets.list(this);
        for (int i = 0; i < customs.size(); i++) {
            final String id = CustomPets.idOf(customs.get(i));
            LinearLayout tile = new LinearLayout(this);
            tile.setOrientation(LinearLayout.VERTICAL);
            tile.setGravity(Gravity.CENTER_HORIZONTAL);
            tile.setPadding(dp(8), dp(10), dp(8), dp(10));
            boolean sel = id.equals(selected);
            tile.setBackground(gradient(
                    PASTELS[(petIds.length + i) % PASTELS.length],
                    Color.WHITE, 18));
            if (sel) {
                GradientDrawable ring = new GradientDrawable();
                ring.setCornerRadius(dp(18));
                ring.setColor(Color.TRANSPARENT);
                ring.setStroke(dp(3), PRIMARY);
                tile.setForeground(ring);
            }
            ImageView img = new ImageView(this);
            img.setImageBitmap(CustomPets.load(this, id));
            tile.addView(img, new LinearLayout.LayoutParams(dp(92), dp(92)));
            tile.addView(label(i == 0 ? "Petku" : "Petku " + (i + 1),
                    14, INK, true));
            tile.addView(label(sel ? "Dipakai" : "Ketuk untuk pakai",
                    12, sel ? PRIMARY : MUTED, sel));
            tile.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    hapticConfirm(v);
                    Prefs.savePetId(MainActivity.this, id);
                    if (!Prefs.petEnabled(MainActivity.this))
                        Prefs.savePetEnabled(MainActivity.this, true);
                    buildPetGrid();
                    refreshAll();
                }
            });
            tile.setOnLongClickListener(new View.OnLongClickListener() {
                @Override public boolean onLongClick(View v) {
                    hapticConfirm(v);
                    new AlertDialog.Builder(MainActivity.this)
                            .setTitle(tr("Hapus pet ini?"))
                            .setMessage(tr("Gambar pet dari galerimu dihapus "
                                    + "dari aplikasi. File aslinya di "
                                    + "galeri tidak ikut terhapus."))
                            .setNegativeButton(tr("Batal"), null)
                            .setPositiveButton(tr("Hapus"),
                                    new DialogInterface.OnClickListener() {
                                @Override public void onClick(
                                        DialogInterface d, int w) {
                                    CustomPets.delete(
                                            MainActivity.this, id);
                                    if (id.equals(Prefs.petId(
                                            MainActivity.this)))
                                        Prefs.savePetId(
                                                MainActivity.this, "realcat");
                                    buildPetGrid();
                                    refreshAll();
                                    Toast.makeText(MainActivity.this,
                                            tr("Pet dihapus"),
                                            Toast.LENGTH_SHORT).show();
                                }
                            }).show();
                    return true;
                }
            });
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams(
                    GridLayout.spec(GridLayout.UNDEFINED, 1f),
                    GridLayout.spec(GridLayout.UNDEFINED, 1f));
            lp.width = 0;
            lp.setMargins(dp(5), dp(5), dp(5), dp(5));
            petGrid.addView(tile, lp);
        }
    }

    private View buildPet() {
        LinearLayout col = new LinearLayout(this);
        ScrollView scroll = pageScroll(col);
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        TextView back = label("\u2039  ", 23, PRIMARY, true);
        back.setMinHeight(dp(48));
        back.setGravity(Gravity.CENTER_VERTICAL);
        back.setContentDescription(tr("Kembali ke Beranda"));
        back.setPadding(dp(14), 0, dp(14), 0);
        back.setBackground(ripple(gradient(
                Color.parseColor("#EAF6EE"), PRIMARY_TINT, 24)));
        back.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { hapticTap(v); showPage(0); }
        });
        head.addView(back);
        head.addView(label("Screen Pet", 23, INK, true));
        col.addView(head);
        TextView intro = label("Pet jalan, manjat, dan tidur di atas aplikasi "
                + "lain. Ketuk untuk lompat senang, seret untuk pindah, "
                + "lempar untuk jatuh. Berdiri sendiri: tetap jalan walau "
                + "bar baterai mati.", 14, MUTED, false);
        intro.setPadding(0, dp(4), 0, dp(4));
        col.addView(intro);

        LinearLayout mainCard = card();
        mainCard.addView(switchRow("Tampilkan Screen Pet",
                Prefs.petEnabled(this),
                new CompoundButton.OnCheckedChangeListener() {
                    @Override public void onCheckedChanged(CompoundButton b, boolean c) {
                        Prefs.savePetEnabled(MainActivity.this, c);
                        if (c && !BarAccessibilityService.isEnabled(
                                MainActivity.this)) showDisclosure();
                    }
                }));
        petDiagLabel = label("", 12, MUTED, false);
        petDiagLabel.setPadding(0, dp(4), 0, dp(2));
        mainCard.addView(petDiagLabel);
        col.addView(mainCard);

        col.addView(sectionTitle("Pilih pet"));
        Button customPetBtn = secondaryButton(
                "\uFF0B  Pet dari gambar sendiri");
        customPetBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                hapticTap(v);
                pickCustomPet();
            }
        });
        LinearLayout.LayoutParams cpLp = matchWrap();
        cpLp.height = dp(52);
        cpLp.bottomMargin = dp(6);
        col.addView(customPetBtn, cpLp);
        col.addView(infoDropdown("Tips gambar pet terbaik", new String[]{
                "PNG transparan hasilnya paling bagus dan bersih.",
                "Latar putih atau terang polos paling mudah dibuang "
                        + "otomatis; latar ramai hasil potongnya terbatas.",
                "Pilih gambar seluruh badan supaya pet terlihat utuh "
                        + "saat jalan dan manjat."
        }));
        petGrid = new GridLayout(this);
        petGrid.setColumnCount(2);
        col.addView(petGrid);
        buildPetGrid();

        col.addView(sectionTitle("Ukuran & kecepatan"));
        LinearLayout sizeCard = card();
        sizeCard.addView(slider("Ukuran pet", "petSize", 56, 128,
                Prefs.petSize(this)));
        sizeCard.addView(slider("Kecepatan jalan (%)", "petSpeed", 40, 200,
                Prefs.petSpeed(this)));
        col.addView(sizeCard);

        col.addView(sectionTitle("Perilaku"));
        LinearLayout behCard = card();
        behCard.addView(label("Pet muncul di", 14, INK, true));
        final String[] modeNames = {"Semua aplikasi", "Layar utama saja",
                "Pilih aplikasi"};
        final android.widget.RadioButton[] modeRadios =
                new android.widget.RadioButton[3];
        for (int i = 0; i < 3; i++) {
            final int modeIdx = i;
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(dp(48));
            row.addView(label(modeNames[i], 14, INK, false),
                    new LinearLayout.LayoutParams(0,
                            LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            android.widget.RadioButton rb = new android.widget.RadioButton(this);
            rb.setChecked(Prefs.petMode(this) == i);
            rb.setMinHeight(dp(48));
            modeRadios[i] = rb;
            row.addView(rb);
            View.OnClickListener pick = new View.OnClickListener() {
                @Override public void onClick(View v) {
                    hapticTap(v);
                    Prefs.savePetMode(MainActivity.this, modeIdx);
                    for (int j = 0; j < 3; j++)
                        modeRadios[j].setChecked(j == modeIdx);
                    if (modeIdx == 2) showPetAppsPicker();
                }
            };
            pressable(row);
            row.setPadding(dp(8), 0, dp(4), 0);
            row.setOnClickListener(pick);
            rb.setOnClickListener(pick);
            behCard.addView(row);
        }
        Button petAppsBtn = secondaryButton(
                "Pilih aplikasi tempat pet muncul");
        petAppsBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                hapticTap(v);
                Prefs.savePetMode(MainActivity.this, 2);
                for (int j = 0; j < 3; j++)
                    modeRadios[j].setChecked(j == 2);
                showPetAppsPicker();
            }
        });
        LinearLayout.LayoutParams paLp = matchWrap();
        paLp.height = dp(50);
        paLp.topMargin = dp(6);
        paLp.bottomMargin = dp(6);
        behCard.addView(petAppsBtn, paLp);
        behCard.addView(switchRow("Jalan diagonal (8 arah)",
                Prefs.petDiagonal(this),
                new CompoundButton.OnCheckedChangeListener() {
                    @Override public void onCheckedChanged(CompoundButton b, boolean c) {
                        Prefs.savePetDiagonal(MainActivity.this, c);
                    }
                }));
        behCard.addView(switchRow("Mode hantu (sentuhan tembus)",
                Prefs.petGhost(this),
                new CompoundButton.OnCheckedChangeListener() {
                    @Override public void onCheckedChanged(CompoundButton b, boolean c) {
                        Prefs.savePetGhost(MainActivity.this, c);
                    }
                }));
        behCard.addView(switchRow("Sembunyi saat ngetik",
                Prefs.petHideTyping(this),
                new CompoundButton.OnCheckedChangeListener() {
                    @Override public void onCheckedChanged(CompoundButton b, boolean c) {
                        Prefs.savePetHideTyping(MainActivity.this, c);
                    }
                }));
        behCard.addView(switchRow("Sembunyi saat main game",
                Prefs.petHideGame(this),
                new CompoundButton.OnCheckedChangeListener() {
                    @Override public void onCheckedChanged(CompoundButton b, boolean c) {
                        Prefs.savePetHideGame(MainActivity.this, c);
                    }
                }));
        behCard.addView(switchRow("Sembunyi saat layar penuh",
                Prefs.petHideFullscreen(this),
                new CompoundButton.OnCheckedChangeListener() {
                    @Override public void onCheckedChanged(CompoundButton b, boolean c) {
                        Prefs.savePetHideFullscreen(MainActivity.this, c);
                    }
                }));
        TextView note = label("Pet tidur sekitar 45 detik tiap beberapa saat "
                + "atau baterai sangat rendah, dan lemas di bawah 20%. "
                + "Mode hantu membuat pet tidak bisa diketuk/diseret, "
                + "cocok saat main game atau chat.", 12, MUTED, false);
        note.setPadding(0, dp(4), 0, dp(2));
        behCard.addView(note);
        col.addView(behCard);
        return scroll;
    }

    // ============================================================ Karakter
    private View buildKarakter() {
        LinearLayout col = new LinearLayout(this);
        ScrollView scroll = pageScroll(col);
        col.addView(label("Karakter", 23, INK, true));

        Button karakterImport = importButton();
        LinearLayout.LayoutParams kiLp = matchWrap();
        kiLp.height = dp(52);
        kiLp.topMargin = dp(12);
        col.addView(karakterImport, kiLp);
        LinearLayout.LayoutParams kiTipLp = matchWrap();
        kiTipLp.topMargin = dp(8);
        View importTips = infoDropdown("Tips impor stiker terbaik",
                new String[]{
                "PNG transparan hasilnya paling bagus dan bersih.",
                "Latar putih atau terang polos dibuang otomatis; "
                        + "latar ramai hasil potongnya terbatas.",
                "Pilih gambar subjek utuh supaya menyatu bagus dengan "
                        + "baterai di bar."
        });
        importTips.setLayoutParams(kiTipLp);
        col.addView(importTips);

        EditText search = new EditText(this);
        searchField = search;
        search.setHint(tr("Cari nama stiker"));
        search.setSingleLine(true);
        search.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        search.setTextColor(INK);
        search.setHintTextColor(MUTED);
        search.setTypeface(Fonts.medium(this));
        GradientDrawable searchBg = gradient(SURFACE, Color.parseColor("#FFFBF3"), 16);
        searchBg.setStroke(dp(1), DIVIDER);
        search.setBackground(searchBg);
        search.setPadding(dp(16), dp(12), dp(16), dp(12));
        search.setMinHeight(dp(52));
        LinearLayout.LayoutParams searchLp = matchWrap();
        searchLp.topMargin = dp(12);
        search.setLayoutParams(searchLp);
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                searchQuery = s.toString().trim().toLowerCase();
                buildGrids();
            }
            @Override public void afterTextChanged(Editable s) { }
        });
        col.addView(search);

        karakterChips = chipRow();
        col.addView(chipScroll(karakterChips));

        karakterGrid = new GridLayout(this);
        karakterGrid.setColumnCount(3);
        karakterGrid.setPadding(0, dp(6), 0, 0);
        col.addView(karakterGrid);

        undoRow = new LinearLayout(this);
        undoRow.setOrientation(LinearLayout.HORIZONTAL);
        undoRow.setGravity(Gravity.CENTER_VERTICAL);
        undoRow.setVisibility(View.GONE);
        col.addView(undoRow);

        TextView note = label("Tersimpan lokal di HP ini. Tahan stiker untuk menghapus.",
                12, MUTED, false);
        note.setPadding(0, dp(6), 0, 0);
        col.addView(note);
        return scroll;
    }

    // ============================================================ Tema
    private View buildTema() {
        LinearLayout col = new LinearLayout(this);
        ScrollView scroll = pageScroll(col);
        col.addView(label("Tema", 23, INK, true));

        LinearLayout previewCard = card();
        LinearLayout.LayoutParams pcLp = matchWrap();
        pcLp.topMargin = dp(14);
        previewCard.setLayoutParams(pcLp);
        previewCard.addView(label("PRATINJAU STATUS BAR", 12, MUTED, true));
        themePreviewBar = new BarView(this);
        themePreviewBar.setBackground(rounded(Color.TRANSPARENT, 14));
        themePreviewBar.setClipToOutline(true);
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(52));
        barLp.topMargin = dp(10);
        previewCard.addView(themePreviewBar, barLp);
        col.addView(previewCard);

        col.addView(sectionTitle("Gaya siap pakai"));
        TextView presetNote = label("Sekali ketuk langsung jadi. "
                + "Sesudahnya tetap bisa diubah manual di bawah dan di Atur.",
                12, MUTED, false);
        presetNote.setPadding(dp(2), 0, dp(2), dp(8));
        col.addView(presetNote);
        presetGrid = new GridLayout(this);
        presetGrid.setColumnCount(1); // 3 preset, kartu besar satu kolom
        col.addView(presetGrid);
        LinearLayout moveCard = card();
        moveCard.addView(switchRow("Karakter bergerak",
                Prefs.livingChar(this),
                new CompoundButton.OnCheckedChangeListener() {
                    @Override public void onCheckedChanged(CompoundButton b, boolean c) {
                        Prefs.saveLivingChar(MainActivity.this, c);
                        syncSwitches(); refreshPreviews();
                    }
                }));
        TextView moveNote = label("Mati = ikon di bar diam total, "
                + "tidak goyang/kedip/lompat. Gaya siap pakai tidak mengubah pilihan ini.",
                12, MUTED, false);
        moveNote.setPadding(0, dp(2), 0, dp(2));
        moveCard.addView(moveNote);
        col.addView(moveCard);

        col.addView(sectionTitle("Tema bar"));
        TextView autoNote = label(Prefs.autoTheme(this)
                ? "Tema otomatis aktif: ketuk tema untuk menjadikannya tema "
                        + (Prefs.isNight(this) ? "malam" : "siang") + "."
                : "Tema otomatis mati: tema pilihan dipakai terus.",
                12, MUTED, false);
        autoNote.setPadding(dp(2), 0, dp(2), dp(8));
        col.addView(autoNote);
        themeList = new LinearLayout(this);
        themeList.setOrientation(LinearLayout.VERTICAL);
        col.addView(themeList);

        col.addView(sectionTitle("Opasitas"));
        LinearLayout opacityCard = card();
        opacityCard.addView(slider("Opasitas latar (%)", "barOpacity", 55, 100,
                Prefs.barOpacity(this)));
        TextView note = label("Bawaan 100% (solid). Makin rendah makin tembus "
                + "wallpaper, tapi ikon sistem di bawahnya bisa mengintip.",
                12, MUTED, false);
        note.setPadding(0, dp(2), 0, dp(2));
        opacityCard.addView(note);
        col.addView(opacityCard);

        col.addView(sectionTitle("Ukuran"));
        LinearLayout clockCard = card();
        clockCard.addView(slider("Ukuran jam", "clockSize", 8, 18,
                Prefs.clockSize(this)));
        clockCard.addView(slider("Ukuran ikon notifikasi", "notifIconSize",
                7, 18, Prefs.notifIconSize(this)));
        clockCard.addView(slider("Ukuran wifi/sinyal", "wifiIconSize",
                7, 18, Prefs.wifiIconSize(this)));
        clockCard.addView(slider("Ukuran karakter/baterai (%)", "iconScale",
                55, 120, Prefs.iconScale(this)));
        TextView clockNote = label("Bawaan kecil dan seragam semua elemen. "
                + "Geser untuk mengubah, langsung terlihat di bar dan "
                + "pratinjau.", 12, MUTED, false);
        clockNote.setPadding(0, dp(2), 0, dp(2));
        clockCard.addView(clockNote);
        Button resetSizeBtn = secondaryButton("Reset ukuran ke bawaan");
        resetSizeBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                hapticConfirm(v);
                Prefs.sp(MainActivity.this).edit()
                        .putInt("clockSize", 12)
                        .putInt("notifIconSize", 10)
                        .putInt("wifiIconSize", 10)
                        .putInt("iconScale", 76)
                        .putInt("iconGap", 6).apply();
                syncSliders();
                refreshPreviews();
                Toast.makeText(MainActivity.this,
                        tr("Ukuran kembali ke bawaan kecil seragam"),
                        Toast.LENGTH_SHORT).show();
            }
        });
        LinearLayout.LayoutParams rsLp = matchWrap();
        rsLp.height = dp(50);
        rsLp.topMargin = dp(8);
        clockCard.addView(resetSizeBtn, rsLp);
        col.addView(clockCard);
        return scroll;
    }

    /** Kartu preset: pratinjau bar mini hidup (karakter + persen asli)
     *  digambar dengan nilai preset, ketuk untuk menerapkan seketika. */
    private void buildPresets() {
        if (presetGrid == null) return;
        presetGrid.removeAllViews();
        presetBars.clear();
        int active = Presets.activeIndex(this);
        for (int i = 0; i < Presets.ALL.length; i++) {
            final int idx = i;
            Presets.Preset preset = Presets.ALL[i];
            boolean selected = idx == active;
            LinearLayout cardView = new LinearLayout(this);
            cardView.setOrientation(LinearLayout.VERTICAL);
            cardView.setPadding(dp(10), dp(10), dp(10), dp(10));
            GradientDrawable bg = selected
                    ? gradient(Color.parseColor("#EAF6EE"), PRIMARY_TINT, 16)
                    : gradient(SURFACE, Color.parseColor("#FFFBF3"), 16);
            bg.setStroke(dp(selected ? 2 : 1), selected ? PRIMARY : DIVIDER);
            cardView.setBackground(ripple(bg));
            cardView.setElevation(dp(2));

            BarView mini = new BarView(this);
            mini.setPresetPreview(preset);
            mini.setBackground(rounded(Color.TRANSPARENT, 10));
            mini.setClipToOutline(true);
            presetBars.add(mini);
            cardView.addView(mini, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(56)));

            LinearLayout nameRow = new LinearLayout(this);
            nameRow.setOrientation(LinearLayout.HORIZONTAL);
            nameRow.setGravity(Gravity.CENTER_VERTICAL);
            nameRow.setPadding(0, dp(8), 0, 0);
            nameRow.addView(label(preset.name, 14, INK, true),
                    new LinearLayout.LayoutParams(0,
                            LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            if (selected) nameRow.addView(label("\u2713", 16, PRIMARY, true));
            cardView.addView(nameRow);
            TextView desc = label(preset.desc, 12, MUTED, false);
            desc.setPadding(0, dp(2), 0, 0);
            cardView.addView(desc);

            cardView.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    hapticConfirm(v);
                    Presets.apply(MainActivity.this, idx);
                    buildPresets();
                    buildThemes();
                    syncSliders();
                    syncSwitches();
                    refreshAll();
                    Toast.makeText(MainActivity.this,
                            tr("Gaya " + Presets.ALL[idx].name + " diterapkan"),
                            Toast.LENGTH_SHORT).show();
                }
            });
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams(
                    GridLayout.spec(i), GridLayout.spec(0, 1f));
            lp.width = 0;
            lp.setMargins(0, 0, 0, dp(10));
            presetGrid.addView(cardView, lp);
        }
    }

    private void buildThemes() {
        if (themeList == null) return;
        themeList.removeAllViews();
        int current = Prefs.effectiveTheme(this);
        for (int i = 0; i < Characters.THEMES.length; i++) {
            final int idx = i;
            Characters.Theme t = Characters.THEMES[i];
            final boolean locked = t.premium && !Prefs.isPersonal(this);
            boolean selected = idx == current;
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(12), dp(10), dp(12), dp(10));
            row.setMinimumHeight(dp(64));
            GradientDrawable rowBg = selected
                    ? gradient(Color.parseColor("#EAF6EE"), PRIMARY_TINT, 16)
                    : gradient(SURFACE, Color.parseColor("#FFFBF3"), 16);
            rowBg.setStroke(dp(selected ? 2 : 1), selected ? PRIMARY : DIVIDER);
            row.setBackground(ripple(rowBg));
            row.setElevation(dp(2));
            LinearLayout.LayoutParams rowLp = matchWrap();
            rowLp.bottomMargin = dp(8);
            row.setLayoutParams(rowLp);

            // mini status bar: latar tema, garis jam, pill baterai
            FrameLayout swatch = new FrameLayout(this);
            swatch.setBackground(gradient(lighten(t.bg, 0.18f), t.bg, 10));
            View clockLine = new View(this);
            clockLine.setBackground(rounded(t.fg, 3));
            FrameLayout.LayoutParams clockLp = new FrameLayout.LayoutParams(dp(30), dp(7));
            clockLp.gravity = Gravity.CENTER_VERTICAL | Gravity.LEFT;
            clockLp.leftMargin = dp(10);
            swatch.addView(clockLine, clockLp);
            View pill = new View(this);
            pill.setBackground(gradient(lighten(t.fill, 0.22f), darken(t.fill, 0.10f), 9));
            FrameLayout.LayoutParams pillLp = new FrameLayout.LayoutParams(dp(44), dp(20));
            pillLp.gravity = Gravity.CENTER_VERTICAL | Gravity.RIGHT;
            pillLp.rightMargin = dp(10);
            swatch.addView(pill, pillLp);
            row.addView(swatch, new LinearLayout.LayoutParams(dp(150), dp(40)));

            TextView name = label(t.name, 14, INK, selected);
            name.setPadding(dp(14), 0, 0, 0);
            row.addView(name, new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            TextView state = label(selected ? "\u2713" : (locked ? "Premium" : ""),
                    selected ? 17 : 12, locked ? CORAL : PRIMARY, true);
            row.addView(state);
            row.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    hapticTap(v);
                    if (locked) {
                        showPremiumDialog("Tema " + Characters.THEMES[idx].name);
                        return;
                    }
                    Prefs.sp(MainActivity.this).edit()
                            .putInt("presetId", -1).apply();
                    Prefs.saveTheme(MainActivity.this, idx);
                    buildPresets();
                    if (Prefs.autoTheme(MainActivity.this)) {
                        if (Prefs.isNight(MainActivity.this))
                            Prefs.saveDarkTheme(MainActivity.this, idx);
                        else
                            Prefs.saveLightTheme(MainActivity.this, idx);
                    }
                    buildThemes();
                    refreshAll();
                }
            });
            themeList.addView(row);
        }
    }

    // ============================================================ Atur
    private View buildAtur() {
        LinearLayout col = new LinearLayout(this);
        ScrollView scroll = pageScroll(col);
        col.addView(label("Atur", 23, INK, true));

        col.addView(sectionTitle("Bahasa"));
        LinearLayout langCard = card();
        final String[] langNames = {"Indonesia", "English"};
        final String[] langCodes = {"id", "en"};
        for (int i = 0; i < 2; i++) {
            final int li = i;
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(dp(52));
            row.setPadding(dp(8), 0, dp(4), 0);
            row.addView(label(langNames[i], 14, INK, false),
                    new LinearLayout.LayoutParams(0,
                            LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            android.widget.RadioButton rb = new android.widget.RadioButton(this);
            rb.setChecked(langCodes[i].equals(Prefs.language(this)));
            rb.setMinHeight(dp(48));
            row.addView(rb);
            View.OnClickListener pickLang = new View.OnClickListener() {
                @Override public void onClick(View v) {
                    hapticTap(v);
                    setLanguage(langCodes[li]);
                }
            };
            pressable(row);
            row.setOnClickListener(pickLang);
            rb.setOnClickListener(pickLang);
            langCard.addView(row);
        }
        col.addView(langCard);

        col.addView(sectionTitle("Layanan"));
        LinearLayout serviceCard = card();
        serviceStatus = label("", 14, INK, false);
        serviceCard.addView(serviceStatus);
        LinearLayout switchLine = new LinearLayout(this);
        switchLine.setOrientation(LinearLayout.HORIZONTAL);
        switchLine.setGravity(Gravity.CENTER_VERTICAL);
        switchLine.addView(label("Tampilkan bar custom", 14, INK, false),
                new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        serviceSwitch = new Switch(this);
        serviceSwitch.setChecked(Prefs.barEnabled(this));
        serviceSwitch.setMinHeight(dp(48));
        serviceSwitch.setTypeface(Fonts.medium(this));
        serviceSwitch.setOnCheckedChangeListener(masterListener());
        switchLine.addView(serviceSwitch);
        serviceCard.addView(switchLine);
        enableBtn = primaryButton("Aktifkan aksesibilitas");
        enableBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { showDisclosure(); }
        });
        LinearLayout.LayoutParams ebLp = matchWrap();
        ebLp.height = dp(52);
        ebLp.topMargin = dp(8);
        serviceCard.addView(enableBtn, ebLp);
        col.addView(serviceCard);

        col.addView(sectionTitle("Kalibrasi"));
        LinearLayout calCard = card();
        calCard.addView(slider("Tinggi bar", "barHeightDelta", -6, 14,
                Prefs.barHeightDelta(this)));
        calCard.addView(slider("Ukuran ikon (%)", "iconScale", 55, 120,
                Prefs.iconScale(this)));
        calCard.addView(slider("Geser kiri-kanan", "offsetX2", -16, 16,
                Prefs.offsetX(this)));
        calCard.addView(slider("Geser atas-bawah", "offsetY2", -8, 8,
                Prefs.offsetY(this)));
        calCard.addView(slider("Margin kiri", "marginLeft", 0, 32,
                Prefs.marginLeft(this)));
        calCard.addView(slider("Margin kanan", "marginRight", 0, 32,
                Prefs.marginRight(this)));
        calCard.addView(slider("Jarak antar ikon", "iconGap", 2, 16,
                Prefs.iconGap(this)));
        Button resetBtn = textButton("Reset ke awal");
        resetBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Prefs.resetCalibration(MainActivity.this);
                syncSliders();
                refreshAll();
                Toast.makeText(MainActivity.this, tr("Kalibrasi direset"),
                        Toast.LENGTH_SHORT).show();
            }
        });
        calCard.addView(resetBtn);
        col.addView(calCard);

        col.addView(sectionTitle("Perilaku"));
        LinearLayout behaviorCard = card();
        behaviorCard.addView(switchRow("Sembunyi saat video/game layar penuh",
                Prefs.autoHideFullscreen(this),
                new CompoundButton.OnCheckedChangeListener() {
                    @Override public void onCheckedChanged(CompoundButton b, boolean c) {
                        Prefs.saveAutoHideFullscreen(MainActivity.this, c);
                    }
                }));
        behaviorCard.addView(switchRow("Sembunyi di aplikasi game",
                Prefs.autoHideGame(this),
                new CompoundButton.OnCheckedChangeListener() {
                    @Override public void onCheckedChanged(CompoundButton b, boolean c) {
                        Prefs.saveAutoHideGame(MainActivity.this, c);
                    }
                }));
        behaviorCard.addView(switchRow("Sembunyi saat landscape",
                Prefs.autoHideLandscape(this),
                new CompoundButton.OnCheckedChangeListener() {
                    @Override public void onCheckedChanged(CompoundButton b, boolean c) {
                        Prefs.saveAutoHideLandscape(MainActivity.this, c);
                    }
                }));
        behaviorCard.addView(switchRow("Tampilkan bar saat panel notifikasi dibuka",
                Prefs.showInShade(this), new CompoundButton.OnCheckedChangeListener() {
                    @Override public void onCheckedChanged(CompoundButton b, boolean c) {
                        Prefs.saveShowInShade(MainActivity.this, c);
                    }
                }));
        TextView shadeNote = label(
                "Di sebagian HP, panel sistem tetap menampilkan bar bawaan.",
                12, MUTED, false);
        shadeNote.setPadding(0, 0, 0, dp(6));
        behaviorCard.addView(shadeNote);
        hideAppsLabel = label("", 14, INK, false);
        behaviorCard.addView(actionRow(hideAppsLabel,
                new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        hapticTap(v);
                        showHideAppsPicker();
                    }
                }));
        diagLabel = label("", 12, MUTED, false);
        diagLabel.setPadding(0, dp(6), 0, dp(2));
        behaviorCard.addView(diagLabel);
        Button quickAddBtn = textButton("Sembunyikan di aplikasi terakhir");
        quickAddBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                hapticConfirm(v);
                String pkg = Prefs.lastForeground(MainActivity.this);
                if (pkg.length() == 0) {
                    Toast.makeText(MainActivity.this,
                            tr("Belum ada aplikasi terdeteksi. Buka dulu "
                            + "game/videonya, lalu kembali ke sini."),
                            Toast.LENGTH_LONG).show();
                    return;
                }
                java.util.Set<String> cur = Prefs.hideApps(MainActivity.this);
                cur.add(pkg);
                Prefs.saveHideApps(MainActivity.this, cur);
                updateBehaviorLabels();
                Toast.makeText(MainActivity.this,
                        tr("Bar akan sembunyi di " + appLabel(pkg)),
                        Toast.LENGTH_SHORT).show();
            }
        });
        behaviorCard.addView(quickAddBtn);
        behaviorCard.addView(switchRow("Tampilkan ikon notifikasi",
                Prefs.showNotifIcons(this),
                new CompoundButton.OnCheckedChangeListener() {
                    @Override public void onCheckedChanged(CompoundButton b, boolean c) {
                        Prefs.saveShowNotifIcons(MainActivity.this, c);
                        refreshPreviews();
                    }
                }));
        notifAccessBtn = primaryButton("Nyalakan akses notifikasi");
        notifAccessBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                hapticTap(v);
                showNotifAccessDialog();
            }
        });
        LinearLayout.LayoutParams naLp = matchWrap();
        naLp.height = dp(52);
        naLp.topMargin = dp(6);
        naLp.bottomMargin = dp(6);
        behaviorCard.addView(notifAccessBtn, naLp);
        notifStatus = label("", 12, MUTED, false);
        behaviorCard.addView(actionRow(notifStatus,
                new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        hapticTap(v);
                        showNotifAccessDialog();
                    }
                }));
        Button testNotifBtn = textButton("Tes ikon notifikasi");
        testNotifBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                hapticConfirm(v);
                onTestNotifClicked();
            }
        });
        behaviorCard.addView(testNotifBtn);
        TextView hideNote = label("Game dikenali dari kategorinya, walau tidak "
                + "fullscreen. Kalau ada aplikasi yang lolos, pilih manual di "
                + "\"Sembunyi di aplikasi tertentu\". Ikon notifikasi hanya "
                + "ikonnya saja, isi notifikasi tidak dibaca.", 12, MUTED, false);
        hideNote.setPadding(0, dp(4), 0, dp(2));
        behaviorCard.addView(hideNote);
        col.addView(behaviorCard);

        col.addView(sectionTitle("Fitur"));
        LinearLayout featureCard = card();
        featureCard.addView(switchRow("Animasi saat ngecas",
                Prefs.chargingAnim(this),
                new CompoundButton.OnCheckedChangeListener() {
                    @Override public void onCheckedChanged(CompoundButton b, boolean c) {
                        Prefs.saveChargingAnim(MainActivity.this, c);
                    }
                }));
        featureCard.addView(switchRow("Karakter bergerak",
                Prefs.livingChar(this),
                new CompoundButton.OnCheckedChangeListener() {
                    @Override public void onCheckedChanged(CompoundButton b, boolean c) {
                        Prefs.saveLivingChar(MainActivity.this, c);
                        syncSwitches(); refreshPreviews();
                    }
                }));
        featureCard.addView(switchRow("Tema otomatis siang/malam",
                Prefs.autoTheme(this),
                new CompoundButton.OnCheckedChangeListener() {
                    @Override public void onCheckedChanged(CompoundButton b, boolean c) {
                        Prefs.saveAutoTheme(MainActivity.this, c);
                        buildThemes();
                        refreshPreviews();
                    }
                }));
        featureCard.addView(switchRow("Dynamic island",
                Prefs.islandEnabled(this),
                new CompoundButton.OnCheckedChangeListener() {
                    @Override public void onCheckedChanged(CompoundButton b, boolean c) {
                        Prefs.saveIslandEnabled(MainActivity.this, c);
                    }
                }));
        featureCard.addView(slider("Lebar island", "islandWidth", 90, 170,
                Prefs.islandWidth(this)));
        featureCard.addView(slider("Geser island kiri-kanan", "islandX", -60, 60,
                Prefs.islandX(this)));
        featureCard.addView(slider("Geser island atas-bawah", "islandY", 0, 40,
                Prefs.islandY(this)));
        islandDiagLabel = label("", 12, MUTED, false);
        islandDiagLabel.setPadding(0, dp(4), 0, dp(2));
        featureCard.addView(islandDiagLabel);
        featureCard.addView(listRow("Buka Screen Pet",
                new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        hapticTap(v); showPage(5);
                    }
                }));
        TextView featureNote = label("Tema otomatis mengikuti mode gelap HP "
                + "atau jam 18.00-06.00; tema siang/malam dipilih di menu Tema. "
                + "Island muncul di sekitar kamera depan dan mengembang saat "
                + "notifikasi masuk; geser posisinya sampai pas di kamera HP-mu. "
                + "Widget: tekan lama layar utama, pilih Widget, lalu Stickery.",
                12, MUTED, false);
        featureNote.setPadding(0, dp(4), 0, dp(2));
        featureCard.addView(featureNote);
        col.addView(featureCard);

        if (!Prefs.isPersonal(this)) {
            col.addView(sectionTitle("Premium"));
            LinearLayout premCard = card();
            premCard.addView(label("Semua karakter & tema, dibuka lewat iklan "
                    + "sukarela atau beli sekali. Tanpa iklan penyela.",
                    14, INK, false));
            Button premBtn = secondaryButton("Lihat Premium");
            premBtn.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { showPremiumDialog("Premium"); }
            });
            LinearLayout.LayoutParams pbLp = matchWrap();
            pbLp.height = dp(50);
            pbLp.topMargin = dp(10);
            premCard.addView(premBtn, pbLp);
            col.addView(premCard);
        }

        return scroll;
    }


    // ============================================================ Bantuan
    private View buildBantuan() {
        LinearLayout col = new LinearLayout(this);
        ScrollView scroll = pageScroll(col);
        col.addView(label("Bantuan", 23, INK, true));

        TextView helpIntro = label("Bar sering mati sendiri? Beberapa HP "
                + "mematikan aplikasi di latar. Pilih merek HP-mu, ikuti "
                + "langkahnya. Nama menu bisa sedikit berbeda tiap HP.",
                13, MUTED, false);
        helpIntro.setPadding(dp(4), dp(10), dp(4), dp(10));
        col.addView(helpIntro);
        col.addView(infoDropdown("Samsung", new String[]{
            "Pengaturan > Aplikasi > Stickery > Baterai: pilih Tidak dibatasi.",
            "Pengaturan > Perawatan perangkat > Baterai > Batas penggunaan di latar: pastikan Stickery tidak masuk daftar aplikasi tidur.",
            "Buka Aplikasi Terbaru, ketuk ikon Stickery, pilih Kunci / Tetap terbuka.",
        }));
        col.addView(infoDropdown("Xiaomi / Redmi / Poco", new String[]{
            "Aplikasi Keamanan > Perizinan > Mulai otomatis: nyalakan Stickery.",
            "Pengaturan > Aplikasi > Kelola aplikasi > Stickery > Penghemat baterai: pilih Tidak ada batasan.",
            "Buka Aplikasi Terbaru, tekan lama Stickery, ketuk ikon gembok.",
        }));
        col.addView(infoDropdown("Oppo / Realme", new String[]{
            "Pengaturan > Aplikasi > Stickery > Penggunaan baterai: izinkan aktivitas di latar.",
            "Pengaturan > Aplikasi > Manajemen aplikasi > Mulai otomatis: nyalakan Stickery (kalau menunya ada).",
            "Buka Aplikasi Terbaru, geser Stickery ke bawah atau ketuk ikon gembok untuk mengunci.",
        }));
        col.addView(infoDropdown("Vivo / iQOO", new String[]{
            "iManager > Pengelola aplikasi > Mulai otomatis: nyalakan Stickery.",
            "Pengaturan > Aplikasi > Stickery > Baterai: pilih Tidak dibatasi.",
            "Buka Aplikasi Terbaru, geser Stickery ke bawah untuk mengunci.",
        }));
        col.addView(infoDropdown("Infinix / Tecno", new String[]{
            "Pengaturan > Aplikasi > Stickery > Baterai: pilih Tidak dibatasi.",
            "Phone Master > Manajer mulai otomatis: nyalakan Stickery (kalau menunya ada).",
            "Buka Aplikasi Terbaru, ketuk ikon gembok pada Stickery.",
        }));
        col.addView(infoDropdown("Pixel / Android polos", new String[]{
            "Pengaturan > Aplikasi > Stickery > Baterai: pilih Tidak dibatasi.",
            "Tidak perlu pengaturan mulai otomatis; cukup jangan paksa berhenti Stickery.",
        }));
        col.addView(infoDropdown("Muncul \u201csetelan terbatas\u201d?", new String[]{
            "Pengaturan > Aplikasi > Stickery > titik tiga di kanan atas > Izinkan setelan terbatas.",
            "Setelah itu kembali ke Stickery dan nyalakan aksesnya lagi.",
        }));

        col.addView(sectionTitle("Tentang"));
        LinearLayout aboutCard = card();
        // Kepala: logo Flat A + nama + versi + pembuat.
        LinearLayout aboutHead = new LinearLayout(this);
        aboutHead.setOrientation(LinearLayout.HORIZONTAL);
        aboutHead.setGravity(Gravity.CENTER_VERTICAL);
        LogoView aboutLogo = new LogoView(this);
        aboutHead.addView(aboutLogo,
                new LinearLayout.LayoutParams(dp(64), dp(64)));
        LinearLayout aboutTitles = new LinearLayout(this);
        aboutTitles.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams atLp = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        atLp.leftMargin = dp(14);
        aboutTitles.setLayoutParams(atLp);
        aboutTitles.addView(label("Stickery: Stiker Baterai", 19, INK, true));
        TextView aboutVer = label("Versi 0.9.16",
                13, PRIMARY, true);
        aboutVer.setPadding(0, dp(2), 0, 0);
        aboutTitles.addView(aboutVer);
        TextView aboutCreator = label("oleh bgsfntsy", 13, MUTED, false);
        aboutCreator.setPadding(0, dp(1), 0, 0);
        aboutTitles.addView(aboutCreator);
        aboutHead.addView(aboutTitles);
        aboutCard.addView(aboutHead);
        TextView aboutDesc = label("Status bar bertema dengan karakter "
                + "stiker yang menyatu dengan baterai.", 14, INK, false);
        aboutDesc.setPadding(0, dp(14), 0, 0);
        aboutCard.addView(aboutDesc);
        aboutCard.addView(aboutDivider());
        aboutCard.addView(aboutHeading("Fitur"));
        String[] aboutFeatures = {
            "Karakter, tema, dan gaya status bar siap pakai",
            "Ikon notifikasi di bar",
            "Dynamic island dan widget layar utama",
            "Screen Pet yang hidup di layar",
            "Impor stiker sendiri",
            "Sembunyi otomatis saat game dan video",
        };
        for (String f : aboutFeatures) aboutCard.addView(aboutFeature(f));
        aboutCard.addView(aboutDivider());
        aboutCard.addView(aboutHeading("Privasi"));
        TextView aboutPrivacy = label("Layanan Aksesibilitas hanya "
                + "menggambar status bar; isi layar tidak dibaca. "
                + "Notifikasi hanya diambil ikonnya, isinya tidak "
                + "dibaca atau disimpan. Stickery tidak mengirim data.",
                13, MUTED, false);
        aboutPrivacy.setPadding(0, dp(4), 0, 0);
        aboutCard.addView(aboutPrivacy);
        aboutCard.addView(aboutDivider());
        TextView aboutCredits = label("Font Baloo 2 — SIL Open Font "
                + "License 1.1", 12, MUTED, false);
        aboutCard.addView(aboutCredits);
        String crash = CrashLog.lastCrash(this);
        if (crash.length() > 0) {
            TextView crashLabel = label("Catatan masalah terakhir (tangkapan layar ini "
                    + "kalau aplikasi tertutup lagi):\n" + crash, 11, MUTED, false);
            crashLabel.setPadding(0, dp(10), 0, 0);
            crashLabel.setTextIsSelectable(true);
            aboutCard.addView(crashLabel);
            Button clearCrash = textButton("Hapus catatan masalah");
            clearCrash.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    CrashLog.clear(MainActivity.this);
                    Toast.makeText(MainActivity.this,
                            tr("Catatan masalah dihapus"), Toast.LENGTH_SHORT).show();
                }
            });
            aboutCard.addView(clearCrash);
        }
        col.addView(aboutCard);
        return scroll;
    }

    private CompoundButton.OnCheckedChangeListener masterListener() {
        return new CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(CompoundButton b, boolean checked) {
                if (b.isPressed()) hapticTap(b);
                Prefs.saveBarEnabled(MainActivity.this, checked);
                syncSwitches();
                updateStatus();
            }
        };
    }

    private void syncSwitches() {
        boolean on = Prefs.barEnabled(this);
        if (masterSwitch != null && masterSwitch.isChecked() != on)
            masterSwitch.setChecked(on);
        if (serviceSwitch != null && serviceSwitch.isChecked() != on)
            serviceSwitch.setChecked(on);
        boolean living = Prefs.livingChar(this);
        if (livingSwitch != null && livingSwitch.isChecked() != living)
            livingSwitch.setChecked(living);
        if (livingSwitch2 != null && livingSwitch2.isChecked() != living)
            livingSwitch2.setChecked(living);
    }

    private void syncSliders() {
        Map<String, Integer> values = new HashMap<String, Integer>();
        values.put("barHeightDelta", Prefs.barHeightDelta(this));
        values.put("iconScale", Prefs.iconScale(this));
        values.put("offsetX2", Prefs.offsetX(this));
        values.put("offsetY2", Prefs.offsetY(this));
        values.put("marginLeft", Prefs.marginLeft(this));
        values.put("marginRight", Prefs.marginRight(this));
        values.put("iconGap", Prefs.iconGap(this));
        values.put("barOpacity", Prefs.barOpacity(this));
        values.put("clockSize", Prefs.clockSize(this));
        values.put("notifIconSize", Prefs.notifIconSize(this));
        values.put("wifiIconSize", Prefs.wifiIconSize(this));
        values.put("islandWidth", Prefs.islandWidth(this));
        values.put("islandX", Prefs.islandX(this));
        values.put("islandY", Prefs.islandY(this));
        for (Map.Entry<String, java.util.List<SeekBar>> e : sliders.entrySet()) {
            Integer v = values.get(e.getKey());
            Integer min = sliderMins.get(e.getKey());
            if (v != null && min != null)
                for (SeekBar b : e.getValue()) b.setProgress(v - min);
        }
    }

    // ============================================================ chip & grid
    private LinearLayout chipRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dp(14), dp(4), dp(2));
        return row;
    }

    private HorizontalScrollView chipScroll(LinearLayout row) {
        HorizontalScrollView s = new HorizontalScrollView(this);
        s.setHorizontalScrollBarEnabled(false);
        s.addView(row);
        return s;
    }

    private List<String> categories() {
        List<String> cats = new ArrayList<String>(
                Arrays.asList("Semua", "Chibi", "3D", "Flat"));
        cats.addAll(Arrays.asList(PersonalCatalog.categories()));
        cats.add("Favorit");
        cats.add("Milikku");
        return cats;
    }

    private void buildChips() {
        buildChipsInto(berandaChips);
        buildChipsInto(karakterChips);
    }

    private void buildChipsInto(LinearLayout row) {
        if (row == null) return;
        row.removeAllViews();
        java.util.List<String> cats = categories();
        for (int ci = 0; ci < cats.size(); ci++) {
            final String cat = cats.get(ci);
            boolean active = cat.equals(activeCategory);
            LinearLayout chip = new LinearLayout(this);
            chip.setOrientation(LinearLayout.HORIZONTAL);
            chip.setGravity(Gravity.CENTER_VERTICAL);
            chip.setMinimumHeight(dp(48));
            chip.setPadding(dp(14), dp(8), dp(16), dp(8));
            GradientDrawable bg = active
                    ? gradient(Color.parseColor("#12A150"), PRIMARY, 24)
                    : gradient(SURFACE, Color.parseColor("#FFF6E8"), 24);
            if (!active) bg.setStroke(dp(1), DIVIDER);
            chip.setBackground(ripple(bg));
            chip.setElevation(dp(active ? 3 : 1));
            LinearLayout.LayoutParams iconLp =
                    new LinearLayout.LayoutParams(dp(22), dp(22));
            iconLp.rightMargin = dp(7);
            chip.addView(new ChipIcon(this, cat, active), iconLp);
            chip.addView(label(cat, 14, active ? Color.WHITE : INK, active));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = dp(8);
            chip.setLayoutParams(lp);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    hapticTap(v);
                    activeCategory = cat;
                    buildChips();
                    buildGrids();
                }
            });
            row.addView(chip);
        }
    }

    private void buildGrids() {
        buildGridInto(berandaGrid, 9, "");
        buildGridInto(karakterGrid, Integer.MAX_VALUE, searchQuery);
    }

    private void buildGridInto(GridLayout grid, int limit, String query) {
        if (grid == null) return;
        grid.removeAllViews();
        Set<String> favs = Prefs.favorites(this);
        String sel = Prefs.selection(this);
        int cellWidth = (getResources().getDisplayMetrics().widthPixels - dp(32)) / 3;
        int index = 0;
        int shown = 0;

        if (query.isEmpty() && shown < limit) {
            grid.addView(importTile(cellWidth));
            shown++;
            index++;
        }
        boolean showCustom = activeCategory.equals("Semua")
                || activeCategory.equals("Milikku") || activeCategory.equals("Favorit");
        if (showCustom) {
            for (final File f : Stickers.list(this)) {
                if (shown >= limit) break;
                String key = "custom:" + Stickers.idOf(f);
                if (activeCategory.equals("Favorit") && !favs.contains(key)) continue;
                if (!query.isEmpty() && !("stikerku".contains(query) || "my sticker".contains(query))) continue;
                Bitmap bmp = Stickers.loadProcessed(f);
                grid.addView(cell(cellWidth, null, bmp, "Stikerku", "Milikku", key,
                        key.equals(sel), favs.contains(key), false, index++, f));
                shown++;
            }
        }
        if (!activeCategory.equals("Milikku")) {
            for (Characters.CharDef def : Characters.all(this)) {
                if (shown >= limit) break;
                String key = "builtin:" + def.id;
                if (!activeCategory.equals("Semua") && !activeCategory.equals("Favorit")
                        && !def.category.equals(activeCategory)) continue;
                if (activeCategory.equals("Favorit") && !favs.contains(key)) continue;
                if (!query.isEmpty()
                        && !def.name.toLowerCase().contains(query)
                        && !tr(def.name).toLowerCase().contains(query)
                        && !def.category.toLowerCase().contains(query)
                        && !tr(def.category).toLowerCase().contains(query)) continue;
                grid.addView(cell(cellWidth, def, null, def.name, def.category, key,
                        key.equals(sel), favs.contains(key),
                        def.premium && !Prefs.isPersonal(this), index++, null));
                shown++;
            }
        }
        if (shown == 0 || (shown == 1 && query.isEmpty()
                && (activeCategory.equals("Milikku")
                || activeCategory.equals("Favorit")))) {
            TextView empty = label(!query.isEmpty()
                    ? "Tidak ada stiker bernama itu."
                    : activeCategory.equals("Milikku")
                    ? "Belum ada stiker. Ketuk tile Impor Stiker di atas."
                    : "Belum ada favorit. Ketuk hati untuk menambah.",
                    14, MUTED, false);
            empty.setPadding(0, dp(12), 0, dp(12));
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.columnSpec = GridLayout.spec(0, 3);
            empty.setLayoutParams(lp);
            grid.addView(empty);
        }
    }

    private View cell(int width, final Characters.CharDef def, Bitmap bmp, String name,
                      String style, final String key, boolean selected, boolean favorite,
                      final boolean locked, int index, final File customFile) {
        LinearLayout cell = new LinearLayout(this);
        cell.setOrientation(LinearLayout.VERTICAL);
        cell.setPadding(dp(7), dp(7), dp(7), dp(8));
        GradientDrawable bg = gradient(SURFACE, Color.parseColor("#FFFBF3"), 18);
        bg.setStroke(dp(selected ? 2 : 1), selected ? PRIMARY : DIVIDER);
        cell.setBackground(ripple(bg));
        cell.setElevation(dp(selected ? 4 : 2));
        GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
        lp.width = width - dp(8);
        lp.height = LinearLayout.LayoutParams.WRAP_CONTENT;
        lp.setMargins(dp(4), dp(4), dp(4), dp(4));
        cell.setLayoutParams(lp);

        // area pastel + unit terpadu + badge terpilih/premium
        FrameLayout stage = new FrameLayout(this);
        int pastel = PASTELS[Math.abs(index) % PASTELS.length];
        stage.setBackground(gradient(lighten(pastel, 0.35f), pastel, 14));
        BarView.UnitView unit = new BarView.UnitView(this);
        unit.setContent(def, bmp, Math.max(0, lastBattery.percent), lastBattery.charging);
        unit.setPillColor(TILE_PILLS[Math.abs(index) % TILE_PILLS.length]);
        FrameLayout.LayoutParams unitLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, dp(78));
        unitLp.gravity = Gravity.CENTER;
        unitLp.leftMargin = dp(4);
        unitLp.rightMargin = dp(4);
        stage.addView(unit, unitLp);
        if (selected || locked) {
            TextView badge = label(selected ? "\u2713" : "Premium", 12,
                    Color.WHITE, true);
            badge.setBackground(selected
                    ? gradient(Color.parseColor("#12A150"), PRIMARY, 10)
                    : gradient(lighten(CORAL, 0.18f), CORAL, 10));
            badge.setPadding(dp(7), dp(2), dp(7), dp(2));
            FrameLayout.LayoutParams badgeLp = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT);
            badgeLp.gravity = Gravity.TOP | Gravity.RIGHT;
            badgeLp.rightMargin = dp(6);
            badgeLp.topMargin = dp(6);
            stage.addView(badge, badgeLp);
        }
        cell.addView(stage, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(86)));

        LinearLayout nameRow = new LinearLayout(this);
        nameRow.setOrientation(LinearLayout.HORIZONTAL);
        nameRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout names = new LinearLayout(this);
        names.setOrientation(LinearLayout.VERTICAL);
        TextView nameTv = label(name, 15, INK, true);
        nameTv.setSingleLine(true);
        nameTv.setEllipsize(android.text.TextUtils.TruncateAt.END);
        names.addView(nameTv);
        names.addView(label(style + " \u2022 "
                    + Math.max(0, lastBattery.percent) + "%", 12, MUTED, false));
        nameRow.addView(names, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView heart = label(favorite ? "\u2665" : "\u2661", 19,
                favorite ? CORAL : MUTED, false);
        heart.setGravity(Gravity.CENTER);
        heart.setMinWidth(dp(36));
        heart.setMinHeight(dp(48));
        heart.setContentDescription(tr(favorite ? "Hapus dari favorit" : "Tambah ke favorit"));
        heart.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                hapticTap(v);
                Prefs.toggleFavorite(MainActivity.this, key);
                buildGrids();
            }
        });
        nameRow.addView(heart);
        cell.addView(nameRow);

        cell.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                hapticTap(v);
                if (locked) {
                    showPremiumDialog(name);
                    return;
                }
                select(key);
            }
        });
        if (customFile != null) {
            cell.setOnLongClickListener(new View.OnLongClickListener() {
                @Override public boolean onLongClick(View v) {
                    hapticConfirm(v);
                    confirmDeleteCustom(customFile, key);
                    return true;
                }
            });
        }
        return cell;
    }

    private void select(String key) {
        previousSelection = Prefs.selection(this);
        Prefs.saveSelection(this, key);
        buildGrids();
        refreshAll();
        showUndo();
    }

    private void showUndo() {
        if (undoRow == null) return;
        undoRow.removeAllViews();
        if (previousSelection == null
                || previousSelection.equals(Prefs.selection(this))) {
            undoRow.setVisibility(View.GONE);
            return;
        }
        undoRow.setVisibility(View.VISIBLE);
        undoRow.addView(label("Karakter diganti.", 14, INK, false),
                new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        Button undo = textButton("Urungkan");
        undo.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Prefs.saveSelection(MainActivity.this, previousSelection);
                previousSelection = null;
                undoRow.setVisibility(View.GONE);
                buildGrids();
                refreshAll();
            }
        });
        undoRow.addView(undo);
        if (Prefs.isCustom(this)) {
            Button back = textButton("Kembali ke bawaan");
            back.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { select("builtin:chibi_cat"); }
            });
            undoRow.addView(back);
        }
    }

    private void confirmDeleteCustom(final File file, final String key) {
        new AlertDialog.Builder(this)
                .setTitle(tr("Hapus stiker ini?"))
                .setMessage(tr("Kalau sedang dipakai, bar kembali ke karakter bawaan."))
                .setPositiveButton(tr("Hapus"), new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        file.delete();
                        if (key.equals(Prefs.selection(MainActivity.this))) {
                            Prefs.saveSelection(MainActivity.this, "builtin:chibi_cat");
                        }
                        buildGrids();
                        refreshAll();
                    }
                })
                .setNegativeButton(tr("Batal"), null)
                .show();
    }

    // ============================================================ kontrol
    private void applySliderUserChange(String prefKey, int v) {
        Prefs.saveCalibration(this, prefKey, v);
        // ubah manual: preset tidak lagi persis, lepas tandanya
        if (!prefKey.startsWith("pet")
                && !"clockSize".equals(prefKey)
                && !"notifIconSize".equals(prefKey)
                && !"wifiIconSize".equals(prefKey)
                && Prefs.presetId(this) >= 0) {
            Prefs.sp(this).edit().putInt("presetId", -1).apply();
            buildPresets();
        }
        refreshPreviews();
    }

    private View slider(String title, final String prefKey, final int min, final int max,
                        int value) {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setPadding(0, dp(6), 0, dp(2));
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.addView(label(title, 14, INK, false), new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        final TextView val = label(String.valueOf(value), 14, PRIMARY, true);
        row.addView(val);
        wrap.addView(row);
        final SeekBar bar = new SeekBar(this);
        bar.setMax(max - min);
        bar.setProgress(Math.max(0, Math.min(max - min, value - min)));
        bar.setMinHeight(dp(48));
        // Anti-geser tak sengaja saat scroll halaman (mis. tab Atur):
        // sentuhan HANYA jadi drag slider bila (1) dimulai di dekat
        // thumb (radius 32dp, bukan di rel kosong — tap rel tidak lagi
        // melompatkan nilai) DAN (2) gerakannya jelas mendatar melewati
        // ambang niat. Gerakan tegak/dominan tegak tidak pernah mengubah
        // nilai dan dibiarkan direbut ScrollView induk untuk scroll.
        // Baru sesudah niat mendatar terbukti, induk dilarang merebut
        // sentuhan supaya drag tidak berhenti di tengah jalan.
        bar.setOnTouchListener(new View.OnTouchListener() {
            private float startX, startY;
            private int startProgress;
            private boolean onThumb, dragging, yielded;
            private long lastTick = 0;
            private int lastProgress = -1;

            @Override public boolean onTouch(View v, MotionEvent e) {
                int a = e.getActionMasked();
                if (a == MotionEvent.ACTION_DOWN) {
                    startX = e.getX();
                    startY = e.getY();
                    startProgress = bar.getProgress();
                    dragging = false;
                    yielded = false;
                    int track = Math.max(1, bar.getWidth()
                            - bar.getPaddingLeft() - bar.getPaddingRight());
                    float thumbX = bar.getPaddingLeft()
                            + track * (bar.getMax() == 0 ? 0f
                                    : startProgress / (float) bar.getMax());
                    onThumb = Math.abs(e.getX() - thumbX) <= dp(32);
                    // Jangan larang induk merebut dulu: scroll tegak yang
                    // kebetulan mulai di atas slider harus tetap scroll.
                    if (v.getParent() != null)
                        v.getParent().requestDisallowInterceptTouchEvent(false);
                    return true; // cegah SeekBar bawaan melompat ke titik sentuh
                }
                if (a == MotionEvent.ACTION_MOVE) {
                    float dx = e.getX() - startX;
                    float dy = e.getY() - startY;
                    if (!dragging && !yielded) {
                        int slop = ViewConfiguration.get(MainActivity.this)
                                .getScaledTouchSlop();
                        if (Math.abs(dy) > slop
                                && Math.abs(dy) >= Math.abs(dx)) {
                            yielded = true; // niat scroll tegak
                            return false;
                        }
                        if (onThumb && Math.abs(dx) > slop
                                && Math.abs(dx) > Math.abs(dy) * 1.2f) {
                            dragging = true;
                            if (v.getParent() != null)
                                v.getParent()
                                        .requestDisallowInterceptTouchEvent(true);
                        } else {
                            return true; // masih menunggu niat, nilai diam
                        }
                    }
                    if (dragging) {
                        int track = Math.max(1, bar.getWidth()
                                - bar.getPaddingLeft() - bar.getPaddingRight());
                        int next = startProgress + Math.round(
                                dx / track * bar.getMax());
                        next = Math.max(0, Math.min(bar.getMax(), next));
                        if (next != bar.getProgress()) {
                            bar.setProgress(next);
                            long now = System.currentTimeMillis();
                            if (next != lastProgress && now - lastTick >= 70) {
                                bar.performHapticFeedback(
                                        HapticFeedbackConstants.CLOCK_TICK);
                                lastTick = now;
                                lastProgress = next;
                            }
                            applySliderUserChange(prefKey, min + next);
                        }
                    }
                    return true;
                }
                if (a == MotionEvent.ACTION_UP
                        || a == MotionEvent.ACTION_CANCEL) {
                    dragging = false;
                    yielded = false;
                    onThumb = false;
                    if (v.getParent() != null)
                        v.getParent().requestDisallowInterceptTouchEvent(false);
                    return true;
                }
                return true;
            }
        });
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int progress, boolean fromUser) {
                val.setText(String.valueOf(min + progress));
                // Sentuh ditangani listener di atas (fromUser=false saat
                // setProgress programatis); jalur ini untuk aksesibilitas/
                // keyboard yang mengubah nilai tanpa sentuh.
                if (fromUser) applySliderUserChange(prefKey, min + progress);
            }
            @Override public void onStartTrackingTouch(SeekBar s) { }
            @Override public void onStopTrackingTouch(SeekBar s) { }
        });
        java.util.List<SeekBar> sameKey = sliders.get(prefKey);
        if (sameKey == null) {
            sameKey = new java.util.ArrayList<SeekBar>();
            sliders.put(prefKey, sameKey);
        }
        sameKey.add(bar);
        sliderMins.put(prefKey, min);
        wrap.addView(bar);
        return wrap;
    }

    private View switchRow(String text, boolean checked,
                           CompoundButton.OnCheckedChangeListener listener) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.addView(label(text, 14, INK, false), new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        final Switch sw = new Switch(this);
        if (text.equals("Karakter bergerak")) { if (livingSwitch == null) livingSwitch = sw; else livingSwitch2 = sw; }
        sw.setChecked(checked);
        sw.setMinHeight(dp(48));
        sw.setTypeface(Fonts.medium(this));
        final CompoundButton.OnCheckedChangeListener inner = listener;
        sw.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(CompoundButton b, boolean c) {
                if (b.isPressed()) hapticTap(b);
                inner.onCheckedChanged(b, c);
            }
        });
        row.addView(sw);
        row.setMinimumHeight(dp(52));
        row.setPadding(dp(8), 0, dp(4), 0);
        pressable(row);
        row.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { sw.toggle(); }
        });
        return row;
    }

    /** Affordance: ripple foreground + clickable, tanpa mengubah latar. */
    private void pressable(View v) {
        GradientDrawable mask = rounded(Color.WHITE, 14);
        v.setForeground(new RippleDrawable(
                android.content.res.ColorStateList.valueOf(
                        Color.argb(46, 11, 122, 67)), null, mask));
        v.setClickable(true);
        v.setFocusable(true);
    }

    private View listRow(String text, View.OnClickListener listener) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(52));
        row.setPadding(dp(8), 0, dp(4), 0);
        row.addView(label(text, 14, INK, true), new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(label("\u203A", 22, PRIMARY, true));
        pressable(row);
        row.setOnClickListener(listener);
        return row;
    }


    /** Dropdown info: ketuk judul untuk buka/tutup isi tips. */
    private View infoDropdown(String title, String[] bullets) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = gradient(Color.parseColor("#FFFBF3"), SURFACE, 16);
        bg.setStroke(dp(1), DIVIDER);
        box.setBackground(bg);
        box.setElevation(dp(2));
        final LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), 0, dp(16), dp(12));
        content.setVisibility(View.GONE);
        for (String b : bullets) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(0, dp(5), 0, 0);
            TextView dot = label("\u25CF", 8, PRIMARY, true);
            dot.setPadding(0, dp(4), dp(10), 0);
            row.addView(dot);
            TextView t = label(b, 13, MUTED, false);
            t.setLineSpacing(0, 1.15f);
            row.addView(t, new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            content.addView(row);
        }
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setMinimumHeight(dp(52));
        head.setPadding(dp(16), dp(4), dp(12), dp(4));
        TextView infoIcon = label("i", 14, PRIMARY, true);
        infoIcon.setGravity(Gravity.CENTER);
        GradientDrawable infoBg = new GradientDrawable();
        infoBg.setShape(GradientDrawable.OVAL);
        infoBg.setColor(Color.parseColor("#E7F5EC"));
        infoBg.setStroke(dp(2), PRIMARY);
        infoIcon.setBackground(infoBg);
        LinearLayout.LayoutParams infoLp =
                new LinearLayout.LayoutParams(dp(24), dp(24));
        infoLp.rightMargin = dp(10);
        head.addView(infoIcon, infoLp);
        head.addView(label(title, 14, INK, true),
                new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        final TextView chevron = label("\u203A", 24, PRIMARY, true);
        chevron.setRotation(90);
        chevron.setGravity(Gravity.CENTER);
        chevron.setMinWidth(dp(40));
        head.addView(chevron);
        head.setContentDescription(tr(title + ", ketuk untuk membuka tips"));
        pressable(head);
        head.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                hapticTap(v);
                boolean open = content.getVisibility() != View.VISIBLE;
                content.setVisibility(open ? View.VISIBLE : View.GONE);
                chevron.setRotation(open ? -90 : 90);
            }
        });
        box.addView(head);
        box.addView(content);
        LinearLayout.LayoutParams lp = matchWrap();
        lp.bottomMargin = dp(10);
        box.setLayoutParams(lp);
        return box;
    }

    // ============================================================ dialog & aksi

    /** Baris ketuk dengan label yang bisa diperbarui + chevron. */
    private View actionRow(TextView labelView, View.OnClickListener listener) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(52));
        row.setPadding(dp(8), dp(4), dp(4), dp(4));
        row.addView(labelView, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(label("\u203A", 22, PRIMARY, true));
        pressable(row);
        row.setOnClickListener(listener);
        return row;
    }

    private void updateBehaviorLabels() {
        if (hideAppsLabel != null) {
            int n = Prefs.hideApps(this).size();
            hideAppsLabel.setText(tr("Pilih aplikasi tempat bar sembunyi"
                    + (n > 0 ? " (" + n + ")" : "")));
        }
        if (diagLabel != null) {
            String pkg = Prefs.diagPackage(this);
            String reason = Prefs.diagReason(this);
            diagLabel.setText(tr("Aplikasi yang sedang dibuka: "
                    + (pkg.length() > 0 ? appLabel(pkg) + " (" + pkg + ")"
                            : "belum ada")
                    + "\nKeadaan bar: "
                    + (reason.length() > 0 ? reason : "belum diperiksa")));
        }
        if (islandDiagLabel != null) {
            String d = Prefs.diagIsland(this);
            if (!BarAccessibilityService.isEnabled(this))
                d = "tersembunyi (akses belum dinyalakan)";
            else if (d.length() == 0) d = "belum diperiksa";
            islandDiagLabel.setText(tr("Keadaan island: " + d));
        }
        if (petDiagLabel != null) {
            String d = Prefs.diagPet(this);
            if (!BarAccessibilityService.isEnabled(this))
                d = "tersembunyi (akses belum dinyalakan)";
            else if (d.length() == 0) d = "belum diperiksa";
            petDiagLabel.setText(tr("Keadaan pet: " + d));
        }
        if (notifStatus != null) {
            BarNotificationListener.requestRebindIfNeeded(this);
            boolean enabled = BarNotificationListener.isEnabled(this);
            boolean connected = BarNotificationListener.isConnected();
            String err = Prefs.notifLastError(this);
            if (err.length() == 0) err = NotifIcons.lastError();
            if (notifAccessBtn != null)
                notifAccessBtn.setText(tr(enabled
                        ? "Buka akses notifikasi"
                        : "Nyalakan akses notifikasi"));
            notifStatus.setText(
                    tr("Akses notifikasi: " + (enabled ? "aktif" : "belum aktif")
                    + " \u2022 Sambungan: "
                    + (connected ? "tersambung" : "belum tersambung")
                    + "\nIkon terdeteksi: " + Prefs.notifIconCount(this)
                    + " dari " + Prefs.notifRawCount(this) + " notifikasi"
                    + (err.length() > 0
                            ? "\nMasalah terakhir: " + err : "")
                    + "\nKetuk untuk mengubah akses."));
        }
    }

    /** Tombol tes: posting notifikasi Stickery sendiri; ikonnya harus
     *  muncul di bar. Android 13+ butuh izin POST_NOTIFICATIONS hanya
     *  untuk memposting notifikasi tes ini. */
    private void onTestNotifClicked() {
        BarNotificationListener.requestRebindIfNeeded(this);
        if (TestNotif.needsPermission(this)) {
            Toast.makeText(this,
                    tr("Izin notifikasi hanya untuk notifikasi tes Stickery"),
                    Toast.LENGTH_LONG).show();
            requestPermissions(new String[]{
                    "android.permission.POST_NOTIFICATIONS"}, REQ_POST_NOTIF);
            return;
        }
        postTestNotif();
    }

    private void postTestNotif() {
        boolean posted = TestNotif.toggle(this);
        Toast.makeText(this, tr(posted
                ? "Notifikasi tes terpasang, cek ikon lonceng di bar"
                : "Notifikasi tes dicabut"), Toast.LENGTH_LONG).show();
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override public void run() {
                BarNotificationListener.refreshNow();
                refreshPreviews();
                updateBehaviorLabels();
            }
        }, 600);
    }

    @Override public void onRequestPermissionsResult(int requestCode,
            String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_POST_NOTIF) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED)
                postTestNotif();
            else
                Toast.makeText(this,
                        tr("Tanpa izin ini notifikasi tes tidak bisa diposting; "
                        + "ikon aplikasi lain tetap tampil bila akses aktif"),
                        Toast.LENGTH_LONG).show();
        }
    }

    private String appLabel(String pkg) {
        try {
            PackageManager pm = getPackageManager();
            return pm.getApplicationLabel(
                    pm.getApplicationInfo(pkg, 0)).toString();
        } catch (Exception e) {
            return pkg;
        }
    }


    /** Aplikasi tempat pet boleh muncul (mode Pilih aplikasi). */
    private void showPetAppsPicker() {
        final PackageManager pm = getPackageManager();
        Intent query = new Intent(Intent.ACTION_MAIN);
        query.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> found = pm.queryIntentActivities(query, 0);
        final Set<String> selected = Prefs.petApps(this);
        final List<String[]> apps = new ArrayList<String[]>();
        Set<String> seen = new HashSet<String>();
        for (ResolveInfo ri : found) {
            String pkg = ri.activityInfo.packageName;
            if (pkg.equals(getPackageName()) || !seen.add(pkg)) continue;
            CharSequence lbl = ri.loadLabel(pm);
            apps.add(new String[]{pkg, lbl != null ? lbl.toString() : pkg});
        }
        Collections.sort(apps, new Comparator<String[]>() {
            @Override public int compare(String[] a, String[] b) {
                boolean sa = selected.contains(a[0]);
                boolean sb = selected.contains(b[0]);
                if (sa != sb) return sa ? -1 : 1;
                return a[1].compareToIgnoreCase(b[1]);
            }
        });
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(12), dp(4), dp(12), dp(4));
        for (final String[] app : apps) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(dp(52));
            ImageView icon = new ImageView(this);
            try { icon.setImageDrawable(pm.getApplicationIcon(app[0])); }
            catch (Exception ignored) { }
            LinearLayout.LayoutParams iconLp =
                    new LinearLayout.LayoutParams(dp(36), dp(36));
            iconLp.rightMargin = dp(12);
            row.addView(icon, iconLp);
            row.addView(labelRaw(app[1], 14, INK, false),
                    new LinearLayout.LayoutParams(0,
                            LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            final CheckBox check = new CheckBox(this);
            check.setChecked(selected.contains(app[0]));
            check.setMinHeight(dp(48));
            row.addView(check);
            row.setPadding(dp(8), 0, dp(4), 0);
            pressable(row);
            row.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    hapticTap(v);
                    check.setChecked(!check.isChecked());
                }
            });
            check.setOnCheckedChangeListener(
                    new CompoundButton.OnCheckedChangeListener() {
                        @Override public void onCheckedChanged(
                                CompoundButton b, boolean c) {
                            Set<String> cur = Prefs.petApps(MainActivity.this);
                            if (c) cur.add(app[0]); else cur.remove(app[0]);
                            Prefs.savePetApps(MainActivity.this, cur);
                        }
                    });
            list.addView(row);
        }
        ScrollView scroll = new ScrollView(this);
        scroll.addView(list);
        new AlertDialog.Builder(this)
                .setTitle(tr("Pet muncul di aplikasi ini"))
                .setView(scroll)
                .setPositiveButton(tr("Selesai"), null)
                .show();
    }

    /** Pilihan aplikasi yang bar-nya disembunyikan (daftar launcher). */
    private void showHideAppsPicker() {
        final PackageManager pm = getPackageManager();
        Intent query = new Intent(Intent.ACTION_MAIN);
        query.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> found = pm.queryIntentActivities(query, 0);
        final Set<String> selected = Prefs.hideApps(this);
        final List<String[]> apps = new ArrayList<String[]>();
        Set<String> seen = new HashSet<String>();
        for (ResolveInfo ri : found) {
            String pkg = ri.activityInfo.packageName;
            if (pkg.equals(getPackageName()) || !seen.add(pkg)) continue;
            CharSequence lbl = ri.loadLabel(pm);
            apps.add(new String[]{pkg, lbl != null ? lbl.toString() : pkg});
        }
        Collections.sort(apps, new Comparator<String[]>() {
            @Override public int compare(String[] a, String[] b) {
                boolean sa = selected.contains(a[0]);
                boolean sb = selected.contains(b[0]);
                if (sa != sb) return sa ? -1 : 1;
                return a[1].compareToIgnoreCase(b[1]);
            }
        });

        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(12), dp(4), dp(12), dp(4));
        for (final String[] app : apps) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(dp(52));
            ImageView icon = new ImageView(this);
            try {
                Drawable d = pm.getApplicationIcon(app[0]);
                icon.setImageDrawable(d);
            } catch (Exception ignored) { }
            LinearLayout.LayoutParams iconLp =
                    new LinearLayout.LayoutParams(dp(36), dp(36));
            iconLp.rightMargin = dp(12);
            row.addView(icon, iconLp);
            row.addView(labelRaw(app[1], 14, INK, false),
                    new LinearLayout.LayoutParams(0,
                            LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            final CheckBox check = new CheckBox(this);
            check.setChecked(selected.contains(app[0]));
            check.setMinHeight(dp(48));
            row.addView(check);
            row.setPadding(dp(8), 0, dp(4), 0);
            pressable(row);
            row.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    hapticTap(v);
                    check.setChecked(!check.isChecked());
                }
            });
            check.setOnCheckedChangeListener(
                    new CompoundButton.OnCheckedChangeListener() {
                        @Override public void onCheckedChanged(
                                CompoundButton b, boolean c) {
                            Set<String> cur = Prefs.hideApps(MainActivity.this);
                            if (c) cur.add(app[0]); else cur.remove(app[0]);
                            Prefs.saveHideApps(MainActivity.this, cur);
                            updateBehaviorLabels();
                        }
                    });
            list.addView(row);
        }
        ScrollView scroll = new ScrollView(this);
        scroll.addView(list);
        new AlertDialog.Builder(this)
                .setTitle(tr("Sembunyi di aplikasi tertentu"))
                .setView(scroll)
                .setPositiveButton(tr("Selesai"), null)
                .show();
    }

    private void showNotifAccessDialog() {
        new AlertDialog.Builder(this)
                .setTitle(tr("Ikon notifikasi di bar"))
                .setMessage(tr("Supaya ikon notifikasi muncul di bar seperti "
                        + "status bar bawaan, aktifkan akses notifikasi untuk "
                        + "Stickery di Pengaturan.\n\n"
                        + "Yang dipakai hanya ikon aplikasinya. Judul dan isi "
                        + "notifikasi tidak dibaca, tidak disimpan, dan tidak "
                        + "dikirim ke mana pun."))
                .setPositiveButton(tr("Buka Pengaturan"),
                        new DialogInterface.OnClickListener() {
                            @Override public void onClick(DialogInterface d, int w) {
                                try {
                                    startActivity(new Intent(
                                            Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
                                    Toast.makeText(MainActivity.this,
                                            tr("Cari \"Stickery\" dan aktifkan"),
                                            Toast.LENGTH_LONG).show();
                                } catch (Exception e) {
                                    Toast.makeText(MainActivity.this,
                                            tr("Tidak bisa membuka Pengaturan"),
                                            Toast.LENGTH_LONG).show();
                                }
                            }
                        })
                .setNegativeButton(tr("Nanti saja"), null)
                .show();
    }

    private void showOemGuide() {
        new AlertDialog.Builder(this)
                .setTitle(tr("Bar sering mati sendiri?"))
                .setMessage(tr("Di iQOO/vivo, izinkan app ini jalan di background:\n\n"
                        + "1. iManager > App manager > Autostart: nyalakan.\n"
                        + "2. Pengaturan > Aplikasi > Stickery > Baterai: "
                        + "pilih Tidak dibatasi.\n"
                        + "3. Kunci app di Recents.\n\n"
                        + "Muncul \"Restricted setting\" saat aktivasi? "
                        + "Pengaturan > Aplikasi > Stickery > titik tiga > "
                        + "Izinkan setelan terbatas, lalu aktifkan lagi."))
                .setPositiveButton(tr("Oke"), null)
                .show();
    }

    private void setLanguage(String lang) {
        if (lang.equals(Prefs.language(this))) return;
        Prefs.saveLanguage(this, lang);
        recreate(); // halaman aktif dipertahankan lewat onSaveInstanceState
    }

    private void showLanguageDialog() {
        final String[] names = {"Indonesia", "English"};
        final String[] codes = {"id", "en"};
        int checked = "en".equals(Prefs.language(this)) ? 1 : 0;
        new AlertDialog.Builder(this)
                .setTitle(tr("Pilih bahasa"))
                .setSingleChoiceItems(names, checked,
                        new DialogInterface.OnClickListener() {
                            @Override public void onClick(DialogInterface d, int w) {
                                d.dismiss();
                                setLanguage(codes[w]);
                            }
                        })
                .setNegativeButton(tr("Batal"), null)
                .show();
    }

    private void showDisclosure() {
        if (BarAccessibilityService.isEnabled(this)) {
            Toast.makeText(this, tr("Aksesibilitas sudah aktif"), Toast.LENGTH_SHORT).show();
            return;
        }
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20), dp(8), dp(20), dp(4));
        content.addView(label(
                "Stickery memakai layanan Aksesibilitas Android untuk "
                + "menggambar bar bertema (jam, Wi-Fi, sinyal, baterai) di "
                + "atas status bar sistem, dan menyembunyikannya saat "
                + "fullscreen dan lock screen, dan mencoba menampilkannya lagi "
                + "saat panel notifikasi dibuka; di sebagian HP bar bawaan "
                + "tetap tampil.\n\n"
                + "Layanan ini tidak membaca isi layar, pesan, atau kata "
                + "sandi, dan tidak mengirim data ke internet. Ikon "
                + "notifikasi (bila diaktifkan terpisah) hanya ikonnya, "
                + "isi notifikasi tidak dibaca.\n\n"
                + "Matikan kapan pun di Pengaturan > Aksesibilitas, atau "
                + "lewat sakelar di app ini.", 14, INK, false));
        final CheckBox consent = new CheckBox(this);
        consent.setText(tr("Saya paham dan setuju"));
        consent.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        consent.setTypeface(Fonts.medium(this));
        consent.setMinHeight(dp(48));
        consent.setChecked(Prefs.disclosureConsent(this));
        content.addView(consent);

        final AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(tr("Izin Aksesibilitas"))
                .setView(content)
                .setPositiveButton(tr("Buka Pengaturan"), null)
                .setNegativeButton(tr("Nanti saja"), null)
                .create();
        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override public void onShow(DialogInterface d) {
                final Button ok = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
                ok.setEnabled(consent.isChecked());
                consent.setOnCheckedChangeListener(
                        new CompoundButton.OnCheckedChangeListener() {
                            @Override public void onCheckedChanged(
                                    CompoundButton b, boolean checked) {
                                ok.setEnabled(checked);
                            }
                        });
                ok.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        Prefs.saveDisclosureConsent(MainActivity.this, true);
                        dialog.dismiss();
                        try {
                            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
                            Toast.makeText(MainActivity.this,
                                    tr("Cari \"Stickery\" dan aktifkan"),
                                    Toast.LENGTH_LONG).show();
                        } catch (Exception e) {
                            Toast.makeText(MainActivity.this,
                                    tr("Tidak bisa membuka Pengaturan Aksesibilitas"),
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                });
            }
        });
        dialog.show();
    }

    private void showPremiumDialog(String what) {
        new AlertDialog.Builder(this)
                .setTitle(tr(what + " — Premium"))
                .setMessage(tr("Segera hadir: iklan sukarela atau beli sekali "
                        + "untuk membuka semua karakter & tema. Di versi ini "
                        + "belum ada pembayaran atau iklan."))
                .setPositiveButton(tr("Oke"), null)
                .show();
    }

    /** Tombol impor jelas yang langsung membuka pemilih gambar. */
    private Button importButton() {
        Button b = secondaryButton("\uFF0B  Impor Stiker");
        b.setContentDescription(tr("Impor stiker dari galeri"));
        b.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                hapticTap(v);
                pickSticker();
            }
        });
        return b;
    }

    /** Tile impor selalu pertama di grid, semua kategori, supaya
     *  tidak perlu scroll ke bawah tab Semua untuk menemukannya. */
    private View importTile(int width) {
        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setPadding(dp(7), dp(7), dp(7), dp(8));
        GradientDrawable bg = gradient(Color.parseColor("#EAF6EE"),
                Color.parseColor("#D9F2E2"), 18);
        bg.setStroke(dp(2), PRIMARY);
        tile.setBackground(ripple(bg));
        tile.setElevation(dp(3));
        tile.setContentDescription(tr("Impor stiker dari galeri"));
        GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
        lp.width = width - dp(8);
        lp.height = LinearLayout.LayoutParams.WRAP_CONTENT;
        lp.setMargins(dp(4), dp(4), dp(4), dp(4));
        tile.setLayoutParams(lp);

        FrameLayout stage = new FrameLayout(this);
        stage.setBackground(gradient(Color.WHITE,
                Color.parseColor("#EAF6EE"), 14));
        TextView plus = label("\uFF0B", 40, PRIMARY, true);
        plus.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams plusLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT);
        plusLp.gravity = Gravity.CENTER;
        stage.addView(plus, plusLp);
        tile.addView(stage, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(86)));

        tile.addView(label("Impor Stiker", 15, PRIMARY, true));
        tile.addView(label("Dari galeri", 12, MUTED, false));
        tile.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                hapticTap(v);
                pickSticker();
            }
        });
        return tile;
    }

    private void pickSticker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        startActivityForResult(intent, REQ_IMPORT);
    }

    private void pickCustomPet() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        startActivityForResult(intent, REQ_IMPORT_PET);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if ((requestCode != REQ_IMPORT && requestCode != REQ_IMPORT_PET)
                || resultCode != RESULT_OK || data == null
                || data.getData() == null) return;
        Uri uri = data.getData();
        try {
            InputStream in = getContentResolver().openInputStream(uri);
            Bitmap src = BitmapFactory.decodeStream(in);
            if (in != null) in.close();
            if (src == null) throw new Exception("gambar tidak terbaca");
            if (requestCode == REQ_IMPORT_PET) {
                String petId = CustomPets.saveProcessed(this, src);
                Prefs.savePetId(this, petId);
                if (!Prefs.petEnabled(this)) Prefs.savePetEnabled(this, true);
                buildPetGrid();
                refreshAll();
                Toast.makeText(this, tr("Petku ditambahkan"),
                        Toast.LENGTH_SHORT).show();
                return;
            }
            String id = Stickers.saveProcessed(this, src);
            activeCategory = "Semua";
            buildChips();
            select("custom:" + id);
            Toast.makeText(this, tr("Stiker ditambahkan"), Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, tr("Gagal impor gambar: " + e.getMessage()),
                    Toast.LENGTH_LONG).show();
        }
    }

    // ============================================================ status
    private void refreshPreviews() {
        if (previewBar != null) previewBar.refresh();
        if (themePreviewBar != null) themePreviewBar.refresh();
        for (BarView b : presetBars) b.invalidate();
    }

    private void refreshAll() {
        refreshPreviews();
        updateStatus();
        updateSelectedName();
        syncSwitches();
        if (berandaChips != null && berandaChips.getChildCount() == 0) {
            buildChips();
            buildGrids();
            buildPresets();
            buildThemes();
        }
    }

    private void updateStatus() {
        boolean serviceOn = BarAccessibilityService.isEnabled(this);
        boolean barOn = Prefs.barEnabled(this);
        String text = serviceOn && barOn ? "Bar aktif."
                : serviceOn ? "Bar dimatikan dari sakelar."
                : "Bar belum aktif. Ketuk Terapkan untuk mengaktifkan.";
        if (statusLine != null) statusLine.setText(tr(text));
        if (serviceStatus != null) {
            serviceStatus.setText(tr(serviceOn
                    ? "Aksesibilitas aktif."
                    : "Aksesibilitas belum aktif. Bar tidak bisa digambar."));
        }
        if (enableBtn != null)
            enableBtn.setVisibility(serviceOn ? View.GONE : View.VISIBLE);
        updateBehaviorLabels();
    }

    private void updateSelectedName() {
        if (selectedName == null) return;
        String name = Prefs.isCustom(this)
                ? "Stikerku"
                : Characters.byId(this, Prefs.builtinId(this)).name;
        String pct = lastBattery.percent >= 0 ? lastBattery.percent + "%" : "--%";
        selectedName.setText(tr(name + " · " + pct
                + (lastBattery.charging ? " · ngecas" : "")));
    }


    /** Logo app: ikon Stickery terpilih (Oyen flat peluk baterai),
     *  sama persis dengan ikon launcher. */
    private class LogoView extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG
                | Paint.FILTER_BITMAP_FLAG);
        private Bitmap logo;
        LogoView(Context c) {
            super(c);
            int id = c.getResources().getIdentifier(
                    "ic_logo", "drawable", c.getPackageName());
            if (id != 0) {
                try {
                    logo = BitmapFactory.decodeResource(c.getResources(), id);
                } catch (Exception e) { logo = null; }
            }
        }
        @Override protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight();
            RectF box = new RectF(0, 0, w, h);
            p.setStyle(Paint.Style.FILL);
            p.setShadowLayer(dp(3), 0, dp(2), Color.argb(50, 11, 122, 67));
            p.setColor(Color.parseColor("#FEF7DC"));
            canvas.drawRoundRect(box, w * 0.28f, w * 0.28f, p);
            p.clearShadowLayer();
            if (logo != null) {
                canvas.save();
                Path clip = new Path();
                clip.addRoundRect(box, w * 0.28f, w * 0.28f, Path.Direction.CW);
                canvas.clipPath(clip);
                canvas.drawBitmap(logo, null, box, p);
                canvas.restore();
            }
        }
    }

    /** Tombol lingkaran putih: 0 = cari, 1 = lonceng (titik merah). */
    private class CircleIconView extends View {
        private final int kind;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        CircleIconView(Context c, int kind) { super(c); this.kind = kind; }
        @Override protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight();
            if (kind != 2) {
                p.setStyle(Paint.Style.FILL);
                p.setShadowLayer(dp(3), 0, dp(1), Color.argb(36, 0, 0, 0));
                p.setShader(new LinearGradient(0, 0, 0, h,
                        Color.WHITE, Color.parseColor("#FFF1DE"),
                        Shader.TileMode.CLAMP));
                canvas.drawCircle(w / 2f, h / 2f, w / 2f - dp(2), p);
                p.setShader(null);
                p.clearShadowLayer();
            }
            p.setColor(INK);
            if (kind == 2) { // globe bahasa, tanpa lingkaran latar
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(dp(2f));
                p.setStrokeCap(Paint.Cap.ROUND);
                float cx = w / 2f, cy = h / 2f, r = w * 0.36f;
                canvas.drawCircle(cx, cy, r, p);
                canvas.drawOval(new RectF(cx - r * 0.45f, cy - r,
                        cx + r * 0.45f, cy + r), p);
                canvas.drawLine(cx - r, cy, cx + r, cy, p);
                canvas.drawLine(cx - r * 0.86f, cy - r * 0.5f,
                        cx + r * 0.86f, cy - r * 0.5f, p);
                canvas.drawLine(cx - r * 0.86f, cy + r * 0.5f,
                        cx + r * 0.86f, cy + r * 0.5f, p);
            } else if (kind == 0) {
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(dp(2.4f));
                p.setStrokeCap(Paint.Cap.ROUND);
                canvas.drawCircle(w * 0.44f, h * 0.44f, w * 0.17f, p);
                canvas.drawLine(w * 0.57f, h * 0.57f, w * 0.70f, h * 0.70f, p);
            } else {
                Path bell = new Path();
                bell.moveTo(w * 0.50f, h * 0.24f);
                bell.quadTo(w * 0.68f, h * 0.30f, w * 0.68f, h * 0.52f);
                bell.lineTo(w * 0.74f, h * 0.66f);
                bell.lineTo(w * 0.26f, h * 0.66f);
                bell.lineTo(w * 0.32f, h * 0.52f);
                bell.quadTo(w * 0.32f, h * 0.30f, w * 0.50f, h * 0.24f);
                bell.close();
                canvas.drawPath(bell, p);
                canvas.drawCircle(w * 0.50f, h * 0.74f, w * 0.055f, p);
                p.setColor(Color.parseColor("#E5484D"));
                canvas.drawCircle(w * 0.68f, h * 0.30f, w * 0.075f, p);
            }
        }
    }

    // ============================================================ helper UI
    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    private TextView label(String s, int sp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(tr(s));
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        t.setTypeface(bold ? (sp >= 17 ? Fonts.extrabold(this) : Fonts.bold(this))
                : Fonts.medium(this));
        return t;
    }

    /** Label tanpa terjemahan (nama aplikasi pengguna). */
    private TextView labelRaw(String s, int sp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        t.setTypeface(bold ? Fonts.bold(this) : Fonts.medium(this));
        return t;
    }

    private TextView sectionTitle(String s) {
        TextView t = label(s, 17, INK, true);
        t.setPadding(0, dp(22), 0, dp(8));
        return t;
    }

    private View aboutDivider() {
        View v = new View(this);
        v.setBackgroundColor(DIVIDER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(1));
        lp.topMargin = dp(14);
        lp.bottomMargin = dp(12);
        v.setLayoutParams(lp);
        return v;
    }

    private TextView aboutHeading(String s) {
        return label(s, 15, INK, true);
    }

    private LinearLayout aboutFeature(String s) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dp(5), 0, 0);
        TextView dot = label("●", 8, PRIMARY, true);
        dot.setPadding(0, dp(4), dp(10), 0);
        row.addView(dot);
        row.addView(label(s, 14, INK, false));
        return row;
    }

    private LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = gradient(Color.parseColor("#FFFBF3"), SURFACE, 18);
        bg.setStroke(dp(1), DIVIDER);
        c.setBackground(bg);
        c.setElevation(dp(3));
        c.setPadding(dp(16), dp(14), dp(16), dp(14));
        return c;
    }

    private GradientDrawable rounded(int color, int radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setColor(color);
        g.setCornerRadius(dp(radiusDp));
        return g;
    }

    /** Gradien diagonal halus; radius 0 untuk latar persegi. */
    private GradientDrawable gradient(int from, int to, int radiusDp) {
        GradientDrawable g = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, new int[]{from, to});
        g.setShape(GradientDrawable.RECTANGLE);
        g.setCornerRadius(dp(radiusDp));
        return g;
    }

    private static int lighten(int color, float f) {
        return CharacterRenderer.lighten(color, f);
    }

    private static int darken(int color, float f) {
        return CharacterRenderer.darken(color, f);
    }

    private RippleDrawable ripple(android.graphics.drawable.Drawable bg) {
        return new RippleDrawable(
                android.content.res.ColorStateList.valueOf(
                        Color.argb(40, 11, 122, 67)), bg, null);
    }

    private Button primaryButton(String s) {
        Button b = new Button(this);
        b.setText(tr(s));
        b.setAllCaps(false);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        b.setTypeface(Fonts.extrabold(this));
        b.setTextColor(Color.WHITE);
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed},
                gradient(Color.parseColor("#0E8A44"), Color.parseColor("#085C31"), 28));
        states.addState(new int[]{},
                gradient(Color.parseColor("#12A150"), PRIMARY, 28));
        b.setBackground(ripple(states));
        b.setElevation(dp(5));
        b.setOnTouchListener(new View.OnTouchListener() {
            @Override public boolean onTouch(View v, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) {
                    v.animate().scaleX(0.985f).scaleY(0.985f).setDuration(80).start();
                } else if (e.getAction() == MotionEvent.ACTION_UP
                        || e.getAction() == MotionEvent.ACTION_CANCEL) {
                    v.animate().scaleX(1f).scaleY(1f).setDuration(120).start();
                }
                return false;
            }
        });
        return b;
    }

    private Button secondaryButton(String s) {
        Button b = new Button(this);
        b.setText(tr(s));
        b.setAllCaps(false);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        b.setTypeface(Fonts.bold(this));
        b.setTextColor(PRIMARY);
        GradientDrawable bg = gradient(SURFACE, Color.parseColor("#EAF6EE"), 16);
        bg.setStroke(dp(2), PRIMARY);
        b.setBackground(ripple(bg));
        b.setElevation(dp(2));
        return b;
    }

    private Button textButton(String s) {
        Button b = new Button(this);
        b.setText(tr(s));
        b.setAllCaps(false);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        b.setTypeface(Fonts.bold(this));
        b.setTextColor(PRIMARY);
        GradientDrawable bg = gradient(SURFACE, Color.parseColor("#EAF6EE"), 16);
        bg.setStroke(dp(2), PRIMARY);
        b.setBackground(ripple(bg));
        b.setElevation(dp(2));
        b.setPadding(dp(18), 0, dp(18), 0);
        b.setMinHeight(dp(48));
        return b;
    }
}
