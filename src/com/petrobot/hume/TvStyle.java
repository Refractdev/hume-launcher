package com.petrobot.hume;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.TextView;

/** Shared classic tvOS-style material and typography. No lens/refraction rendering. */
final class TvStyle {
    static final int BACKGROUND=0xFF121C2C, SURFACE=0xE6293241, SECONDARY=0xFFBAC3D0;
    static GradientDrawable rounded(Context c,int color,float radius){
        GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(Ui.px(c,radius));return d;
    }
    static TextView text(Context c,String label,float size,String weight){
        TextView t=new TextView(c);t.setText(label);t.setTextColor(Color.WHITE);t.setTypeface(Ui.font(c,weight));Ui.textSize(t,size);t.setIncludeFontPadding(false);return t;
    }
    static TextView button(Context c,String label,Runnable action){
        TextView t=text(c,label,16,"medium");t.setGravity(Gravity.CENTER);t.setPadding(Ui.px(c,18),Ui.px(c,10),Ui.px(c,18),Ui.px(c,10));t.setFocusable(true);t.setClickable(true);t.setId(View.generateViewId());
        t.setBackground(rounded(c,0x33FFFFFF,13));
        t.setOnFocusChangeListener((v,on)->{
            t.setBackground(rounded(c,on?Color.WHITE:0x33FFFFFF,13));t.setTextColor(on?0xFF121822:Color.WHITE);
            t.animate().cancel();t.animate().scaleX(on?1.035f:1).scaleY(on?1.035f:1).setDuration(Motion.d(180)).setInterpolator(Motion.SETTLE).start();
        });t.setOnClickListener(v->action.run());Clicks.quiet(t);return t;
    }
    static Frame frame(Context c){return new Frame(c);}
    /** Scroll containers must not clip a focused icon's shadow or scale. */
    static final class Frame extends android.widget.FrameLayout {
        Frame(Context c){super(c);setClipChildren(false);setClipToPadding(false);}
    }
}
