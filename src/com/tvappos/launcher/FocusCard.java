package com.tvappos.launcher;

import android.content.Context;
import android.os.SystemClock;
import android.view.Choreographer;
import android.view.View;
import android.widget.FrameLayout;

/** Retargetable damped focus spring. There is no idle animation or per-frame allocation. */
final class FocusCard extends FrameLayout {
    View foreground, illumination;float focusScale=1.15f;
    private final boolean staticShellFocus;
    private float progress, velocity, target, tiltX, tiltY;
    private final MotionValue focusMotion=new MotionValue(0,v->{progress=v;apply();});
    private final MotionValue pitch=new MotionValue(0,v->{tiltX=v;apply();});
    private final MotionValue yaw=new MotionValue(0,v->{tiltY=v;apply();});
    private android.animation.ObjectAnimator editMotion;
    void editing(boolean enabled){if(editMotion!=null){editMotion.cancel();editMotion=null;}setRotation(0);if(enabled&&Motion.level()==Motion.FULL){editMotion=android.animation.ObjectAnimator.ofFloat(this,"rotation",-.65f,.65f);editMotion.setDuration(ShellMotion.EDIT_WOBBLE_MS);editMotion.setRepeatCount(android.animation.ValueAnimator.INFINITE);editMotion.setRepeatMode(android.animation.ValueAnimator.REVERSE);editMotion.start();}}
    private static int direction;
    private static long lastInput;
    private static boolean fast;
    FocusCard(Context c){super(c);staticShellFocus=!(c instanceof NativeUiActivity);setCameraDistance(Ui.px(c,4500));}
    static void navigation(int key){
        long now=SystemClock.uptimeMillis();fast=now-lastInput<120;lastInput=now;direction=key;
    }
    void focused(boolean focus){
        target=focus?1:0;
        if(!isAttachedToWindow()){progress=target;velocity=0;focusMotion.snap(target);apply();return;}
        if(Motion.level()!=Motion.FULL){stop();progress=target;velocity=tiltX=tiltY=0;focusMotion.snap(target);pitch.snap(0);yaw.snap(0);apply();return;}
        if(focus){
            tiltY=direction==22?-2.1f:direction==21?2.1f:0;
            tiltX=direction==20?1.3f:direction==19?-1.3f:0;
        }
        focusMotion.response=fast?1.22f:1;focusMotion.to(target);if(focus){pitch.velocity+=tiltX*14;yaw.velocity+=tiltY*14;}pitch.to(0);yaw.to(0);
    }
    void lean(float x,float y){if(Motion.level()!=Motion.FULL)return;pitch.to(Math.max(-1,Math.min(1,y))*1.5f);yaw.to(-Math.max(-1,Math.min(1,x))*2.2f);}
    private void apply(){
        float p=Math.max(0,Math.min(1.04f,progress)),scale=Motion.level()==Motion.FULL||staticShellFocus?1+(focusScale-1)*p:1;
        setScaleX(scale);setScaleY(scale);setTranslationZ(Ui.px(getContext(),15)*p);
        setRotationX(tiltX);setRotationY(tiltY);
        if(foreground!=null){foreground.setScaleX(1+.025f*p);foreground.setScaleY(1+.025f*p);foreground.setTranslationX(-tiltY*Ui.unit(getContext())*1.2f);foreground.setTranslationY(tiltX*Ui.unit(getContext()));}
        if(illumination!=null)illumination.setAlpha(.35f*p);
    }
    void stop(){focusMotion.stop();pitch.stop();yaw.stop();}
    @Override protected void onAttachedToWindow(){super.onAttachedToWindow();if(hasFocus()){target=progress=1;focusMotion.snap(1);apply();}}
    @Override public void onWindowFocusChanged(boolean focused){super.onWindowFocusChanged(focused);if(focused&&hasFocus())focused(true);}
    @Override protected void onDetachedFromWindow(){editing(false);stop();super.onDetachedFromWindow();}
}
