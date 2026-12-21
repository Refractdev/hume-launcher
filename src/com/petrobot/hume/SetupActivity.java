package com.petrobot.hume;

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
    int step;
    LinearLayout choices;
    FrameLayout root;
    static boolean done(Activity a){return a.getSharedPreferences("setup",0).getBoolean(K_DONE,false);}
    int u(float v){return Ui.px(this,v);}
    protected void onCreate(Bundle state){super.onCreate(state);Clicks.init(this);Motion.init(this);if(state!=null)step=state.getInt("step");}
    protected void onResume(){super.onResume();render();}
    void render(){
        root=TvStyle.frame(this);root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xFF314560,0xFF17273E,0xFF101B2B}));
        LinearLayout page=new LinearLayout(this);page.setOrientation(1);page.setGravity(Gravity.CENTER_HORIZONTAL);page.setClipChildren(false);page.setPadding(u(45),u(75),u(45),u(25));root.addView(page,new FrameLayout.LayoutParams(-1,-1));
        String[] titles={"Hello","Make Yourself at Home","Your Home Screen","Make It Yours","Ready for Your TV","Welcome Home"};
        String[] notes={"A new home for your TV.","Choose the name for your local profile.","Choose which apps appear. Hidden apps stay installed.","Choose the size and feel that work for you.","Set Hume as your Home app. Extra permissions are optional.","Your apps, your layout, your screen."};
        TextView title=TvStyle.text(this,titles[step],42,"display");title.setGravity(Gravity.CENTER);page.addView(title);
        TextView note=TvStyle.text(this,notes[step],17,"regular");note.setGravity(Gravity.CENTER);note.setTextColor(TvStyle.SECONDARY);note.setPadding(0,u(14),0,u(30));page.addView(note);
        choices=new LinearLayout(this);choices.setOrientation(1);choices.setClipChildren(false);page.addView(choices,new LinearLayout.LayoutParams(u(485),0,1));
        android.content.SharedPreferences prefs=Profiles.homePrefs(this);
        switch(step){
            case 0:break;
            case 1:
                Profiles.Profile profile=Profiles.current(this);TextView avatar=TvStyle.text(this,profile.emoji,58,"regular");avatar.setGravity(Gravity.CENTER);choices.addView(avatar);choice("Name",profile.name,()->{EditText input=new EditText(this);input.setSingleLine(true);input.setText(profile.name);input.setTextColor(Color.WHITE);Ui.textSize(input,20);Clicks.dialog(this).setTitle("Your Name").setView(input).setNegativeButton("Cancel",null).setPositiveButton("Save",(d,w)->{String name=input.getText().toString().trim();if(!name.isEmpty()){profile.name=name;Profiles.update(this,profile);render();}}).show();});break;
            case 2:choice("Choose Apps",HomeCatalog.hidden(this).size()+" hidden",()->startActivity(new Intent(this,AppVisibilityActivity.class)));break;
            case 3:
                choice("Icon Size",prefs.getBoolean("large_icons",false)?"Large":"Standard",()->{prefs.edit().putBoolean("large_icons",!prefs.getBoolean("large_icons",false)).apply();render();});
                choice("Motion",Motion.NAMES[Motion.level()],()->{Motion.cycle(this);render();});choice("Navigation Sounds",Clicks.enabled(this)?"On":"Off",()->{Clicks.setEnabled(this,!Clicks.enabled(this));render();});break;
            case 4:
                choice("Default Home App",Perms.isDefaultHome(this)?"Hume":"Choose",()->Perms.requestDefaultHome(this));choice("TV App Artwork",WatchNext.granted(this)?"Allowed":"Optional",()->Perms.requestTvListings(this));choice("Sleep and Power",SleepReceiver.canSleep(this)?"Allowed":"Optional",()->Perms.requestAdmin(this));break;
            case 5:TextView ready=TvStyle.text(this,"✓",70,"regular");ready.setGravity(Gravity.CENTER);ready.setTextColor(0xFFC2E7D4);choices.addView(ready);break;
        }
        LinearLayout buttons=new LinearLayout(this);buttons.setGravity(Gravity.CENTER);buttons.setClipChildren(false);
        if(step>0){TextView back=TvStyle.button(this,"Back",()->{step--;render();});LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(u(170),u(46));bp.rightMargin=u(18);buttons.addView(back,bp);}
        TextView next=TvStyle.button(this,step==5?"Start Using Hume":step==0?"Get Started":"Continue",()->{if(step==5){getSharedPreferences("setup",0).edit().putBoolean(K_DONE,true).apply();startActivity(new Intent(this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));finish();}else{step++;render();}});buttons.addView(next,new LinearLayout.LayoutParams(u(230),u(46)));page.addView(buttons,new LinearLayout.LayoutParams(-1,u(46)));
        TextView progress=TvStyle.text(this,(step+1)+" / 6",12,"medium");progress.setTextColor(0x88FFFFFF);progress.setPadding(0,u(20),0,0);page.addView(progress);setContentView(root);Clicks.quiet(root);if(choices.getChildCount()>0&&choices.getChildAt(0).isFocusable())choices.getChildAt(0).requestFocus();else next.requestFocus();
    }
    void choice(String label,String value,Runnable run){TextView b=TvStyle.button(this,label+"     "+value,run);b.setGravity(Gravity.CENTER_VERTICAL);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,u(49));lp.bottomMargin=u(10);choices.addView(b,lp);}
    public void onBackPressed(){if(step>0){step--;render();}else super.onBackPressed();}
    public boolean dispatchKeyEvent(KeyEvent e){MainActivity.navSound(this,e);return super.dispatchKeyEvent(e)||Clicks.moveFocus(getWindow(),e);}
    protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putInt("step",step);}
}
