package com.tvappos.launcher;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import java.util.*;

/** The same TV preference rows in setup and Settings; stored visibility keys are unchanged. */
public class AppVisibilityActivity extends Activity {
    boolean alive=true;String focusKey="";final java.util.concurrent.ExecutorService icons=java.util.concurrent.Executors.newSingleThreadExecutor();
    int u(float n){return Ui.px(this,n);}
    public void onCreate(Bundle state){
        super.onCreate(state);Clicks.init(this);Motion.init(this);if(state!=null)focusKey=state.getString("focus","");
        FrameLayout page=TvStyle.frame(this);page.setBackground(TvStyle.backdrop(this));page.setClipChildren(true);
        TextView title=TvStyle.text(this,"Home Screen",37,"semibold");title.setGravity(Gravity.CENTER);FrameLayout.LayoutParams tp=new FrameLayout.LayoutParams(u(360),-2);tp.leftMargin=u(35);tp.topMargin=u(177);page.addView(title,tp);
        TextView help=TvStyle.text(this,"Choose the apps you want to see. Hidden apps stay installed.",17,"regular");help.setGravity(Gravity.CENTER);help.setTextColor(TvStyle.SECONDARY);help.setLineSpacing(0,1.15f);FrameLayout.LayoutParams hp=new FrameLayout.LayoutParams(u(300),-2);hp.leftMargin=u(65);hp.topMargin=u(245);page.addView(help,hp);
        LinearLayout content=new LinearLayout(this);content.setOrientation(1);content.setPadding(u(8),u(8),u(8),u(8));content.setClipChildren(true);content.setBackground(TvStyle.rounded(this,0x18202022,18));FrameLayout.LayoutParams cp=new FrameLayout.LayoutParams(u(500),-1,Gravity.RIGHT);cp.setMargins(0,u(48),u(40),u(35));page.addView(content,cp);
        ScrollView scroll=new ScrollView(this);scroll.setVerticalScrollBarEnabled(false);scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);scroll.setClipChildren(true);scroll.setClipToPadding(true);scroll.setPadding(u(8),u(8),u(8),u(8));LinearLayout list=new LinearLayout(this);list.setOrientation(1);list.setClipChildren(true);scroll.addView(list);content.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        TextView done=TvStyle.button(this,"Done",this::finish);LinearLayout.LayoutParams dp=new LinearLayout.LayoutParams(u(190),u(46));dp.gravity=Gravity.CENTER;dp.topMargin=u(12);content.addView(done,dp);TvStyle.showCanvas(this,page);done.requestFocus();Clicks.quiet(page);
        new Thread(()->{List<HomeCatalog.Entry> entries=HomeCatalog.entries(this);runOnUiThread(()->{if(!alive)return;Set<String> hidden=HomeCatalog.hidden(this);View restore=null;for(HomeCatalog.Entry entry:entries){
            final TvStyle.Row[] selected=new TvStyle.Row[1];TvStyle.Row row=new TvStyle.Row(this,entry.name,hidden.contains(entry.key)?"Hidden":"Shown",()->{boolean hide=!HomeCatalog.hidden(this).contains(entry.key);HomeCatalog.hidden(this,entry.key,hide);selected[0].value.setText(Texts.get(this,hide?"Hidden":"Shown"));selected[0].setContentDescription(entry.name+", "+Texts.get(this,hide?"Hidden":"Shown"));});selected[0]=row;row.chevron.setVisibility(View.GONE);row.focused=()->focusKey=entry.key;row.setTag(entry.key);row.setContentDescription(entry.name+", "+Texts.get(this,hidden.contains(entry.key)?"Hidden":"Shown"));
            String pkg=entry.key.contains("/")?entry.key.substring(0,entry.key.indexOf('/')):"";ImageView image=new ImageView(this);image.setScaleType(ImageView.ScaleType.FIT_XY);image.setBackground(TvStyle.rounded(this,0xFF27292D,4));image.setClipToOutline(true);LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(u(53),u(32));ip.rightMargin=u(16);row.addView(image,0,ip);icons.execute(()->{android.graphics.drawable.Drawable icon=entry.key.startsWith("native:")?IconPack.artwork(this,entry.key.substring(7),u(80)):entry.key.equals(MainActivity.SETTINGS_KEY)?IconPack.artwork(this,"settings",u(80)):IconPack.load(this,pkg,entry.name,u(80));if(icon==null&&!pkg.isEmpty())try{icon=getPackageManager().getApplicationIcon(pkg);}catch(Exception ignored){}final android.graphics.drawable.Drawable art=icon;runOnUiThread(()->{if(alive)image.setImageDrawable(art);});});
            LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,u(51));rp.bottomMargin=u(8);list.addView(row,rp);if(entry.key.equals(focusKey))restore=row;
        }if(restore!=null)restore.requestFocus();else if(list.getChildCount()>0)list.getChildAt(0).requestFocus();Clicks.quiet(list);});},"home-apps").start();
    }
    protected void onSaveInstanceState(Bundle state){super.onSaveInstanceState(state);state.putString("focus",focusKey);}
    protected void onDestroy(){alive=false;icons.shutdownNow();super.onDestroy();}
    public boolean dispatchKeyEvent(KeyEvent e){MainActivity.navSound(this,e);return super.dispatchKeyEvent(e)||Clicks.moveFocus(getWindow(),e);}
}
