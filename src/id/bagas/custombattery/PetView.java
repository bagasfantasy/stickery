package id.bagas.custombattery;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * Screen Pet standalone: jendela overlay seukuran pet saja (sentuhan di
 * luar pet tembus ke aplikasi). Perilaku ala benchmark Shimeji: jalan di
 * tepi bawah, manjat pinggir, duduk diam, tidur, senang diketuk, bisa
 * diseret dan dilempar (fisika jatuh sederhana). Aset pose khusus pet
 * (assets/pets), terpisah dari stiker bar. Loop berhenti saat sembunyi.
 */
public class PetView extends View {
    public interface Mover { void moveTo(int x, int y); }

    private static final String[] BASE_IDS = {"realcat", "cat", "frog"};
    private static final String[] BASE_NAMES = {
        "Kucing Oren Realistis", "Kucing Chibi", "Kodok Chibi"};

    /** Pet bawaan + pet khusus flavor (personal saja; komersial kosong). */
    public static String[] petIds() {
        String[] extra = PersonalCatalog.petIds();
        String[] out = new String[BASE_IDS.length + extra.length];
        System.arraycopy(BASE_IDS, 0, out, 0, BASE_IDS.length);
        System.arraycopy(extra, 0, out, BASE_IDS.length, extra.length);
        return out;
    }
    public static String[] petNames() {
        String[] extra = PersonalCatalog.petNames();
        String[] out = new String[BASE_NAMES.length + extra.length];
        System.arraycopy(BASE_NAMES, 0, out, 0, BASE_NAMES.length);
        System.arraycopy(extra, 0, out, BASE_NAMES.length, extra.length);
        return out;
    }

    private static final int IDLE = 0, WALK = 1, CLIMB = 2, SLEEP = 3,
            HAPPY = 4, TIRED = 5, FALL = 6, DRAG = 7;
    private static final String[] POSES =
            {"idle", "walk1", "walk2", "walk3", "walk4", "climb1", "climb2", "climb3", "climb4", "sleep", "happy", "tired"};

