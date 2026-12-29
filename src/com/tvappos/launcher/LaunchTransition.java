package com.tvappos.launcher;

import android.animation.ValueAnimator;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.View;

/** Expands the selected card into the app hand-off; artwork keeps its aspect ratio. */
final class LaunchTransition {
    final MainActivity a;
    ValueAnimator animator;
    View overlay;
    LaunchTransition(MainActivity a){this.a=a;}
    void start(View origin,MainActivity.AppEntry entry,Runnable launch){
        cancel();if(origin==null||!origin.isAttachedToWindow()||Motion.level()!=Motion.FULL){launch.run();return;}
        int[] point=new int[2],root=new int[2];origin.getLocationInWindow(point);a.root.getLocationInWindow(root);
        RectF start=new RectF(point[0]-root[0],point[1]-root[1],point[0]-root[0]+origin.getWidth()*origin.getScaleX(),point[1]-root[1]+origin.getHeight()*origin.getScaleY());
        Bitmap captured=Bitmap.createBitmap(Math.max(1,origin.getWidth()),Math.max(1,origin.getHeight()),Bitmap.Config.ARGB_8888);origin.draw(new Canvas(captured));Drawable icon=new android.graphics.drawable.BitmapDrawable(a.getResources(),captured);Drawable.ConstantState state=icon==null?null:icon.getConstantState();if(state!=null)icon=state.newDrawable(a.getResources()).mutate();final Drawable art=icon;
        View drawing=new View(a){final Paint paint=new Paint(3);final RectF box=new RectF();final Rect bounds=new Rect();float progress;
            protected void onDraw(Canvas c){float p=(Float)getTag();float left=start.left*(1-p),top=start.top*(1-p),right=start.right+(a.screenW-start.right)*p,bottom=start.bottom+(a.screenH-start.bottom)*p;box.set(left,top,right,bottom);float radius=a.dp(13)*(1-p);paint.setColor(0xFF24262C);paint.setAlpha(255);c.drawRoundRect(box,radius,radius,paint);
                if(art!=null){float ratio=art.getIntrinsicWidth()>0&&art.getIntrinsicHeight()>0?art.getIntrinsicWidth()/(float)art.getIntrinsicHeight():5f/3;float w=Math.min(box.width(),box.height()*ratio),h=w/ratio;art.copyBounds(bounds);art.setBounds(Math.round(box.centerX()-w/2),Math.round(box.centerY()-h/2),Math.round(box.centerX()+w/2),Math.round(box.centerY()+h/2));art.setAlpha(Math.round(255*(1-p)));art.draw(c);art.setAlpha(255);art.setBounds(bounds);}}
        };
        drawing.setTag(0f);overlay=drawing;a.root.addView(drawing,a.match());animator=ValueAnimator.ofFloat(0,1);animator.setInterpolator(Motion.SETTLE);animator.setDuration(Motion.d(ShellMotion.LAUNCH_MS));animator.addUpdateListener(v->{drawing.setTag(v.getAnimatedValue());drawing.invalidate();});animator.addListener(new android.animation.AnimatorListenerAdapter(){boolean cancelled;public void onAnimationCancel(android.animation.Animator animation){cancelled=true;}public void onAnimationEnd(android.animation.Animator animation){if(!cancelled){launch.run();cancel();}}});animator.start();
    }
    void cancel(){if(animator!=null){ValueAnimator old=animator;animator=null;old.cancel();}if(overlay!=null){a.root.removeView(overlay);overlay=null;}}
}
