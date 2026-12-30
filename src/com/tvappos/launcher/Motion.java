package com.tvappos.launcher;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.view.animation.PathInterpolator;

import java.util.List;

/**
 * Motion setting (Settings → Home → Motion & Sound, or Control Center), for the whole TV:
 * - Full: every transition, plus ambient motion (wallpaper drift, focus sway, slow carousel zoom).
 * - Reduced: transitions at 60% length, no ambient motion and shorter slides.
 * - Off: changes are instant; nothing moves on its own.
 * Every animation duration in tvappOS goes through {@link #d}; looping animations ask {@link #ambient}
 * first (a zero-length loop would spin). Read once and cached, since it is used on every frame.
 */
final class Motion {
    static final int FULL = 0, REDUCED = 1, OFF = 2;
    static final String[] NAMES = {"Full", "Reduced", "Off"};

    private static volatile int level = -1;
    private static volatile boolean systemOff;

    private Motion() {
    }

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("motion", Context.MODE_PRIVATE);
    }

    static void init(Context c) {
        level = prefs(c).getInt("level", FULL);
        try{systemOff=android.provider.Settings.Global.getFloat(c.getContentResolver(),android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,1)==0;}catch(Exception ignored){systemOff=false;}
    }

    static int level() {
        return systemOff?OFF:Math.max(0,Math.min(2,level));
    }

    static void set(Context c, int l) {
        level = l;
        prefs(c).edit().putInt("level", l).apply();
    }

    /** Full → Reduced → Off → Full (Control Center). */
    static void cycle(Context c) {
        set(c, (level() + 1) % 3);
    }

    /** An animation's length under the current setting (ms). */
    static long d(long ms) {
        switch (level()) {
            case OFF: return 0;
            case REDUCED: return ms * 3 / 5;
            default: return ms;
        }
    }

    /** A slide or lift distance under the current setting (px). */
    static float dist(float px) {
        switch (level()) {
            case OFF: return 0;
            case REDUCED: return px / 2;
            default: return px;
        }
    }

    /** Motion that runs by itself (loops, drift, sway, slow zoom): only at Full. */
    static boolean ambient() {
        return level() == FULL;
    }

    /** Approximate settling curve; not measured Apple timing. */
    static final PathInterpolator SETTLE = new PathInterpolator(0.2f, 0f, 0f, 1f);

    /**
     * Items arriving one after another (launcher cascade): each fades up from slightly below and
     * slightly smaller, 22 ms after the one before. Instant when Motion is Off.
     */
    static void cascade(List<? extends View> views, float lift) {
        if (level() == OFF) return;
        for (int i = 0; i < views.size(); i++) {
            View v = views.get(i);
            v.animate().cancel();
            v.setAlpha(0f);
            v.setTranslationY(dist(lift));
            android.view.ViewPropertyAnimator animation=v.animate().alpha(1f).translationY(0).setStartDelay(stagger(i));
            if(!(v instanceof FocusCard)) {
                v.setScaleX(.97f);v.setScaleY(.97f);animation.scaleX(1).scaleY(1);
            }
            animation.setDuration(d(ShellMotion.ITEM_CASCADE_MS)).setInterpolator(SETTLE).withLayer().start();
        }
    }

    /** Stagger between items appearing one after another (ms). */
    static long stagger(int i) {
        return level() == FULL ? Math.min(i, 12) * 22L : 0;
    }
}
