package com.tvappos.launcher;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.*;
import android.widget.*;

/** One decision per page; app visibility is an explicit first-run step. */
public class SetupActivity extends Activity {
    static final String K_DONE="setup_done";
    int step,renderGeneration;
    LinearLayout choices;
    FrameLayout root;
    static boolean done(Activity a){return a.getSharedPreferences("setup",0).getBoolean(K_DONE,false);}
    int u(float v){return Ui.px(this,v);}
    protected void onCreate(Bundle state){super.onCreate(state);Clicks.init(this);Motion.init(this);if(state!=null)step=state.getInt("step");}
    protected void onResume(){super.onResume();render();}
    void render(){
        ++renderGeneration;root=TvStyle.frame(this);root.setBackground(TvStyle.backdrop(this));
        FrameLayout page=TvStyle.frame(this);root.addView(page,new FrameLayout.LayoutParams(-1,-1));
        String[] titles={"Hello","Make Yourself at Home","Your Home Screen","Make It Yours","Ready for Your TV","Welcome Home"};
        String[] notes={"A new home for your TV.","Choose the name for your local profile.","Choose which apps appear. Hidden apps stay installed.","Choose the size and feel that work for you.","Set tvappOS as your Home app. Extra permissions are optional.","Your apps, your layout, your screen."};
        TextView title=TvStyle.text(this,titles[step],42,"semibold");title.setGravity(Gravity.CENTER);title.setMaxLines(2);title.setEllipsize(android.text.TextUtils.TruncateAt.END);FrameLayout.LayoutParams tp=new FrameLayout.LayoutParams(u(800),-2,Gravity.TOP|Gravity.CENTER_HORIZONTAL);tp.topMargin=u(76);page.addView(title,tp);
        TextView note=TvStyle.text(this,notes[step],18,"regular");note.setGravity(Gravity.CENTER);note.setTextColor(0xFFD4D5D7);note.setLineSpacing(u(3),1.05f);FrameLayout.LayoutParams np=new FrameLayout.LayoutParams(u(720),-2,Gravity.TOP|Gravity.CENTER_HORIZONTAL);np.topMargin=u(160);page.addView(note,np);
        choices=new LinearLayout(this);choices.setOrientation(1);choices.setClipChildren(false);FrameLayout.LayoutParams cp=new FrameLayout.LayoutParams(u(430),u(250),Gravity.TOP|Gravity.CENTER_HORIZONTAL);cp.topMargin=u(225);page.addView(choices,cp);
        android.content.SharedPreferences prefs=Profiles.homePrefs(this);
        switch(step){
            case 0:break;
            case 1:
                Profiles.Profile profile=Profiles.current(this);ImageView avatar=new ImageView(this);avatar.setImageBitmap(Profiles.avatar(this,profile,u(82)));LinearLayout.LayoutParams av=new LinearLayout.LayoutParams(u(82),u(82));av.gravity=Gravity.CENTER;av.bottomMargin=u(18);choices.addView(avatar,av);choice("Name",profile.name,()->TvDialog.name(this,"Your Name",profile.name,name->{profile.name=name;Profiles.update(this,profile);render();}));break;
            case 2:choice("Choose Apps",HomeCatalog.hidden(this).size()+" hidden",()->startActivity(new Intent(this,AppVisibilityActivity.class)));break;
            case 3:
                choice("Icon Size",prefs.getBoolean("large_icons",false)?"Large":"Standard",()->{prefs.edit().putBoolean("large_icons",!prefs.getBoolean("large_icons",false)).apply();render();});
                choice("Motion",Motion.NAMES[Motion.level()],()->{Motion.cycle(this);render();});choice("Navigation Sounds",Clicks.enabled(this)?"On":"Off",()->{Clicks.setEnabled(this,!Clicks.enabled(this));render();});break;
            case 4:
                choice("Default Home App",Perms.isDefaultHome(this)?"tvappOS":"Choose",()->Perms.requestDefaultHome(this));choice("TV App Artwork",WatchNext.granted(this)?"Allowed":"Optional",()->Perms.requestTvListings(this));choice("Sleep and Power",SleepReceiver.canSleep(this)?"Allowed":"Optional",()->Perms.requestAdmin(this));break;
            case 5:TextView ready=TvStyle.text(this,"✓",70,"regular");ready.setGravity(Gravity.CENTER);ready.setTextColor(0xFFC2E7D4);choices.addView(ready);break;
        }
        LinearLayout progress=new LinearLayout(this);progress.setGravity(Gravity.CENTER);FrameLayout.LayoutParams pr=new FrameLayout.LayoutParams(u(360),u(12),Gravity.TOP|Gravity.CENTER_HORIZONTAL);pr.topMargin=u(458);page.addView(progress,pr);for(int i=0;i<6;i++){View dot=new View(this);dot.setBackground(TvStyle.rounded(this,i==step?0xFFF5F5F6:0x77FFFFFF,i==step?5:3));LinearLayout.LayoutParams d=new LinearLayout.LayoutParams(u(i==step?28:8),u(5));d.leftMargin=u(4);d.rightMargin=u(4);progress.addView(dot,d);}
        TextView next=TvStyle.button(this,step==5?"Start Using tvappOS":step==0?"Get Started":"Continue",()->{if(step==5){getSharedPreferences("setup",0).edit().putBoolean(K_DONE,true).apply();startActivity(new Intent(this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));finish();}else{step++;render();}});FrameLayout.LayoutParams nextBounds=new FrameLayout.LayoutParams(u(230),u(46),Gravity.TOP|Gravity.CENTER_HORIZONTAL);nextBounds.topMargin=u(485);page.addView(next,nextBounds);
        TvStyle.showCanvas(this,root);TvStyle.enter(page,true);Clicks.quiet(root);View initial=null;for(int i=0;i<choices.getChildCount();i++)if(choices.getChildAt(i).isFocusable()){initial=choices.getChildAt(i);break;}if(initial!=null)initial.requestFocus();else next.requestFocus();
    }
    void choice(String label,String value,Runnable run){TvStyle.Row row=new TvStyle.Row(this,label,value,run);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,u(49));lp.bottomMargin=u(10);choices.addView(row,lp);}
    public void onBackPressed(){if(step>0){step--;render();}else super.onBackPressed();}
    public boolean dispatchKeyEvent(KeyEvent e){MainActivity.navSound(this,e);return super.dispatchKeyEvent(e)||Clicks.moveFocus(getWindow(),e);}
    protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putInt("step",step);}
}
