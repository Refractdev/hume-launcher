package com.petrobot.hume;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import java.util.*;

/** TV remote friendly visibility editor, shared by setup and Settings. */
public class AppVisibilityActivity extends Activity {
    boolean alive=true;
    int u(float n){return Ui.px(this,n);}
    TextView text(String s,int size){TextView t=new TextView(this);t.setText(s);Ui.textSize(t,size);t.setTypeface(Ui.font(this,"medium"));t.setTextColor(Color.WHITE);return t;}
    @Override public void onCreate(Bundle state){
        super.onCreate(state);Clicks.init(this);Motion.init(this);
        LinearLayout page=new LinearLayout(this);page.setOrientation(1);page.setPadding(u(90),u(38),u(90),u(24));page.setBackgroundColor(0xFF141821);
        page.addView(text("Apps on Your Home Screen",32));
        TextView help=text("Choose the apps you want to see. You can change this any time in Settings.",15);help.setTextColor(0xFFB5BCC8);help.setPadding(0,u(12),0,u(24));page.addView(help);
        ScrollView scroll=new ScrollView(this);scroll.setVerticalScrollBarEnabled(false);scroll.setClipChildren(false);scroll.setClipToPadding(false);scroll.setPadding(u(10),u(8),u(10),u(12));
        LinearLayout list=new LinearLayout(this);list.setOrientation(1);scroll.addView(list);page.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        TextView done=text("Done",18);done.setGravity(Gravity.CENTER);done.setPadding(u(24),u(10),u(24),u(10));done.setFocusable(true);done.setOnFocusChangeListener((v,f)->style(done,f));style(done,false);done.setOnClickListener(v->finish());page.addView(done,new LinearLayout.LayoutParams(-1,u(46)));
        setContentView(page);done.requestFocus();Clicks.quiet(page);
        new Thread(()->{List<HomeCatalog.Entry> entries=HomeCatalog.entries(this);runOnUiThread(()->{if(!alive)return;Set<String> hidden=HomeCatalog.hidden(this);for(HomeCatalog.Entry entry:entries){
            TextView row=text((hidden.contains(entry.key)?"○   ":"✓   ")+entry.name,18);row.setPadding(u(22),0,u(22),0);row.setGravity(Gravity.CENTER_VERTICAL);row.setFocusable(true);row.setClickable(true);style(row,false);
            String pkg=entry.key.contains("/")?entry.key.substring(0,entry.key.indexOf('/')):"";
            android.graphics.drawable.Drawable icon=entry.key.startsWith("native:")?IconPack.artwork(this,entry.key.substring(7),u(70)):
                    entry.key.equals(MainActivity.SETTINGS_KEY)?IconPack.artwork(this,"settings",u(70)):IconPack.load(this,pkg,entry.name,u(70));
            if(icon!=null){icon.setBounds(0,0,u(61),u(37));row.setCompoundDrawables(icon,null,null,null);row.setCompoundDrawablePadding(u(18));}
            row.setContentDescription(entry.name+(hidden.contains(entry.key)?", hidden":", shown"));
            row.setOnFocusChangeListener((v,f)->{style(row,f);row.animate().cancel();row.animate().scaleX(f?1.025f:1f).scaleY(f?1.025f:1f).setDuration(Motion.d(160)).setInterpolator(Motion.SETTLE).start();});
            row.setOnClickListener(v->{boolean hide=!HomeCatalog.hidden(this).contains(entry.key);HomeCatalog.hidden(this,entry.key,hide);row.setText((hide?"○   ":"✓   ")+entry.name);row.setContentDescription(entry.name+(hide?", hidden":", shown"));});
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,u(49));lp.bottomMargin=u(7);list.addView(row,lp);
        }if(list.getChildCount()>0)list.getChildAt(0).requestFocus();Clicks.quiet(list);});},"home-apps").start();
    }
    void style(TextView row,boolean focus){GradientDrawable d=new GradientDrawable();d.setCornerRadius(u(11));d.setColor(focus?Color.WHITE:0xFF282E3A);row.setBackground(d);row.setTextColor(focus?0xFF111318:Color.WHITE);}
    @Override protected void onDestroy(){alive=false;super.onDestroy();}
    @Override public boolean dispatchKeyEvent(KeyEvent e){MainActivity.navSound(this,e);return super.dispatchKeyEvent(e)||Clicks.moveFocus(getWindow(),e);}
}
