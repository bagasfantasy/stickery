package id.bagas.custombattery;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.widget.RemoteViews;

/**
 * Widget layar utama: karakter + persen baterai asli, ketuk membuka app.
 * Seluruh widget dirender jadi bitmap supaya font Baloo 2 ikut tampil.
 * Update: periodik 30 menit (batas sistem), saat charger dicolok/dilepas,
 * dan langsung dari service bar saat persen berubah.
 */
public class BatteryWidgetProvider extends AppWidgetProvider {

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        CrashLog.install(context);
        if (ids == null) return;
        for (int id : ids) {
            try { updateOne(context, manager, id); }
            catch (Throwable ignored) { }
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String a = intent.getAction();
        if (Intent.ACTION_POWER_CONNECTED.equals(a)
                || Intent.ACTION_POWER_DISCONNECTED.equals(a)
                || Intent.ACTION_BATTERY_LOW.equals(a)
                || Intent.ACTION_BATTERY_OKAY.equals(a)) {
            updateAll(context);
        }
    }

    public static void updateAll(Context context) {
        try {
            AppWidgetManager manager = AppWidgetManager.getInstance(context);
            int[] ids = manager.getAppWidgetIds(
                    new ComponentName(context, BatteryWidgetProvider.class));
            for (int id : ids) updateOne(context, manager, id);
        } catch (Exception ignored) { }
    }

    private static void updateOne(Context context, AppWidgetManager manager, int id) {
        if (context == null || manager == null) return;
        // Build manual tanpa R.java: cari id resource saat runtime.
        int layoutId = context.getResources().getIdentifier(
                "widget_battery", "layout", context.getPackageName());
        int imageId = context.getResources().getIdentifier(
                "widget_image", "id", context.getPackageName());
        RemoteViews views = new RemoteViews(context.getPackageName(), layoutId);
        views.setImageViewBitmap(imageId, render(context));
        Intent open = new Intent(context, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(context, 0, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(imageId, pi);
        manager.updateAppWidget(id, views);
    }

    /** Render kartu widget: latar tema efektif, unit karakter+baterai,
     *  persen besar Baloo 2, label status. */
    static Bitmap render(Context c) {
        int w = 640, h = 420;
        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        Characters.Theme theme = Characters.theme(Prefs.effectiveTheme(c));
        Battery battery = Battery.current(c);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.FILL);
        p.setShader(new LinearGradient(0, 0, w, h,
                CharacterRenderer.lighten(theme.bg, 0.14f), theme.bg,
                Shader.TileMode.CLAMP));
        canvas.drawRoundRect(new RectF(0, 0, w, h), 56, 56, p);
        p.setShader(null);

        boolean custom = Prefs.isCustom(c);
        Bitmap bmp = custom ? Stickers.selectedBitmap(c)
                : CharAssets.load(c, Characters.byId(c, Prefs.builtinId(c)).asset);
        CharacterRenderer renderer = new CharacterRenderer();
        CharacterRenderer.pillTypeface = Fonts.semibold(c);
        CharacterRenderer.syncStyle(c);
        float unitH = 210f;
        float unitW = Math.max(unitH * 2.05f, renderer.measureUnitWidth(
                unitH, battery.percent, battery.charging));
        if (unitW > w - 48f) { // susutkan proporsional, persen tetap muat
            unitH *= (w - 48f) / unitW;
            unitW = w - 48f;
        }
        renderer.drawUnit(canvas, (w - unitW) / 2f, 26f, unitW, unitH,
                bmp, custom && bmp != null, battery.percent, battery.charging,
                theme, 0, 0f, 1f, battery.percent >= 100);

        p.setColor(theme.fg);
        p.setTypeface(Fonts.extrabold(c));
        p.setTextAlign(Paint.Align.CENTER);
        p.setTextSize(92f);
        canvas.drawText((battery.percent >= 0 ? battery.percent : 0) + "%",
                w / 2f, 348f, p);
        p.setTypeface(Fonts.bold(c));
        p.setTextSize(34f);
        p.setColor(battery.charging ? Color.parseColor("#0B7A43") : theme.fg);
        String status = battery.percent >= 100 && battery.charging ? "Penuh"
                : battery.charging ? "Mengisi daya" : "Stickery";
        canvas.drawText(I18n.t(c, status), w / 2f, 394f, p);
        return out;
    }
}
