package com.tvappos.launcher;

import android.app.*;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import java.util.function.Consumer;

/** Launcher-owned modal. Only the input method and security prompts belong to Android. */
final class TvDialog {
    static final class SurfaceDialog extends Dialog {SurfaceDialog(Activity a){super(a);}public boolean dispatchKeyEvent(KeyEvent event){MainActivity.navSound(getContext(),event);return super.dispatchKeyEvent(event);}}
    static final class Builder {
        final Activity activity;String title="",message="",positive="Done",negative="",neutral="";android.content.DialogInterface.OnClickListener yes,no,other;
        Builder(Activity activity){this.activity=activity;}Builder setTitle(CharSequence text){title=text.toString();return this;}Builder setMessage(CharSequence text){message=text.toString();return this;}
        Builder setPositiveButton(CharSequence text,android.content.DialogInterface.OnClickListener action){positive=text.toString();yes=action;return this;}Builder setNegativeButton(CharSequence text,android.content.DialogInterface.OnClickListener action){negative=text.toString();no=action;return this;}Builder setNeutralButton(CharSequence text,android.content.DialogInterface.OnClickListener action){neutral=text.toString();other=action;return this;}
        Dialog show(){SurfaceDialog dialog=new SurfaceDialog(activity);LinearLayout p=content(activity,dialog,title,"");TextView note=TvStyle.text(activity,message,17,"regular");note.setGravity(Gravity.CENTER);note.setTextColor(TvStyle.SECONDARY);note.setLineSpacing(0,1.15f);note.setPadding(0,0,0,Ui.px(activity,20));ScrollView scroll=new ScrollView(activity);scroll.setVerticalScrollBarEnabled(false);scroll.addView(note);p.addView(scroll,new LinearLayout.LayoutParams(-1,message.length()>250?Ui.px(activity,180):-2));TextView first=action(activity,p,positive,()->{dialog.dismiss();if(yes!=null)yes.onClick(dialog,android.content.DialogInterface.BUTTON_POSITIVE);});if(!neutral.isEmpty())action(activity,p,neutral,()->{dialog.dismiss();if(other!=null)other.onClick(dialog,android.content.DialogInterface.BUTTON_NEUTRAL);});if(!negative.isEmpty())first=action(activity,p,negative,()->{dialog.dismiss();if(no!=null)no.onClick(dialog,android.content.DialogInterface.BUTTON_NEGATIVE);});TvDialog.show(activity,dialog,p);first.requestFocus();return dialog;}
    }
    static LinearLayout content(Activity a,Dialog d,String title,String note){
        LinearLayout p=new LinearLayout(a);p.setOrientation(1);p.setPadding(Ui.px(a,30),Ui.px(a,28),Ui.px(a,30),Ui.px(a,25));p.setClipChildren(false);
        p.setBackground(a instanceof NativeUiActivity?TvStyle.material(a,0xDE202225,22):TvStyle.material(a,0xD62A2C31,25));TextView heading=TvStyle.text(a,title,28,"semibold");heading.setGravity(Gravity.CENTER);heading.setPadding(0,0,0,Ui.px(a,18));p.addView(heading);
        if(!note.isEmpty()){TextView sub=TvStyle.text(a,note,17,"regular");sub.setGravity(Gravity.CENTER);sub.setTextColor(TvStyle.SECONDARY);sub.setLineSpacing(0,1.15f);sub.setPadding(0,0,0,Ui.px(a,22));p.addView(sub);}
        return p;
    }
    static void show(Activity a,Dialog d,LinearLayout p){show(a,d,p,475);}
    static void show(Activity a,Dialog d,LinearLayout p,int width){
        View previous=a.getCurrentFocus();d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        // Preserve the existing placeholder dialog presentation. Shell dialogs retain the
        // underlying screen instead of replacing it with an opaque generic background.
        FrameLayout scene=a instanceof NativeUiActivity?TvStyle.scene(a):TvStyle.frame(a);
        if(!(a instanceof NativeUiActivity))scene.setBackgroundColor(Profiles.homePrefs(a).getBoolean("reduce_transparency",false)?0xFF191B20:0xA6101318);
        FrameLayout.LayoutParams cp=new FrameLayout.LayoutParams(Ui.px(a,width),-2,Gravity.CENTER);scene.addView(p,cp);d.setContentView(scene);Window w=d.getWindow();if(w!=null){w.setBackgroundDrawableResource(android.R.color.transparent);w.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);w.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);w.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);}d.setOnDismissListener(x->{if(previous!=null&&previous.isAttachedToWindow())previous.requestFocus();});d.show();if(w!=null)w.setLayout(-1,-1);scene.setAlpha(0);scene.animate().alpha(1).setDuration(Motion.d(ShellMotion.OVERLAY_ENTER_MS)).setInterpolator(Motion.SETTLE).start();Clicks.quiet(p);
    }
    static TextView action(Activity a,LinearLayout p,String label,Runnable action){TextView b=a instanceof NativeUiActivity?TvStyle.button(a,label,action):ShellStyle.button(a,label,action);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,Ui.px(a,44));lp.topMargin=Ui.px(a,8);p.addView(b,lp);return b;}
    static void choose(Activity a,String title,String[] choices,java.util.function.IntConsumer result){
        Dialog d=new SurfaceDialog(a);LinearLayout p=content(a,d,title,"");ScrollView scroll=new ScrollView(a);scroll.setClipChildren(true);scroll.setClipToPadding(true);scroll.setFillViewport(false);scroll.setVerticalScrollBarEnabled(false);LinearLayout list=new LinearLayout(a);list.setOrientation(1);list.setClipChildren(true);scroll.addView(list);p.addView(scroll,new LinearLayout.LayoutParams(-1,Math.min(Ui.px(a,300),Ui.px(a,choices.length*52))));
        for(int i=0;i<choices.length;i++){final int index=i;action(a,list,choices[i],()->{d.dismiss();result.accept(index);});}action(a,p,"Cancel",d::dismiss);show(a,d,p);if(list.getChildCount()>0)list.getChildAt(0).requestFocus();
    }
    static void confirm(Activity a,String title,String note,String positive,Runnable result){Dialog d=new SurfaceDialog(a);LinearLayout p=content(a,d,title,note);TextView yes=action(a,p,positive,()->{d.dismiss();result.run();});TextView cancel=null;if(!positive.equals("Done"))cancel=action(a,p,"Cancel",d::dismiss);show(a,d,p);if(cancel!=null)cancel.requestFocus();else yes.requestFocus();}
    private static TextView dialogButton(Activity a,String label,Runnable action){
        return a instanceof NativeUiActivity?TvStyle.button(a,label,action):ShellStyle.button(a,label,action);
    }
    static void name(Activity a,String title,String current,Consumer<String> result){
        Dialog d=new SurfaceDialog(a);LinearLayout p=new LinearLayout(a);p.setOrientation(1);p.setGravity(Gravity.CENTER_HORIZONTAL);p.setClipChildren(false);p.setPadding(Ui.px(a,15),Ui.px(a,19),Ui.px(a,15),Ui.px(a,18));
        TextView heading=TvStyle.text(a,title,30,"semibold");heading.setGravity(Gravity.CENTER);p.addView(heading);StringBuilder buffer=new StringBuilder(current);TextView field=TvStyle.text(a,current.isEmpty()?" ":current,27,"regular");field.setGravity(Gravity.CENTER);field.setSingleLine(true);field.setEllipsize(android.text.TextUtils.TruncateAt.START);LinearLayout.LayoutParams fp=new LinearLayout.LayoutParams(-1,Ui.px(a,62));fp.topMargin=Ui.px(a,22);fp.bottomMargin=Ui.px(a,14);p.addView(field,fp);
        HorizontalScrollView scroll=new HorizontalScrollView(a);scroll.setHorizontalScrollBarEnabled(false);scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);scroll.setClipChildren(false);scroll.setClipToPadding(false);scroll.setPadding(Ui.px(a,12),Ui.px(a,8),Ui.px(a,12),Ui.px(a,8));LinearLayout keys=new LinearLayout(a);keys.setClipChildren(false);scroll.addView(keys);p.addView(scroll,new LinearLayout.LayoutParams(-1,Ui.px(a,62)));
        final int[] mode={0};final boolean[] uppercase={false};final Runnable[] rebuild=new Runnable[1];Runnable update=()->{field.setText(buffer.length()==0?" ":buffer.toString());field.setContentDescription(Texts.get(a,title)+": "+buffer);};
        java.util.function.BiConsumer<String,Runnable> key=(label,action)->{TextView b=a instanceof NativeUiActivity?TvStyle.button(a,label,action):ShellStyle.button(a,label,action);b.setPadding(0,0,0,0);Ui.textSize(b,label.length()>1?14:23);b.setContentDescription(Texts.get(a,label.equals("⇧")?"Uppercase":label));LinearLayout.LayoutParams kp=new LinearLayout.LayoutParams(Ui.px(a,label.length()>1?52:30),Ui.px(a,43));kp.rightMargin=Ui.px(a,3);keys.addView(b,kp);};
        rebuild[0]=()->{keys.removeAllViews();String alphabet=mode[0]==1?"1234567890.-'&:!?":mode[0]==2?"áàâãçéêíóôõúü":"abcdefghijklmnopqrstuvwxyz";if(uppercase[0])alphabet=alphabet.toUpperCase(java.util.Locale.ROOT);for(char letter:alphabet.toCharArray()){String value=String.valueOf(letter);key.accept(value,()->{buffer.append(value);update.run();});}key.accept("⇧",()->{uppercase[0]=!uppercase[0];rebuild[0].run();keys.getChildAt(0).requestFocus();});key.accept("Space",()->{if(buffer.length()>0&&buffer.charAt(buffer.length()-1)!=' '){buffer.append(' ');update.run();}});key.accept("Delete",()->{if(buffer.length()>0){buffer.setLength(buffer.offsetByCodePoints(buffer.length(),-1));update.run();}});key.accept(mode[0]==1?"abc":"123",()->{mode[0]=mode[0]==1?0:1;rebuild[0].run();keys.getChildAt(0).requestFocus();});key.accept(mode[0]==2?"abc":"áé",()->{mode[0]=mode[0]==2?0:2;rebuild[0].run();keys.getChildAt(0).requestFocus();});};rebuild[0].run();
        LinearLayout actions=new LinearLayout(a);actions.setGravity(Gravity.CENTER);actions.setClipChildren(false);TextView save=dialogButton(a,"Done",()->{String value=buffer.toString().trim();if(!value.isEmpty()){d.dismiss();result.accept(value);}});TextView cancel=dialogButton(a,"Cancel",d::dismiss);LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(Ui.px(a,175),Ui.px(a,44));ap.setMargins(Ui.px(a,8),Ui.px(a,16),Ui.px(a,8),0);actions.addView(save,ap);actions.addView(cancel,new LinearLayout.LayoutParams(ap));p.addView(actions);
        d.setOnKeyListener((dialog,code,event)->{if(event.getAction()!=KeyEvent.ACTION_DOWN)return false;if(code==KeyEvent.KEYCODE_DEL){if(buffer.length()>0){buffer.setLength(buffer.offsetByCodePoints(buffer.length(),-1));update.run();}return true;}if(code>=KeyEvent.KEYCODE_DPAD_UP&&code<=KeyEvent.KEYCODE_DPAD_CENTER)return false;int ch=event.getUnicodeChar();if(ch>0&&!Character.isISOControl(ch)){buffer.appendCodePoint(ch);update.run();return true;}return false;});show(a,d,p,870);keys.getChildAt(0).requestFocus();
    }
}
