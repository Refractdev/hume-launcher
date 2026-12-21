package com.petrobot.hume;

import android.content.Context;
import android.media.AudioManager;
import android.view.KeyEvent;

/**
 * Original short, soft UI tones for focus, selection and Back.
 * SoundPool loads once; navigation never blocks on sound decoding. Settings -> Home -> Navigation sounds.
 */
final class Clicks {
    static final float VOLUME = 0.6f;
    private static android.media.SoundPool pool;
    private static int focusSound,selectSound,backSound;
    private static final java.util.Set<Integer> loaded=java.util.Collections.synchronizedSet(new java.util.HashSet<>());

    private Clicks() {
    }

    static boolean enabled(Context c) {
        return c.getSharedPreferences("sounds", Context.MODE_PRIVATE).getBoolean("nav_sounds", true);
    }

    static void setEnabled(Context c, boolean on) {
        c.getSharedPreferences("sounds", Context.MODE_PRIVATE).edit().putBoolean("nav_sounds", on).apply();
    }

    static synchronized void init(Context c) {
        if(pool!=null)return;
        pool=new android.media.SoundPool.Builder().setMaxStreams(3).setAudioAttributes(new android.media.AudioAttributes.Builder()
                .setUsage(android.media.AudioAttributes.USAGE_ASSISTANCE_SONIFICATION).setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build();
        pool.setOnLoadCompleteListener((p,id,status)->{if(status==0)loaded.add(id);});
        try {
            try(android.content.res.AssetFileDescriptor f=c.getAssets().openFd("sounds/focus.wav")){focusSound=pool.load(f,1);}
            try(android.content.res.AssetFileDescriptor f=c.getAssets().openFd("sounds/select.wav")){selectSound=pool.load(f,1);}
            try(android.content.res.AssetFileDescriptor f=c.getAssets().openFd("sounds/back.wav")){backSound=pool.load(f,1);}
        }catch(java.io.IOException e){android.util.Log.w("Hume","UI tones unavailable",e);}
    }
    private static void tone(Context c,int sound,float rate) {
        if(pool!=null&&sound!=0&&loaded.contains(sound)&&enabled(c))pool.play(sound,VOLUME,VOLUME,1,0,rate);
    }

    /** Focus moved: Android's focus sound for that direction. */
    static void move(Context c,int keyCode){init(c);tone(c,focusSound,keyCode==KeyEvent.KEYCODE_DPAD_LEFT?.94f:keyCode==KeyEvent.KEYCODE_DPAD_RIGHT?1.04f:1f);}
    static void select(Context c){init(c);tone(c,selectSound,1);}
    static void back(Context c){init(c);tone(c,backSound,1);}

    // ------------------------------------------------------------ Android's own sounds

    /*
     * Android plays its own click (on every View click) and focus sounds (when it moves focus for a
     * D-pad press) according to the TV's system setting, not Hume's. So Hume silences them on its
     * views and moves focus itself; its own sounds above, governed by the Sounds switch, are then
     * the only ones (and there are no double clicks when it is on).
     */

    private static final android.view.ViewGroup.OnHierarchyChangeListener QUIET =
            new android.view.ViewGroup.OnHierarchyChangeListener() {
                @Override public void onChildViewAdded(android.view.View parent, android.view.View child) {
                    quiet(child);
                }

                @Override public void onChildViewRemoved(android.view.View parent, android.view.View child) {
                }
            };

    /** Silences Android's click sound on a view tree, including views added to it later. */
    static void quiet(android.view.View v) {
        v.setSoundEffectsEnabled(false);
        if(android.os.Build.VERSION.SDK_INT>=26)v.setDefaultFocusHighlightEnabled(false);
        if (!(v instanceof android.view.ViewGroup)) return;
        android.view.ViewGroup g = (android.view.ViewGroup) v;
        // These widgets rely on their own hierarchy listener; their children are still silenced.
        if (!(g instanceof android.widget.RadioGroup) && !(g instanceof android.widget.TableLayout)) {
            g.setOnHierarchyChangeListener(QUIET);
        }
        for (int i = 0; i < g.getChildCount(); i++) quiet(g.getChildAt(i));
    }

    /**
     * A D-pad press nothing else used: move focus here, so Android doesn't (with its own sound).
     * Returns true when focus moved.
     */
    static boolean moveFocus(android.view.Window w, KeyEvent ev) {
        if (ev.getAction() != KeyEvent.ACTION_DOWN || w == null) return false;
        int dir;
        switch (ev.getKeyCode()) {
            case KeyEvent.KEYCODE_DPAD_UP: dir = android.view.View.FOCUS_UP; break;
            case KeyEvent.KEYCODE_DPAD_DOWN: dir = android.view.View.FOCUS_DOWN; break;
            case KeyEvent.KEYCODE_DPAD_LEFT: dir = android.view.View.FOCUS_LEFT; break;
            case KeyEvent.KEYCODE_DPAD_RIGHT: dir = android.view.View.FOCUS_RIGHT; break;
            default: return false;
        }
        android.view.View f = w.getDecorView().findFocus();
        if (f == null) return false;
        android.view.View n = f.focusSearch(dir);
        return n != null && n != f && n.requestFocus(dir);
    }

    /** Hume's dialog builder (system dark alert style), following the Sounds switch like the rest of Hume. */
    static android.app.AlertDialog.Builder dialog(Context c) {
        return new android.app.AlertDialog.Builder(c, android.R.style.Theme_DeviceDefault_Dialog_Alert) {
            @Override public android.app.AlertDialog create() {
                android.app.AlertDialog d = super.create();
                quiet(d);
                return d;
            }
        };
    }

    private static void styleDialog(android.view.View view,Context c) {
        if(view instanceof android.widget.TextView){
            android.widget.TextView t=(android.widget.TextView)view;
            t.setTypeface(Ui.font(c,"medium"));t.setTextColor(android.graphics.Color.WHITE);
            if(view instanceof android.widget.Button){
                t.setAllCaps(false);Ui.textSize(t,16);t.setPadding(Ui.px(c,20),Ui.px(c,10),Ui.px(c,20),Ui.px(c,10));
                android.graphics.drawable.StateListDrawable states=new android.graphics.drawable.StateListDrawable();
                android.graphics.drawable.GradientDrawable focused=new android.graphics.drawable.GradientDrawable();focused.setColor(0xFFFFFFFF);focused.setCornerRadius(Ui.px(c,13));
                android.graphics.drawable.GradientDrawable idle=new android.graphics.drawable.GradientDrawable();idle.setColor(0x26FFFFFF);idle.setCornerRadius(Ui.px(c,13));
                states.addState(new int[]{android.R.attr.state_focused},focused);states.addState(new int[]{},idle);t.setBackground(states);
                t.setTextColor(new android.content.res.ColorStateList(new int[][]{new int[]{android.R.attr.state_focused},new int[]{}},new int[]{0xFF11151C,0xFFFFFFFF}));
            }else Ui.textSize(t,view.getId()==android.R.id.message?17:20);
        }
        if(view instanceof android.view.ViewGroup){android.view.ViewGroup group=(android.view.ViewGroup)view;for(int i=0;i<group.getChildCount();i++)styleDialog(group.getChildAt(i),c);}
    }

    /** A dialog that follows the Sounds switch too (its own window). */
    static void quiet(android.app.Dialog d) {
        d.setOnShowListener(x -> {
            if (d.getWindow() != null) {
                android.view.Window w=d.getWindow();Context c=d.getContext();
                android.graphics.drawable.GradientDrawable background=new android.graphics.drawable.GradientDrawable();
                background.setColor(0xF22B3341);background.setCornerRadius(Ui.px(c,22));
                w.setBackgroundDrawable(background);
                w.setLayout(Math.min(Ui.screen(c).x-Ui.px(c,90),Ui.px(c,640)),android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
                w.addFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                android.view.WindowManager.LayoutParams lp=w.getAttributes();lp.dimAmount=.42f;w.setAttributes(lp);
                styleDialog(w.getDecorView(),c);quiet(w.getDecorView());
            }
        });
    }
}