    private final Map<String, Bitmap> frames = new HashMap<String, Bitmap>();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG
            | Paint.FILTER_BITMAP_FLAG);
    private final Paint shadow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random rnd = new Random();
    private Mover mover;
    private String petId = "";
    private int state = IDLE;
    private int dir = 1;                 // 1 kanan, -1 kiri
    private float x, y;                  // posisi jendela (px)
    private float vx, vy;                // kecepatan lempar (px/detik)
    private float moveDX = 1, moveDY = 0; // arah jalan 8 arah (unit)
    private long nextNapAt;               // jadwal tidur berkala
    private int screenW, screenH, ceilingY;
    private long stateUntil, lastTick, lastInteract;
    private int walkFrame;
    private float walkDist; // jarak tempuh untuk sinkron langkah
    private long frameAt;
    private boolean running;
    private int batteryPercent = 100;
    private boolean charging;
    private float downRawX, downRawY, grabDX, grabDY, lastRawX, lastRawY;
    private long downAt, lastMoveAt;
    private float tossVX, tossVY;

    public PetView(Context c) {
        super(c);
        shadow.setColor(0x33000000);
    }

    public void setMover(Mover m) { mover = m; }
    public boolean isRunning() { return running; }
    public String stateLabel() {
        switch (state) {
            case WALK: return "jalan";
            case CLIMB: return "manjat";
            case SLEEP: return "tidur";
            case HAPPY: return "senang";
            case TIRED: return "lemas";
            case FALL: return "jatuh";
            case DRAG: return "diseret";
            default: return "diam";
        }
    }
    public void setBattery(Battery b) {
        batteryPercent = b.percent; charging = b.charging;
    }
    public void setBounds(int w, int h, int ceiling) {
        screenW = w; screenH = h; ceilingY = ceiling;
        clampPos();
    }
    public int petSizePx() {
        return Math.round(Prefs.petSize(getContext())
                * getResources().getDisplayMetrics().density);
    }
    private float density() {
        return getResources().getDisplayMetrics().density;
    }
    private int floorY() { return Math.max(ceilingY, screenH - petSizePx()); }

    /** Muat ulang aset bila pet/ukuran berubah; posisi awal di lantai. */
    public void reload() {
        String id = Prefs.petId(getContext());
        if (!id.equals(petId)) {
            petId = id;
            for (Bitmap b : frames.values()) if (b != null) b.recycle();
            frames.clear();
            if (CustomPets.isCustom(id)) {
                // pet gambar sendiri: satu pose untuk semua state;
                // gerakannya bob/miring/squash di onDraw
                Bitmap b = CustomPets.load(getContext(), id);
                if (b == null) { // file hilang: fallback kucing realistis
                    id = "realcat";
                    Prefs.savePetId(getContext(), id);
                    for (String pose : POSES) frames.put(pose, load(id, pose));
                } else {
                    frames.put("idle", b);
                }
                petId = id;
            } else {
                for (String pose : POSES) frames.put(pose, load(id, pose));
            }
            state = IDLE;
            stateUntil = SystemClock.uptimeMillis() + 2500;
            lastInteract = SystemClock.uptimeMillis();
            nextNapAt = lastInteract + 50000;
        }
        if (screenW > 0 && y == 0 && x == 0) {
            x = screenW * 0.6f; y = floorY();
        }
        clampPos();
        pushPos();
        invalidate();
    }

    private Bitmap load(String id, String pose) {
        InputStream in = null;
        try {
            in = getContext().getAssets().open("pets/" + id + "_" + pose + ".png");
            return BitmapFactory.decodeStream(in);
        } catch (Exception e) {
            return null;
        } finally {
            if (in != null) try { in.close(); } catch (Exception ignored) { }
        }
    }

    public void start() {
        if (running) return;
        running = true;
        lastTick = SystemClock.uptimeMillis();
        handler.postDelayed(tick, 50);
    }
    public void stop() {
        running = false;
        handler.removeCallbacks(tick);
    }

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            if (!running) return;
            try { step(); } catch (Throwable ignored) { }
            handler.postDelayed(this, 50);
        }
    };

    private void setState(int s, long durMs) {
        state = s;
        stateUntil = SystemClock.uptimeMillis() + durMs;
    }

    /** Mulai jalan: pilih 1 dari 8 arah (lurus + diagonal) ala
     *  karakter game bila toggle diagonal nyala; kalau mati, jalan
     *  horizontal di tepi bawah seperti semula. */
    private void startWalk(long durMs) {
        if (Prefs.petDiagonal(getContext())) {
            int[][] dirs = {{1,0},{1,1},{0,1},{-1,1},
                    {-1,0},{-1,-1},{0,-1},{1,-1}};
            int[] d = dirs[rnd.nextInt(dirs.length)];
            float inv = (d[0] != 0 && d[1] != 0) ? 0.7071f : 1f;
            moveDX = d[0] * inv; moveDY = d[1] * inv;
        } else {
            moveDX = rnd.nextBoolean() ? 1 : -1; moveDY = 0;
        }
        if (moveDX != 0) dir = moveDX > 0 ? 1 : -1;
        setState(WALK, durMs);
    }

    private void step() {
        long now = SystemClock.uptimeMillis();
        float dt = Math.min(0.1f, (now - lastTick) / 1000f);
        lastTick = now;
        if (screenW == 0) return;
        float speed = 55f * density() * Prefs.petSpeed(getContext()) / 100f;
        boolean lowBatt = batteryPercent < 20 && !charging;

        switch (state) {
            case WALK: {
                x += moveDX * speed * dt;
                y += moveDY * speed * dt;
                if (!Prefs.petDiagonal(getContext())) {
                    // mode klasik: kembali meluncur ke lantai
                    float fy = floorY();
                    y += Math.max(-speed * dt,
                            Math.min(speed * dt, fy - y));
                }
                // frame terikat jarak tempuh (anti kaki meluncur):
                // satu siklus penuh = 0,72x ukuran pet
                walkDist += speed * dt;
                int nFrames = frames.get("walk3") != null ? 4 : 2;
                walkFrame = (int) (walkDist / (petSizePx() * 0.72f / nFrames))
                        % nFrames;
                boolean hitSide = false;
                if (x <= 0) { x = 0; moveDX = Math.abs(moveDX); hitSide = true; }
                if (x >= screenW - petSizePx()) {
                    x = screenW - petSizePx();
                    moveDX = -Math.abs(moveDX); hitSide = true;
                }
                if (y <= ceilingY) { y = ceilingY; moveDY = Math.abs(moveDY); }
                if (y >= floorY()) { y = floorY(); moveDY = -Math.abs(moveDY); }
                if (moveDX != 0) dir = moveDX > 0 ? 1 : -1;
                if (hitSide && rnd.nextInt(100) < 25) {
                    setState(CLIMB, 20000);
                } else if (now > stateUntil) {
                    setState(IDLE, 2000 + rnd.nextInt(3000));
                }
                break;
            }
            case CLIMB: {
                y -= speed * 0.8f * dt;
                walkDist += speed * 0.8f * dt;
                int nFrames = frames.get("climb1") != null ? 4 : 2;
                walkFrame = (int) (walkDist / (petSizePx() * 0.72f / nFrames))
                        % nFrames;
                if (y <= ceilingY) {
                    y = ceilingY;
                    // sampai atas: jatuh lagi dengan gaya
                    vx = -dir * speed * 0.7f; vy = 0;
                    setState(FALL, 10000);
                }
                break;
            }
            case FALL: {
                vy += 2600f * density() * dt;
                x += vx * dt; y += vy * dt;
                if (x < 0) { x = 0; vx = Math.abs(vx) * 0.5f; }
                if (x > screenW - petSizePx()) {
                    x = screenW - petSizePx(); vx = -Math.abs(vx) * 0.5f;
                }
                if (y >= floorY()) {
                    y = floorY();
                    if (vy > 900f * density()) {
                        vy = -vy * 0.35f; vx *= 0.6f;
                    } else {
                        setState(HAPPY, 1200);
                    }
                }
                break;
            }
            case DRAG:
                break;
            default: { // IDLE / SLEEP / HAPPY / TIRED (di tempat)
                if (now > stateUntil) {
                    if (state == SLEEP) {
                        // bangun dari tidur 45 detik; tidur lagi nanti
                        lastInteract = now;
                        nextNapAt = now + 75000;
                        startWalk(5000 + rnd.nextInt(5000));
                    } else if ((lowBatt && batteryPercent < 12)
                            || now >= nextNapAt
                            || now - lastInteract > 50000) {
                        // tidur berkala yang kelihatan: 45 detik,
                        // pose meringkuk + Zzz + napas, bangun diketuk
                        setState(SLEEP, 45000);
                    } else if (lowBatt) {
                        setState(TIRED, 6000);
                    } else if (rnd.nextInt(100) < 70) {
                        startWalk(4000 + rnd.nextInt(6000));
                    } else {
                        setState(IDLE, 2500 + rnd.nextInt(3000));
                    }
                }
            }
        }
        clampPos();
        pushPos();
        invalidate();
    }


    private void clampPos() {
        if (screenW == 0) return;
        x = Math.max(0, Math.min(x, screenW - petSizePx()));
        y = Math.max(ceilingY, Math.min(y, floorY()));
    }
    private void pushPos() {
        if (mover != null) mover.moveTo(Math.round(x), Math.round(y));
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (Prefs.petGhost(getContext())) return false;
        long now = SystemClock.uptimeMillis();
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (state == SLEEP) { // ketuk membangunkan
                    lastInteract = now;
                    nextNapAt = now + 75000;
                }
                downRawX = lastRawX = e.getRawX();
                downRawY = lastRawY = e.getRawY();
                grabDX = e.getRawX() - x; grabDY = e.getRawY() - y;
                downAt = now; lastMoveAt = now;
                tossVX = tossVY = 0;
                setState(DRAG, 60000);
                return true;
            case MotionEvent.ACTION_MOVE: {
                float nx = e.getRawX() - grabDX;
                float ny = e.getRawY() - grabDY;
                long dtMs = Math.max(1, now - lastMoveAt);
                tossVX = (e.getRawX() - lastRawX) * 1000f / dtMs;
                tossVY = (e.getRawY() - lastRawY) * 1000f / dtMs;
                lastRawX = e.getRawX(); lastRawY = e.getRawY();
                lastMoveAt = now;
                x = nx; y = ny;
                clampPos(); pushPos(); invalidate();
                return true;
            }
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL: {
                lastInteract = now;
                float moved = Math.abs(e.getRawX() - downRawX)
                        + Math.abs(e.getRawY() - downRawY);
                if (moved < 24 * density() && now - downAt < 350) {
                    // ketuk: lompat senang
                    vx = 0; vy = -620f * density();
                    if (y >= floorY() - 2) y = floorY() - 2;
                    setState(FALL, 10000);
                    performHapticFeedback(
                            android.view.HapticFeedbackConstants.CONTEXT_CLICK);
                } else if (y < floorY() - 4 || Math.abs(tossVY) > 200) {
                    vx = Math.max(-1400f * density(),
                            Math.min(1400f * density(), tossVX));
                    vy = Math.max(-1600f * density(),
                            Math.min(1600f * density(), tossVY));
                    if (vx != 0) dir = vx > 0 ? 1 : -1;
                    setState(FALL, 10000);
                } else {
                    setState(IDLE, 2000);
                }
                return true;
            }
        }
        return super.onTouchEvent(e);
    }

    private Bitmap currentFrame() {
        String pose;
        switch (state) {
            case WALK: pose = "walk" + (walkFrame + 1); break;
            case CLIMB:
                // kucing realistis punya pose manjat khusus (slot tired)
                pose = frames.get("climb1") != null
                        ? "climb" + ((walkFrame % 4) + 1)
                        : "walk" + ((walkFrame % 2) + 1);
                break;
            case SLEEP: pose = "sleep"; break;
            case HAPPY: pose = "happy"; break;
            case TIRED: pose = "tired"; break;
            case FALL: case DRAG: pose = "happy"; break;
            default: pose = "idle";
        }
        Bitmap b = frames.get(pose);
        if (b == null) b = frames.get("idle");
        return b;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        Bitmap b = currentFrame();
        if (b == null) return;
        int size = Math.min(getWidth(), getHeight());
        if (size <= 0) size = petSizePx();
        // bayangan tanah halus (hanya dekat lantai)
        if (screenH == 0 || y > floorY() - size * 0.6f)
            canvas.drawOval(size * 0.18f, size * 0.92f,
                    size * 0.82f, size * 0.99f, shadow);
        canvas.save();
        if (state == WALK) {
            // bob badan + miring halus mengikuti fase langkah
            double ph = walkDist / Math.max(1f, petSizePx() * 0.72f)
                    * Math.PI * 2;
            canvas.translate(0, (float) (-Math.abs(Math.sin(ph))
                    * size * 0.022f));
            // miring mengikuti arah diagonal (naik/turun lereng)
            canvas.rotate((float) (Math.sin(ph) * 1.6f)
                    + moveDY * 9f, size / 2f, size * 0.85f);
            if (CustomPets.isCustom(petId)) {
                // satu pose: squash-stretch halus dari alas supaya
                // langkah terasa walau kaki tidak berganti frame
                float sq = (float) Math.sin(ph * 2);
                canvas.scale(1f + sq * 0.03f, 1f - sq * 0.04f,
                        size / 2f, size);
            }
        }
        // foto sendiri tidak dicerminkan (teks/wajah tidak terbalik)
        boolean flip = !CustomPets.isCustom(petId) && dir < 0
                && (state == WALK || state == FALL || state == CLIMB);
        if (state == CLIMB && frames.get("climb1") == null) {
            // Pet chibi menghadap depan: manjat tegak menghadap penonton
            // (rotasi +-90 membuat kepala menyamping/terbalik, bug
            // screenshot Pikachu). Cermin sesuai dinding + goyang kecil
            // mengikuti fase langkah.
            if (dir < 0 && !CustomPets.isCustom(petId))
                canvas.scale(-1, 1, size / 2f, size / 2f);
            double ph = walkDist / Math.max(1f, petSizePx() * 0.72f)
                    * Math.PI * 2;
            canvas.translate((float) (Math.sin(ph) * size * 0.02f * dir),
                    (float) (-Math.abs(Math.cos(ph)) * size * 0.015f));
            canvas.rotate((float) (Math.sin(ph) * 3f * dir),
                    size / 2f, size / 2f);
        } else if (flip) {
            canvas.scale(-1, 1, size / 2f, size / 2f);
        }
        if (state == SLEEP) {
            // napas halus: skala membesar-mengecil dari alas
            float br = 1f + (float) Math.sin(
                    SystemClock.uptimeMillis() / 700.0) * 0.02f;
            canvas.scale(br, br, size / 2f, size);
        }
        canvas.drawBitmap(b, null,
                new android.graphics.RectF(0, 0, size, size), paint);
        canvas.restore();
        if (state == SLEEP) {
            // Zzz naik bergantian di kanan atas kepala
            Paint zp = new Paint(Paint.ANTI_ALIAS_FLAG);
            zp.setColor(0xFF5B7C99);
            zp.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            long t = SystemClock.uptimeMillis();
            for (int i = 0; i < 3; i++) {
                float ph = ((t / 900f) + i / 3f) % 1f;
                zp.setTextSize(size * (0.13f + 0.07f * ph));
                zp.setAlpha((int) (230 * (1f - ph)));
                canvas.drawText("Z", size * (0.72f + 0.10f * ph),
                        size * (0.30f - 0.22f * ph), zp);
            }
        }
    }
}
