package com.tvappos.launcher;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.text.TextUtils;
import android.view.Gravity;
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

        PreferenceRow(Context context, String title, String detail) {
            super(context);
            setTag(title);
            setFocusable(true);
            setClickable(true);
            setGravity(Gravity.CENTER_VERTICAL);
            setPadding(Ui.px(context,16),0,Ui.px(context,14),0);
            setBackground(control(context,20));

            TextView label=TvStyle.text(context,title,17,"medium");
            label.setMaxLines(2);
            label.setDuplicateParentStateEnabled(true);
            label.setTextColor(controlText());
            addView(label,new LayoutParams(0,-2,1));

            value=TvStyle.text(context,detail,15,"regular");
            value.setDuplicateParentStateEnabled(true);
            value.setTextColor(controlText());
            value.setSingleLine(true);
            value.setMaxWidth(Ui.px(context,145));
            value.setEllipsize(TextUtils.TruncateAt.END);
            addView(value,new LayoutParams(-2,-2));
        }
    }
}
