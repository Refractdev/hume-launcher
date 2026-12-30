package com.tvappos.launcher;

import android.app.Activity;
import android.content.*;
import android.graphics.*;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import java.util.concurrent.*;

/** Category sidebar, visual selection, preview and per-scene visibility. */
public class ScreenSaverPickerActivity extends Activity {
    FrameLayout root,body;String category="Landscapes";boolean alive=true;int generation;final ExecutorService io=Executors.newSingleThreadExecutor();
    int u(float value){return Ui.px(this,value);}
    protected void onCreate(Bundle state){super.onCreate(state);Motion.init(this);Clicks.init(this);if(state!=null)category=state.getString("category",category);build();}
    LinearLayout sidebar;
    void build(){root=TvStyle.frame(this);ShellBackdrop.apply(this,root,0x5013181F);body=TvStyle.frame(this);FrameLayout.LayoutParams bp=new FrameLayout.LayoutParams(-1,-1);bp.leftMargin=u(218);bp.topMargin=u(116);root.addView(body,bp);
        TextView heading=TvStyle.text(this,"Choose Landscapes",29,"semibold");heading.setGravity(Gravity.CENTER);FrameLayout.LayoutParams hp=new FrameLayout.LayoutParams(-1,-2);hp.topMargin=u(35);root.addView(heading,hp);TextView description=TvStyle.text(this,"Select a landscape. Hold it for more options.",15,"regular");description.setTextColor(TvStyle.SECONDARY);description.setGravity(Gravity.CENTER);FrameLayout.LayoutParams dp=new FrameLayout.LayoutParams(-1,-2);dp.topMargin=u(78);root.addView(description,dp);
        sidebar=new LinearLayout(this);sidebar.setOrientation(1);sidebar.setClipChildren(false);for(String name:new String[]{"Landscapes","Earth from Space","Your Photos"}){TextView row=ShellStyle.button(this,name,()->{category=name;render();});row.setGravity(Gravity.CENTER_VERTICAL);row.setTag(name);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,u(43));lp.bottomMargin=u(9);sidebar.addView(row,lp);}FrameLayout.LayoutParams sp=new FrameLayout.LayoutParams(u(175),-2,Gravity.LEFT|Gravity.CENTER_VERTICAL);sp.leftMargin=u(30);root.addView(sidebar,sp);TvStyle.showCanvas(this,root);render();sidebar.getChildAt(0).requestFocus();}
    void render(){
        View previous=body.findFocus();
        Object focusTag=previous==null?null:previous.getTag();
        generation++;
        body.removeAllViews();
        LinearLayout c=new LinearLayout(this);
        c.setOrientation(1);c.setClipChildren(false);c.setPadding(u(15),u(15),u(28),u(20));
        body.addView(c,new FrameLayout.LayoutParams(-1,-1));
        for(int i=0;i<sidebar.getChildCount();i++){
            TextView row=(TextView)sidebar.getChildAt(i);
            row.setActivated(category.equals(row.getTag()));
        }
        if(focusTag!=null)body.post(()->{
            if(!alive||c.getParent()!=body)return;
            View target=c.findViewWithTag(focusTag);
            if(target!=null)target.requestFocus();
            else {View selected=sidebar.findViewWithTag(category);if(selected!=null)selected.requestFocus();}
        });
        if(category.equals("Earth from Space")){TextView note=TvStyle.text(this,"Five Minutes in Orbit · NASA / ISS · 2025\n1920 × 1280 · 32 seconds · 7.6 MB\nPublic-domain footage. Downloads only when selected.",16,"regular");note.setTextColor(TvStyle.SECONDARY);note.setPadding(0,u(24),0,u(20));c.addView(note);boolean exists=ScreenSaverMedia.available(this);TextView use=ShellStyle.button(this,exists?"Preview Video":"Download Video",()->{if(!ScreenSaverMedia.vp9()){TvDialog.confirm(this,"Video Not Supported","This TV has no VP9 decoder. Landscapes and photos remain available.","Done",()->{});return;}if(ScreenSaverMedia.available(this)){getSharedPreferences("screensaver",0).edit().putBoolean("video",true).putBoolean("photos",false).apply();preview();}else download();});c.addView(use,new LinearLayout.LayoutParams(u(250),u(46)));action(c,ScreenSaverMedia.hidden(this,ScreenSaverMedia.ID)?"Show Video":"Hide Video",()->{ScreenSaverMedia.hide(this,ScreenSaverMedia.ID);render();});if(exists)action(c,"Remove Download",()->{ScreenSaverMedia.clear(this);getSharedPreferences("screensaver",0).edit().putBoolean("video",false).apply();render();});action(c,"Source and Credits",()->Suggestions.start(this,new Intent(Intent.ACTION_VIEW,android.net.Uri.parse(ScreenSaverMedia.SOURCE))));return;}
        if(category.equals("Your Photos")){TextView note=TvStyle.text(this,"Use every photo in your local library.",17,"regular");note.setTextColor(TvStyle.SECONDARY);note.setPadding(0,u(25),0,u(25));c.addView(note);action(c,"Preview Photos",()->{getSharedPreferences("screensaver",0).edit().putBoolean("photos",true).putBoolean("video",false).apply();preview();});action(c,"Open Gallery",()->startActivity(new Intent(this,NativeUiActivity.class).putExtra("screen","photos")));boolean portrait=getSharedPreferences("screensaver",0).getBoolean("portrait_clock",false);action(c,portrait?"Clock: Portrait":"Clock: Corner",()->{getSharedPreferences("screensaver",0).edit().putBoolean("portrait_clock",!portrait).apply();render();});return;}
        LinearLayout tools=new LinearLayout(this);TextView hideAll=ShellStyle.button(this,"Hide All",()->{for(String id:ScreenSaverMedia.LANDSCAPE_IDS)if(!ScreenSaverMedia.hidden(this,id))ScreenSaverMedia.hide(this,id);render();});TextView showAll=ShellStyle.button(this,"Show All",()->{for(String id:ScreenSaverMedia.LANDSCAPE_IDS)if(ScreenSaverMedia.hidden(this,id))ScreenSaverMedia.hide(this,id);render();});hideAll.setTag("hide-all");showAll.setTag("show-all");tools.addView(hideAll,new LinearLayout.LayoutParams(u(150),u(38)));LinearLayout.LayoutParams showLp=new LinearLayout.LayoutParams(u(150),u(38));showLp.leftMargin=u(12);tools.addView(showAll,showLp);c.addView(tools);
        ScrollView scroll=new ScrollView(this);scroll.setClipChildren(false);scroll.setClipToPadding(false);scroll.setPadding(u(12),u(28),u(12),u(15));LinearLayout grid=new LinearLayout(this);grid.setOrientation(1);grid.setClipChildren(false);scroll.addView(grid);c.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));String[] names=ScreenSaverMedia.LANDSCAPE_NAMES;
        for(int start=0;start<names.length;start+=3){
            LinearLayout row=new LinearLayout(this);row.setClipChildren(false);
            for(int i=start;i<Math.min(start+3,names.length);i++){
                final int index=i;String id=ScreenSaverMedia.LANDSCAPE_IDS[i];
                boolean hidden=ScreenSaverMedia.hidden(this,id);
                boolean selected=!getSharedPreferences("screensaver",0).getBoolean("photos",false)
                        &&!getSharedPreferences("screensaver",0).getBoolean("video",false)
                        &&getSharedPreferences("screensaver",0).getInt("landscape",0)==i;
                FocusCard card=new FocusCard(this);card.setFocusable(true);card.setClickable(true);
                card.setBackground(TvStyle.rounded(this,0xFF22252A,16));card.setClipToOutline(true);
                card.setContentDescription(names[i]+(selected?", current screen saver":"")+(hidden?", hidden":""));card.setTag(id);
                ImageView image=new ImageView(this);image.setScaleType(ImageView.ScaleType.CENTER_CROP);
                card.addView(image,new FrameLayout.LayoutParams(-1,-1));int token=generation;
                io.execute(()->{Bitmap b=ShelfArtwork.image(this,id,u(420));runOnUiThread(()->{if(alive&&generation==token)image.setImageBitmap(b);});});
                View scrim=new View(this);scrim.setBackground(new android.graphics.drawable.GradientDrawable(
                        android.graphics.drawable.GradientDrawable.Orientation.BOTTOM_TOP,
                        new int[]{0xD9000000,0x00000000}));
                card.addView(scrim,new FrameLayout.LayoutParams(-1,-1));
                TextView label=TvStyle.text(this,names[i],16,"medium");
                label.setPadding(u(12),u(7),u(12),u(8));label.setGravity(Gravity.CENTER_VERTICAL);
                card.addView(label,new FrameLayout.LayoutParams(-1,u(39),Gravity.BOTTOM));
                if(hidden||selected){
                    TextView badge=TvStyle.text(this,hidden?"Hidden":"Current",11,"semibold");
                    badge.setPadding(u(8),u(4),u(8),u(4));badge.setGravity(Gravity.CENTER);
                    badge.setBackground(TvStyle.rounded(this,0xC61A1B1F,13));
                    FrameLayout.LayoutParams badgeBox=new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.RIGHT);
                    badgeBox.setMargins(0,u(8),u(8),0);card.addView(badge,badgeBox);
                }
                card.setOnFocusChangeListener((v,on)->card.focused(on));
                card.setOnClickListener(v->{getSharedPreferences("screensaver",0).edit().putInt("landscape",index).putBoolean("photos",false).putBoolean("video",false).apply();render();});
                card.setOnLongClickListener(v->{TvDialog.choose(this,names[index],new String[]{"Preview",ScreenSaverMedia.hidden(this,id)?"Show":"Hide"},which->{if(which==0){getSharedPreferences("screensaver",0).edit().putInt("landscape",index).putBoolean("photos",false).putBoolean("video",false).apply();preview();}else{ScreenSaverMedia.hide(this,id);render();}});return true;});
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(u(200),u(120));
                lp.setMargins(0,0,u(18),u(24));row.addView(card,lp);
            }
            grid.addView(row);
        }
    }
    void action(LinearLayout c,String title,Runnable run){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(u(310),u(44));lp.topMargin=u(14);TextView button=ShellStyle.button(this,title,run);button.setTag(title);c.addView(button,lp);}
    void download(){TvDialog.confirm(this,"Download NASA Footage","7.6 MB will be stored in a removable cache on this TV.","Download",()->{body.setAlpha(.5f);io.execute(()->{boolean success=ScreenSaverMedia.download(this);runOnUiThread(()->{if(!alive)return;body.setAlpha(1);render();if(!success)TvDialog.confirm(this,"Download Unavailable","Check your connection and available storage. Landscapes remain available.","Done",()->{});});});});}
    void preview(){startActivity(new Intent(this,ScreenSaverActivity.class));}
    public boolean dispatchKeyEvent(KeyEvent e){MainActivity.navSound(this,e);return super.dispatchKeyEvent(e)||Clicks.moveFocus(getWindow(),e);}
    protected void onSaveInstanceState(Bundle state){super.onSaveInstanceState(state);state.putString("category",category);}
    protected void onDestroy(){alive=false;generation++;io.shutdownNow();super.onDestroy();}
}
