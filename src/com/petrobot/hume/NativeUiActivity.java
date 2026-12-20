package com.petrobot.hume;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import java.util.*;

/** Offline native-style showcase screens. No Apple service, account or media playback is simulated. */
public class NativeUiActivity extends Activity {
    String screen, tab;
    LinearLayout content;
    FrameLayout root;
    boolean detail;
    View returnFocus;
    static final Map<String,String> TITLES = new LinkedHashMap<>();
    static {
        TITLES.put("apple-tv", "Apple TV"); TITLES.put("apple-music", "Music");
        TITLES.put("photos", "Photos"); TITLES.put("facetime", "FaceTime");
        TITLES.put("arcade", "Arcade"); TITLES.put("fitness", "Fitness");
    }
    int u(float n) { return Ui.px(this,n); }
    TextView text(String value, int size, boolean bold) {
        TextView t=new TextView(this);t.setText(value);t.setTextColor(Color.WHITE);
        t.setTypeface(Ui.font(this,bold?"display":"regular"));Ui.textSize(t,size);return t;
    }
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);Clicks.init(this);Motion.init(this);
        screen=getIntent().getStringExtra("screen");if(!TITLES.containsKey(screen)){finish();return;}
        tab=b==null?null:b.getString("tab");build();
    }
    @Override public void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putString("tab",tab);}
    String[] tabs() {
        switch(screen){
            case "apple-music":return new String[]{"Listen Now","Browse","Radio","Library"};
            case "photos":return new String[]{"Photos","Memories","Albums"};
            case "arcade":return new String[]{"Featured","Games","Recently Played"};
            case "fitness":return new String[]{"For You","Explore","Library"};
            case "facetime":return new String[]{"Contacts","Recent Calls"};
            default:return new String[]{"Home","Apple TV+","Library"};
        }
    }
    void build() {
        detail=false;
        root=new FrameLayout(this);root.setBackgroundColor(screen.equals("facetime")?0xFF101B1C:0xFF101117);
        LinearLayout page=new LinearLayout(this);page.setOrientation(1);page.setPadding(u(48),u(27),u(48),u(26));
        root.addView(page);setContentView(root);
        LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);
        header.addView(text(TITLES.get(screen),31,true),new LinearLayout.LayoutParams(0,-2,1));
        TextView badge=text("UI PREVIEW",11,false);badge.setTextColor(0xFFAFB5C3);header.addView(badge);page.addView(header);
        LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER);
        String[] names=tabs();if(tab==null)tab=names[0];
        for(String name:names){
            TextView v=button(name,()->{tab=name;render();});
            if(name.equals(tab))v.setBackground(pill(0xFF353843,u(20)));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,u(42));lp.setMargins(u(5),u(14),u(5),u(18));bar.addView(v,lp);
        }
        page.addView(bar);
        ScrollView scroll=new ScrollView(this);scroll.setClipToPadding(false);scroll.setVerticalScrollBarEnabled(false);
        content=new LinearLayout(this);content.setOrientation(1);content.setClipChildren(false);content.setClipToPadding(false);
        content.setPadding(u(8),u(5),u(8),u(22));scroll.addView(content);
        page.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        TextView footer=text("Visual demonstration · no subscription, call or playback is started",11,false);
        footer.setTextColor(0xFF9299A8);page.addView(footer);
        render();Clicks.quiet(root);
    }
    GradientDrawable pill(int color,int r){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(r);return d;}
    TextView button(String label,Runnable action){
        TextView v=text(label,15,false);v.setGravity(Gravity.CENTER);v.setPadding(u(20),0,u(20),0);v.setFocusable(true);v.setClickable(true);
        v.setBackground(pill(0xFF272B35,u(20)));
        v.setOnFocusChangeListener((x,has)->{x.setBackground(pill(has?Color.WHITE:0xFF272B35,u(20)));v.setTextColor(has?0xFF171920:Color.WHITE);});
        v.setOnClickListener(x->action.run());return v;
    }
    void heading(String title,String subtitle){
        TextView h=text(title,27,true);content.addView(h);
        TextView s=text(subtitle,14,false);s.setTextColor(0xFFB2B8C5);s.setPadding(0,u(7),0,u(20));content.addView(s);
    }
    void render(){
        content.removeAllViews();
        if(tab.equals("Library")||tab.equals("Recently Played")||tab.equals("Recent Calls")){
            heading(tab,"Your collection will appear here.");
            TextView empty=text("Nothing added yet",23,true);empty.setGravity(Gravity.CENTER);empty.setPadding(0,u(65),0,u(65));content.addView(empty);return;
        }
        switch(screen){
            case "photos":
                heading(tab,"A gallery of original landscape illustrations.");
                row(new String[]{"Alpine Light","Blue Hour","Golden Coast"},false);
                row(new String[]{"Quiet Lake","Summer Fields","Night Sky"},false);break;
            case "apple-music":
                heading(tab.equals("Radio")?"Find your frequency":"Music for every moment","A visual music library — sample artwork, no streaming connection.");
                row(new String[]{"Piano Sessions","Afterglow","Deep Focus"},true);
                row(new String[]{"Morning Light","Night Drive","Quiet Hours"},true);break;
            case "facetime":
                heading("Stay close, from your living room","Call layout preview. No camera or microphone is accessed.");
                TextView create=button("New FaceTime",()->showDetail("New FaceTime",0,false));content.addView(create,new LinearLayout.LayoutParams(u(210),u(45)));
                LinearLayout people=new LinearLayout(this);people.setPadding(0,u(28),0,0);
                for(int i=0;i<3;i++){
                    final int index=i;String name=new String[]{"Home","Family","Friends"}[i];
                    LinearLayout person=new LinearLayout(this);person.setOrientation(1);person.setGravity(Gravity.CENTER);person.setPadding(u(24),u(12),u(24),u(12));person.setFocusable(true);person.setClickable(true);
                    TextView avatar=text(name.substring(0,1),42,true);avatar.setGravity(Gravity.CENTER);avatar.setBackground(pill(new int[]{0xFF7963D4,0xFF337EAE,0xFFBE725B}[i],u(55)));person.addView(avatar,new LinearLayout.LayoutParams(u(100),u(100)));
                    TextView label=text(name,16,false);label.setPadding(0,u(12),0,0);person.addView(label);person.setOnClickListener(v->showDetail(name,index,false));focus(person);people.addView(person);
                }content.addView(people);break;
            case "arcade":
                heading("A world of play","Browse the visual game collection.");row(new String[]{"Beyond the Horizon","Color Playground","Mountain Trails"},false);break;
            case "fitness":
                heading("Find your next session","Workout browsing preview — classes are not available for playback.");
                row(new String[]{"Mindful Moments · 10 min","Strength · 20 min","Stretch & Reset · 15 min"},false);break;
            default:
                heading("Stories worth discovering","A cinematic layout preview, with original artwork.");
                ImageView hero=new ImageView(this);hero.setImageDrawable(new Scene(0));hero.setScaleType(ImageView.ScaleType.CENTER_CROP);hero.setContentDescription("Original mountain landscape artwork");content.addView(hero,new LinearLayout.LayoutParams(-1,u(185)));
                TextView label=text("Beyond the Horizon",28,true);label.setPadding(0,u(16),0,u(16));content.addView(label);row(new String[]{"Discover","New Perspectives","Timeless Stories"},false);
        }
    }
    void row(String[] names,boolean albums){
        LinearLayout r=new LinearLayout(this);r.setClipChildren(false);r.setPadding(0,u(10),0,u(16));
        for(int i=0;i<names.length;i++){
            final int artIndex=(i+Math.abs(names[0].hashCode()%6))%6;final String name=names[i];
            LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setPadding(u(5),u(5),u(5),u(5));card.setFocusable(true);card.setClickable(true);card.setContentDescription(name);
            ImageView art=new ImageView(this);art.setImageDrawable(new Scene(artIndex));art.setScaleType(ImageView.ScaleType.CENTER_CROP);GradientDrawable clip=pill(0xFF252833,u(14));art.setBackground(clip);art.setClipToOutline(true);
            card.addView(art,new LinearLayout.LayoutParams(albums?u(192):u(245),albums?u(192):u(147)));
            TextView title=text(name,15,true);title.setPadding(0,u(10),0,0);title.setMaxLines(2);card.addView(title,new LinearLayout.LayoutParams(albums?u(192):u(245),-2));
            card.setOnClickListener(v->{returnFocus=v;showDetail(name,artIndex,albums);});focus(card);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.rightMargin=u(15);r.addView(card,lp);
        }content.addView(r);
    }
    void focus(View view){view.setOnFocusChangeListener((v,on)->{v.animate().cancel();v.animate().scaleX(on?1.05f:1f).scaleY(on?1.05f:1f).setDuration(Motion.d(160)).start();});}
    void showDetail(String name,int index,boolean album){
        if(detail)return;detail=true;
        FrameLayout overlay=new FrameLayout(this);overlay.setTag("detail");overlay.setBackgroundColor(0xFF0C0F15);
        if(!screen.equals("facetime"))overlay.setBackground(new Scene(index));
        LinearLayout info=new LinearLayout(this);info.setOrientation(1);info.setPadding(u(50),u(40),u(50),u(40));
        info.addView(text(name,36,true));TextView note=text(screen.equals("photos")?"Original landscape illustration":"UI preview · no service connected",16,false);note.setPadding(0,u(15),0,u(25));info.addView(note);
        if(album){
            final boolean[] playing={false};
            TextView time=text("0:00 / 3:30",14,false);info.addView(time);
            SeekBar progress=new SeekBar(this);progress.setMax(210);
            progress.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
                public void onProgressChanged(SeekBar bar,int value,boolean user){time.setText(String.format(java.util.Locale.ROOT,"%d:%02d / 3:30",value/60,value%60));}
                public void onStartTrackingTouch(SeekBar bar){}public void onStopTrackingTouch(SeekBar bar){}
            });
            info.addView(progress,new LinearLayout.LayoutParams(u(340),u(38)));
            TextView play=button("Play / Pause",()->{playing[0]=!playing[0];note.setText(playing[0]?"Now Playing · visual preview · no audio":"Paused · visual preview · no audio");});
            info.addView(play,new LinearLayout.LayoutParams(u(230),u(44)));
        }
        TextView back=button("Back",this::closeDetail);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(u(160),u(44));lp.topMargin=u(18);info.addView(back,lp);
        overlay.addView(info);root.addView(overlay,new FrameLayout.LayoutParams(-1,-1));back.requestFocus();Clicks.quiet(overlay);
    }
    void closeDetail(){View d=root.findViewWithTag("detail");if(d!=null)root.removeView(d);detail=false;if(returnFocus!=null)returnFocus.requestFocus();}
    @Override public void onBackPressed(){if(detail)closeDetail();else super.onBackPressed();}
    @Override public boolean dispatchKeyEvent(KeyEvent e){MainActivity.navSound(this,e);return super.dispatchKeyEvent(e)||Clicks.moveFocus(getWindow(),e);}
    /** Original vector landscapes; deterministic and cheap, without network artwork. */
    static final class Scene extends Drawable {
        final int index;final Paint p=new Paint(3);
        Scene(int index){this.index=index;}
        public void draw(Canvas c){Rect b=getBounds();int save=c.save();c.translate(b.left,b.top);c.scale(b.width()/800f,b.height()/480f);
            int[][] palettes={{0xFF365F88,0xFFAAD4DD,0xFF33506D},{0xFF172646,0xFF8A86B3,0xFF253354},{0xFFE9986A,0xFFF9D6A0,0xFF90685C},{0xFF276D7B,0xFFA2D4C5,0xFF204C57},{0xFF717D4F,0xFFE8D99D,0xFF59634B},{0xFF111832,0xFF52658F,0xFF192340}};
            int[] a=palettes[index%6];p.setShader(new LinearGradient(0,0,0,480,a[0],a[1],Shader.TileMode.CLAMP));c.drawRect(0,0,800,480,p);p.setShader(null);
            p.setColor(0xFFFBE6BC);c.drawCircle(590,120,46,p);
            p.setColor(a[2]);Path hill=new Path();hill.moveTo(0,390);hill.lineTo(220,150);hill.lineTo(390,330);hill.lineTo(560,200);hill.lineTo(800,390);hill.lineTo(800,480);hill.lineTo(0,480);hill.close();c.drawPath(hill,p);
            p.setColor(0xB3EAF3F6);Path snow=new Path();snow.moveTo(160,215);snow.lineTo(220,150);snow.lineTo(285,219);snow.lineTo(230,198);snow.lineTo(210,213);snow.close();c.drawPath(snow,p);
            p.setColor(0xFF192A39);Path front=new Path();front.moveTo(0,432);front.cubicTo(220,330,470,485,800,360);front.lineTo(800,480);front.lineTo(0,480);front.close();c.drawPath(front,p);c.restoreToCount(save);
        }
        public void setAlpha(int a){}public void setColorFilter(ColorFilter f){}public int getOpacity(){return PixelFormat.OPAQUE;}
    }
}
