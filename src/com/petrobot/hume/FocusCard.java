package com.petrobot.hume;

import android.content.Context;
import android.os.SystemClock;
import android.view.Choreographer;
import android.view.View;
import android.widget.FrameLayout;

/** Retargetable damped focus spring. There is no idle animation or per-frame allocation. */
final class FocusCard extends FrameLayout implements Choreographer.FrameCallback {
    View foreground, illumination;
    private float progress, velocity, target, tiltX, tiltY;
    private long lastFrame;
    private boolean scheduled;
    private static int direction;
    private static long lastInput;
    private static boolean fast;
    FocusCard(Context c){super(c);setCameraDistance(Ui.px(c,4500));}
    static void navigation(int key){
        long now=SystemClock.uptimeMillis();fast=now-lastInput<120;lastInput=now;direction=key;
    }
    void focused(boolean focus){
        target=focus?1:0;
        if(!isAttachedToWindow()){progress=target;velocity=0;apply();return;}
        if(Motion.level()!=Motion.FULL){stop();progress=target;velocity=tiltX=tiltY=0;apply();return;}
        if(focus){
            tiltY=direction==22?-2.1f:direction==21?2.1f:0;
            tiltX=direction==20?1.3f:direction==19?-1.3f:0;
        }
        if(!scheduled){scheduled=true;lastFrame=0;Choreographer.getInstance().postFrameCallback(this);}
    }
    public void doFrame(long now){
        if(!isAttachedToWindow()){stop();return;}
        float dt=lastFrame==0?1f/60f:Math.min(.032f,(now-lastFrame)/1_000_000_000f);lastFrame=now;
        float stiffness=fast?620:380,damping=fast?48:36;
        velocity+=(-stiffness*(progress-target)-damping*velocity)*dt;
        progress+=velocity*dt;tiltX*=Math.exp(-dt*15);tiltY*=Math.exp(-dt*15);apply();
        if(Math.abs(progress-target)<.001f&&Math.abs(velocity)<.015f&&Math.abs(tiltX)+Math.abs(tiltY)<.02f){
            progress=target;velocity=tiltX=tiltY=0;apply();scheduled=false;lastFrame=0;
        }else Choreographer.getInstance().postFrameCallback(this);
    }
    private void apply(){
        float p=Math.max(0,Math.min(1.04f,progress)),scale=1+.15f*p;
        setScaleX(scale);setScaleY(scale);setTranslationZ(Ui.px(getContext(),15)*p);
        setRotationX(tiltX);setRotationY(tiltY);
        if(foreground!=null){foreground.setScaleX(1+.025f*p);foreground.setScaleY(1+.025f*p);foreground.setTranslationX(-tiltY*Ui.unit(getContext())*1.2f);foreground.setTranslationY(tiltX*Ui.unit(getContext()));}
        if(illumination!=null)illumination.setAlpha(.35f*p);
    }
    void stop(){Choreographer.getInstance().removeFrameCallback(this);scheduled=false;lastFrame=0;}
    @Override protected void onAttachedToWindow(){super.onAttachedToWindow();if(hasFocus()){target=progress=1;apply();}}
    @Override public void onWindowFocusChanged(boolean focused){super.onWindowFocusChanged(focused);if(focused&&hasFocus())focused(true);}
    @Override protected void onDetachedFromWindow(){stop();super.onDetachedFromWindow();}
}
