package com.tvappos.launcher;

import android.content.Context;
import android.os.SystemClock;
import android.view.View;
import android.widget.FrameLayout;

/** Retargetable damped focus spring. There is no idle animation or per-frame allocation. */
final class FocusCard extends FrameLayout {
    View foreground, illumination;float focusScale=1.15f;
    private final boolean staticShellFocus;
    private float progress, target, layerX, layerY;
    private final MotionValue focusMotion=new MotionValue(0,v->{progress=v;apply();});
    private android.animation.ObjectAnimator editMotion;
    void editing(boolean enabled){if(editMotion!=null){editMotion.cancel();editMotion=null;}setRotation(0);if(enabled&&Motion.level()==Motion.FULL){editMotion=android.animation.ObjectAnimator.ofFloat(this,"rotation",-.65f,.65f);editMotion.setDuration(ShellMotion.EDIT_WOBBLE_MS);editMotion.setRepeatCount(android.animation.ValueAnimator.INFINITE);editMotion.setRepeatMode(android.animation.ValueAnimator.REVERSE);editMotion.start();}}
    private static int direction;
    private static long lastInput;
    private static boolean fast;
    FocusCard(Context c){super(c);staticShellFocus=!(c instanceof NativeUiActivity);setCameraDistance(Ui.px(c,4500));}
    static void navigation(int key){
        long now=SystemClock.uptimeMillis();fast=now-lastInput<ShellMotion.FOCUS_FAST_INPUT_MS;lastInput=now;direction=key;
    }
    void focused(boolean focus){
        target=focus?1:0;
        if(!isAttachedToWindow()){progress=target;focusMotion.snap(target);apply();return;}
        if(Motion.level()!=Motion.FULL){stop();progress=target;layerX=layerY=0;focusMotion.snap(target);apply();return;}
        if(focus&&foreground!=null){layerX=direction==22?1:direction==21?-1:0;layerY=direction==20?1:direction==19?-1:0;}
        else if(!focus)layerX=layerY=0;
        focusMotion.response=fast?1.22f:1;focusMotion.to(target);
    }
    /** Only separate, supplied foreground layers receive the small icon parallax. */
    void lean(float x,float y){if(foreground==null||Motion.level()!=Motion.FULL||target<.5f)return;layerX=Math.max(-1,Math.min(1,x));layerY=Math.max(-1,Math.min(1,y));apply();}
    private void apply(){
        float p=Math.max(0,Math.min(1.04f,progress)),scale=Motion.level()==Motion.FULL||staticShellFocus?1+(focusScale-1)*p:1;
        setScaleX(scale);setScaleY(scale);setTranslationZ(Ui.px(getContext(),15)*p);
        setElevation(Ui.px(getContext(),5)*p);
        if(foreground!=null){foreground.setScaleX(1+.018f*p);foreground.setScaleY(1+.018f*p);foreground.setTranslationX(layerX*Ui.px(getContext(),2.5f)*p);foreground.setTranslationY(layerY*Ui.px(getContext(),2.5f)*p);}
        if(illumination!=null)illumination.setAlpha(.18f*p);
    }
    void stop(){focusMotion.stop();}
    @Override protected void onAttachedToWindow(){super.onAttachedToWindow();if(hasFocus()){target=progress=1;focusMotion.snap(1);apply();}}
    @Override public void onWindowFocusChanged(boolean focused){super.onWindowFocusChanged(focused);if(focused&&hasFocus())focused(true);}
    @Override protected void onDetachedFromWindow(){editing(false);stop();super.onDetachedFromWindow();}
}
