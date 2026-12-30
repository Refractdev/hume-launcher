package com.tvappos.launcher;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** tvappOS surfaces. Applied explicitly so the local app screens keep their existing theme. */
final class ShellStyle {
    static final int BACKGROUND = 0xFF191A20;
    static final int SURFACE = 0xFF303139;
    static final int ACCENT = 0xFFF4F4F6;
    static final int INK = 0xFF202024;
    static final int SECONDARY = 0xFFBDBDC4;

    private ShellStyle() { }

    static GradientDrawable background() {
        return new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF282A32, BACKGROUND, 0xFF15161A});
    }

    static GradientDrawable panel(Context context, int color, float radius) {
        GradientDrawable shape = TvStyle.rounded(context, color, radius);
        shape.setStroke(Math.max(1, Ui.px(context, 0.7f)), 0x26FFFFFF);
        return shape;
    }

    static StateListDrawable control(Context context, float radius) {
        StateListDrawable drawable = new StateListDrawable();
        drawable.addState(new int[]{android.R.attr.state_pressed}, panel(context, 0xFFD4D4D9, radius));
        drawable.addState(new int[]{android.R.attr.state_focused}, panel(context, ACCENT, radius));
        drawable.addState(new int[]{android.R.attr.state_activated}, panel(context, 0xFF51525A, radius));
        drawable.addState(new int[]{}, panel(context, SURFACE, radius));
        return drawable;
    }

    static ColorStateList controlText() {
        return new ColorStateList(new int[][]{
                {android.R.attr.state_pressed}, {android.R.attr.state_focused}, {}
        }, new int[]{INK, INK, 0xFFF4F8FA});
    }

    static TextView button(Context context, String text, Runnable action) {
        TextView button = TvStyle.button(context, text, action);
        button.setBackground(control(context, 10));
        button.setTextColor(controlText());
        TvStyle.Focus motion = new TvStyle.Focus(button, ShellMotion.BUTTON_FOCUS_SCALE);
        button.setOnFocusChangeListener((view, focused) -> motion.set(focused));
        return button;
    }

    static final class PreferenceRow extends LinearLayout {
        final TextView value;
        final TvStyle.Focus focusMotion;

        PreferenceRow(Context context, String title, String detail, boolean navigable) {
            super(context);
            setTag(title);
            setFocusable(true);
            setClickable(true);
            setGravity(Gravity.CENTER_VERTICAL);
            setClipChildren(false);
            focusMotion=new TvStyle.Focus(this,ShellMotion.BUTTON_FOCUS_SCALE);
            super.setOnFocusChangeListener((view,on)->focusMotion.set(on));
            setPadding(Ui.px(context,20),0,Ui.px(context,18),0);
            setElevation(Ui.px(context,2));
            setClipToOutline(true);
            StateListDrawable rowState=new StateListDrawable();
            rowState.addState(new int[]{android.R.attr.state_pressed},preferenceSurface(context,0xFFD8D9DC));
            rowState.addState(new int[]{android.R.attr.state_focused},preferenceSurface(context,0xFFF1F1F3));
            rowState.addState(new int[]{android.R.attr.state_activated},preferenceSurface(context,0x78363A40));
            rowState.addState(new int[]{},preferenceSurface(context,0x70363A40));
            setBackground(rowState);

            TextView label=TvStyle.text(context,title,17,"medium");
            label.setMaxLines(2);
            label.setDuplicateParentStateEnabled(true);
            label.setTextColor(controlText());
            addView(label,new LayoutParams(0,-2,1));

            value=TvStyle.text(context,detail,15,"regular");
            value.setDuplicateParentStateEnabled(true);
            value.setTextColor(new ColorStateList(new int[][]{
                    {android.R.attr.state_focused},{android.R.attr.state_pressed},{}
            },new int[]{0xFF6D6F73,0xFF6D6F73,0xFFD2D3D6}));
            value.setSingleLine(true);
            value.setMaxWidth(Ui.px(context,145));
            value.setEllipsize(TextUtils.TruncateAt.END);
            addView(value,new LayoutParams(-2,-2));

            if (navigable) {
                Chevron chevron=new Chevron(context,this);
                LayoutParams cp=new LayoutParams(Ui.px(context,14),Ui.px(context,18));
                cp.leftMargin=Ui.px(context,10);
                addView(chevron,cp);
            }
        }

        private static GradientDrawable preferenceSurface(Context context,int color){
            GradientDrawable shape=TvStyle.rounded(context,color,10);
            if((color>>>24)<0xD0)shape.setStroke(Math.max(1,Ui.px(context,.55f)),0x15FFFFFF);
            return shape;
        }

        void setFocusObserver(android.view.View.OnFocusChangeListener observer){
            super.setOnFocusChangeListener((view,on)->{focusMotion.set(on);setElevation(Ui.px(getContext(),on?13:2));if(observer!=null)observer.onFocusChange(view,on);});
        }

        private static final class Chevron extends View {
            final PreferenceRow owner;final android.graphics.Paint paint=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            Chevron(Context context,PreferenceRow owner){super(context);this.owner=owner;setDuplicateParentStateEnabled(true);}
            @Override protected void onDraw(android.graphics.Canvas canvas){super.onDraw(canvas);float x=getWidth()*.28f,y=getHeight()*.17f;paint.setStyle(android.graphics.Paint.Style.STROKE);paint.setStrokeWidth(Math.max(1,Ui.px(getContext(),1.45f)));paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);paint.setStrokeJoin(android.graphics.Paint.Join.ROUND);paint.setColor(owner.hasFocus()?0xFF85878B:0xFFAEB0B4);android.graphics.Path path=new android.graphics.Path();path.moveTo(x,y);path.lineTo(getWidth()*.72f,getHeight()*.5f);path.lineTo(x,getHeight()*.83f);canvas.drawPath(path,paint);}
        }
    }
}
