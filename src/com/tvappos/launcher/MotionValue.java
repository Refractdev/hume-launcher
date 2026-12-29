package com.tvappos.launcher;

import android.view.Choreographer;
import java.util.ArrayList;

/** Shared frame clock. A retarget keeps both position and velocity; no restart from zero. */
final class MotionValue {
    interface Update { void value(float value); }
    private static final ArrayList<MotionValue> active=new ArrayList<>();
    private static long last;
    private static final Choreographer.FrameCallback FRAME=MotionValue::frame;
    final Update update;
    float value,velocity,target,response=1;
    boolean running;
    MotionValue(float initial,Update update){value=target=initial;this.update=update;}
    void to(float next){
        target=next;
        if(Motion.level()==Motion.OFF){snap(next);return;}
        if(!running){running=true;active.add(this);if(active.size()==1){last=0;Choreographer.getInstance().postFrameCallback(FRAME);}}
    }
    void snap(float next){stop();value=target=next;velocity=0;update.value(value);}
    void stop(){if(running){running=false;active.remove(this);}if(active.isEmpty()){Choreographer.getInstance().removeFrameCallback(FRAME);last=0;}}
    private static void frame(long time){
        float dt=last==0?1f/60:Math.min(.048f,(time-last)/1_000_000_000f);last=time;
        for(int i=active.size()-1;i>=0;i--){
            MotionValue m=active.get(i);float k=Motion.level()==Motion.REDUCED?ShellMotion.SPRING_REDUCED:ShellMotion.SPRING_FULL;
            float damping=Motion.level()==Motion.REDUCED?ShellMotion.DAMPING_REDUCED:ShellMotion.DAMPING_FULL;k*=m.response*m.response;damping*=m.response;
            int steps=Math.max(1,(int)Math.ceil(dt/.008));float step=dt/steps;
            for(int j=0;j<steps;j++){m.velocity+=(-k*(m.value-m.target)-damping*m.velocity)*step;m.value+=m.velocity*step;}
            boolean done=Motion.level()==Motion.OFF||(Math.abs(m.value-m.target)<.001f&&Math.abs(m.velocity)<.01f);
            if(done){m.value=m.target;m.velocity=0;m.running=false;active.remove(i);}
            m.update.value(m.value);
        }
        if(!active.isEmpty())Choreographer.getInstance().postFrameCallback(FRAME);else last=0;
    }
}
