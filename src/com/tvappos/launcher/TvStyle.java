package com.tvappos.launcher;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import java.lang.ref.WeakReference;

/** Common TV typography, classic materials and interruptible focus treatment. */
final class TvStyle {
    static final int BACKGROUND=0xFF111214, SURFACE=0xD92A2C30, SECONDARY=0xFFB8BABE;
    private static final java.util.Map<View,Focus> focusMotions=java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    static GradientDrawable rounded(Context c,int color,float radius){
        GradientDrawable d=new GradientDrawable();d.setColor(Profiles.homePrefs(c).getBoolean("reduce_transparency",false)&&color!=0?color|0xFF000000:color);d.setCornerRadius(Ui.px(c,radius));return d;
    }
    static GradientDrawable backdrop(Context c){
        GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xFF292A2D,0xFF1B1C1F,0xFF111214});d.setGradientType(GradientDrawable.RADIAL_GRADIENT);d.setGradientCenter(.30f,.04f);d.setGradientRadius(Ui.px(c,800));return d;
    }
    static GradientDrawable material(Context c,int color,float radius){
        GradientDrawable d=rounded(c,color,radius);d.setStroke(Math.max(1,Ui.px(c,.45f)),0x16FFFFFF);return d;
    }
    static TextView text(Context c,String label,float size,String weight){
        TextView t=new TextView(c);t.setText(Texts.get(c,label));t.setTextColor(Color.WHITE);t.setTypeface(Ui.font(c,weight));Ui.textSize(t,size);t.setIncludeFontPadding(false);return t;
    }
    /** Each focusable view owns one retargetable spring and releases it with its window. */
    static final class Focus {
        final WeakReference<View> target;final MotionValue movement;final float amount;
        Focus(View v,float scale){target=new WeakReference<>(v);amount=scale;movement=new MotionValue(0,p->{View item=target.get();if(item==null)return;float s=1+(amount-1)*Math.max(0,Math.min(1.04f,p));item.setScaleX(s);item.setScaleY(s);item.setTranslationZ(Ui.px(item.getContext(),8)*p);});
            v.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){public void onViewAttachedToWindow(View item){}public void onViewDetachedFromWindow(View item){movement.stop();}});
        }
        void set(boolean on){View v=target.get();if(v==null)return;if(Motion.level()!=Motion.FULL){movement.snap(0);return;}movement.to(on?1:0);}
    }
    static void focusMotion(View view,boolean focused,float scale){Focus movement; synchronized(focusMotions){movement=focusMotions.get(view);if(movement==null){movement=new Focus(view,scale);focusMotions.put(view,movement);}}movement.set(focused);}
    static TextView button(Context c,String label,Runnable action){
        TextView t=text(c,label,17,"medium");t.setGravity(Gravity.CENTER);t.setPadding(Ui.px(c,22),Ui.px(c,10),Ui.px(c,22),Ui.px(c,10));t.setFocusable(true);t.setClickable(true);t.setId(View.generateViewId());
        t.setBackground(material(c,0x343E4147,26));Focus focus=new Focus(t,1.035f);
        t.setOnFocusChangeListener((v,on)->{t.setBackground(on?rounded(c,0xFFF7F7F8,26):material(c,t.isActivated()?0x66FFFFFF:0x343E4147,26));t.setTextColor(on?0xFF191A1D:Color.WHITE);focus.set(on);});
        t.setOnClickListener(v->action.run());Clicks.quiet(t);return t;
    }
    /** Consistent 5:3 rounded app tile for folder previews and compact app lists. */
    static FrameLayout iconTile(Context c,android.graphics.drawable.Drawable art,float widthUnits,float heightUnits){
        FrameLayout tile=frame(c);tile.setBackground(rounded(c,0xFF25272B,Math.min(widthUnits,heightUnits)*.14f));tile.setClipToOutline(true);
        ImageView image=new ImageView(c);image.setScaleType(artworkScale(art));image.setImageDrawable(art);tile.addView(image,new android.widget.FrameLayout.LayoutParams(-1,-1));return tile;
    }
    static ImageView.ScaleType artworkScale(android.graphics.drawable.Drawable art){
        return art!=null&&art.getIntrinsicWidth()>0&&art.getIntrinsicHeight()>0
                &&art.getIntrinsicWidth()/(float)art.getIntrinsicHeight()>=1.3f
                ?ImageView.ScaleType.CENTER_CROP:ImageView.ScaleType.FIT_CENTER;
    }
    static void selected(TextView button,boolean selected){button.setActivated(selected);if(!button.hasFocus())button.setBackground(material(button.getContext(),selected?0x66FFFFFF:0x343E4147,26));}
    static final class Row extends android.widget.LinearLayout {
        final TextView label,value,chevron;final android.graphics.Paint divider=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);Runnable focused;
        Row(Context c,String title,String detail,Runnable action){super(c);setWillNotDraw(false);setGravity(Gravity.CENTER_VERTICAL);setPadding(Ui.px(c,19),0,Ui.px(c,18),0);setFocusable(true);setClickable(true);setTag(title);setBackground(rounded(c,0x66525558,18));divider.setColor(0x2AFFFFFF);divider.setStrokeWidth(Math.max(1,Ui.px(c,.5f)));
            label=text(c,title,18,"medium");label.setMaxLines(2);addView(label,new LayoutParams(0,-2,1));value=text(c,detail,16,"regular");value.setSingleLine(true);value.setMaxWidth(Ui.px(c,185));value.setEllipsize(android.text.TextUtils.TruncateAt.END);value.setTextColor(SECONDARY);addView(value);chevron=text(c,"›",26,"regular");chevron.setPadding(Ui.px(c,13),0,0,0);chevron.setTextColor(0xFFA5A7AB);addView(chevron);Focus motion=new Focus(this,1.02f);
            setOnFocusChangeListener((v,on)->{setBackground(rounded(c,on?0xFFF7F7F8:0x66525558,18));label.setTextColor(on?0xFF1B1C1E:Color.WHITE);value.setTextColor(on?0xFF77797D:SECONDARY);chevron.setTextColor(on?0xFF929498:0xFFA5A7AB);motion.set(on);invalidate();if(on&&focused!=null)focused.run();});setOnClickListener(v->action.run());
        }
        protected void onDraw(android.graphics.Canvas canvas){super.onDraw(canvas);}
    }
    static void enter(View v,boolean forward){if(Motion.level()==Motion.OFF)return;v.setAlpha(0);v.setTranslationX(Motion.dist(Ui.px(v.getContext(),forward?24:-24)));v.animate().alpha(1).translationX(0).setDuration(Motion.d(ShellMotion.PAGE_ENTER_MS)).setInterpolator(Motion.SETTLE).start();}
    static Frame scene(android.app.Activity a){
        Frame frame=frame(a);frame.setBackground(backdrop(a));return frame;
    }
    static Frame frame(Context c){return new Frame(c);}
    static void showCanvas(android.app.Activity a,View canvas){Frame stage=frame(a);stage.setBackgroundColor(BACKGROUND);android.widget.FrameLayout.LayoutParams bounds=new android.widget.FrameLayout.LayoutParams(Ui.px(a,960),Ui.px(a,540),Gravity.CENTER);stage.addView(canvas,bounds);a.setContentView(stage);}
    static final class Frame extends android.widget.FrameLayout {Frame(Context c){super(c);setClipChildren(false);setClipToPadding(false);}}
}
