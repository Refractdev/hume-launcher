package com.petrobot.hume;

import android.app.Activity;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.util.concurrent.*;
import org.json.JSONArray;

/** Launcher-owned surfaces. Apple TV always opens its installed application. */
public class NativeUiActivity extends Activity {
    String screen,tab;FrameLayout root,body;ImageView backdrop;LinearLayout tabs;View detail,returnFocus;
    final ExecutorService io=Executors.newSingleThreadExecutor();
    final ArrayList<String> photos=new ArrayList<>();boolean alive=true;int generation,photoIndex;
    static final String[] PHOTO_NAMES={"Northern Light","Blue Horizons","Into the Mountains","A Different Perspective","Quiet Places"};
    int u(float n){return Ui.px(this,n);}
    TextView text(String s,int size,boolean bold){return TvStyle.text(this,s,size,bold?"display":"medium");}
    GradientDrawable round(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(u(radius));return d;}
    public void onCreate(Bundle state){
        super.onCreate(state);Clicks.init(this);Motion.init(this);screen=getIntent().getStringExtra("screen");
        if(!Arrays.asList("photos","apple-music","facetime","arcade","fitness").contains(screen)){finish();return;}
        tab=Profiles.homePrefs(this).getString("native_tab:"+screen,"");if(state!=null)tab=state.getString("tab",tab);
        try{JSONArray a=new JSONArray(Profiles.homePrefs(this).getString("gallery_photos","[]"));for(int i=0;i<a.length();i++)photos.add(a.getString(i));}catch(Exception ignored){}
        build();
    }
    String[] names(){switch(screen){case "photos":return new String[]{"Memories","Albums","Library"};case "apple-music":return new String[]{"Home","New","Radio","Library"};case "arcade":return new String[]{"Featured","Your Games"};case "fitness":return new String[]{"For You","Explore","Library"};default:return new String[]{"FaceTime","Recents"};}}
    void build(){
        root=new FrameLayout(this);root.setBackgroundColor(0xFF101722);root.setClipChildren(false);
        backdrop=new ImageView(this);backdrop.setScaleType(ImageView.ScaleType.CENTER_CROP);root.addView(backdrop,new FrameLayout.LayoutParams(-1,-1));
        View shade=new View(this);shade.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0x14000000,0x18000000,0xD9000000}));root.addView(shade,new FrameLayout.LayoutParams(-1,-1));
        body=new FrameLayout(this);body.setClipChildren(false);root.addView(body,new FrameLayout.LayoutParams(-1,-1));
        tabs=new LinearLayout(this);tabs.setGravity(Gravity.CENTER);tabs.setPadding(u(4),u(3),u(4),u(3));tabs.setBackground(round(0xCF1B2533,25));tabs.setClipChildren(false);
        FrameLayout.LayoutParams bar=new FrameLayout.LayoutParams(-2,u(43),Gravity.TOP|Gravity.CENTER_HORIZONTAL);bar.topMargin=u(23);root.addView(tabs,bar);
        if(!Arrays.asList(names()).contains(tab))tab=names()[0];
        for(String name:names()){
            TextView choice=text(name,15,false);choice.setGravity(Gravity.CENTER);choice.setPadding(u(19),0,u(19),0);choice.setFocusable(true);choice.setClickable(true);choice.setTag(name);
            choice.setOnFocusChangeListener((v,on)->{if(on&&!tab.equals(name))selectTab(name);styleTabs();});choice.setOnClickListener(v->selectTab(name));tabs.addView(choice,new LinearLayout.LayoutParams(-2,-1));
        }
        setContentView(root);styleTabs();render();tabs.getChildAt(Arrays.asList(names()).indexOf(tab)).requestFocus();Clicks.quiet(root);
    }
    void selectTab(String name){tab=name;Profiles.homePrefs(this).edit().putString("native_tab:"+screen,name).apply();styleTabs();render();}
    void styleTabs(){for(int i=0;i<tabs.getChildCount();i++){TextView v=(TextView)tabs.getChildAt(i);boolean chosen=tab.equals(v.getTag());v.setBackground(round(v.hasFocus()?Color.WHITE:chosen?0x4DFFFFFF:Color.TRANSPARENT,21));v.setTextColor(v.hasFocus()?0xFF11151C:chosen?Color.WHITE:0xFFB6C0CC);}}
    void load(ImageView view,String image,int width,boolean blurred){
        final int request=generation;view.setTag(image);
        io.execute(()->{if(!alive||request!=generation)return;Bitmap b=read(image,width);if(blurred&&b!=null)b=Ui.glassBackdrop(b,320,180);final Bitmap result=b;runOnUiThread(()->{if(alive&&request==generation&&image.equals(view.getTag())){view.setImageBitmap(result);if(result==null&&image.startsWith("content:"))Toast.makeText(this,"This photo is no longer available",Toast.LENGTH_SHORT).show();}});});
    }
    Bitmap read(String image,int width){
        if(!image.startsWith("content:"))return ShelfArtwork.image(this,image,width);
        try{BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;
            try(java.io.InputStream in=getContentResolver().openInputStream(Uri.parse(image))){BitmapFactory.decodeStream(in,null,o);}o.inSampleSize=1;while(o.outWidth/(o.inSampleSize*2)>=width)o.inSampleSize*=2;o.inJustDecodeBounds=false;
            try(java.io.InputStream in=getContentResolver().openInputStream(Uri.parse(image))){return BitmapFactory.decodeStream(in,null,o);}
        }catch(Exception e){return null;}
    }
    String photo(int i){return photos.isEmpty()?"landscape-"+(i%5):photos.get(i%photos.size());}
    String photoTitle(int i){return photos.isEmpty()?PHOTO_NAMES[i%5]:"Photo "+(i+1);}
    void render(){generation++;body.removeAllViews();body.setBackgroundColor(Color.TRANSPARENT);backdrop.setImageDrawable(null);if(screen.equals("photos"))gallery();else if(screen.equals("apple-music"))music();else if(screen.equals("facetime"))faceTime();else collection();}
    LinearLayout column(int top){LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setClipChildren(false);c.setClipToPadding(false);c.setPadding(u(48),u(top),u(48),u(28));body.addView(c,new FrameLayout.LayoutParams(-1,-1));return c;}
    void gallery(){
        if(tab.equals("Memories")){
            load(backdrop,photo(0),1920,false);LinearLayout bottom=new LinearLayout(this);bottom.setOrientation(1);bottom.setClipChildren(false);bottom.setPadding(u(40),0,0,u(32));bottom.addView(text("Watch Now",20,true));
            HorizontalScrollView scroll=new HorizontalScrollView(this);scroll.setHorizontalScrollBarEnabled(false);scroll.setClipChildren(false);scroll.setClipToPadding(false);scroll.setPadding(u(10),u(16),u(24),u(18));LinearLayout row=new LinearLayout(this);row.setClipChildren(false);
            int n=photos.isEmpty()?5:Math.min(photos.size(),12);
            for(int i=0;i<n;i++){final int index=i;FocusCard card=picture(photo(i),photoTitle(i),164,105,()->showPhoto(index));card.setOnFocusChangeListener((v,f)->{card.focused(f);if(f)load(backdrop,photo(index),1920,false);});LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(u(164),u(105));lp.rightMargin=u(18);row.addView(card,lp);}
            scroll.addView(row);bottom.addView(scroll);FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM);body.addView(bottom,lp);
        }else{
            LinearLayout c=column(103);c.addView(text(tab,32,true));LinearLayout.LayoutParams action=new LinearLayout.LayoutParams(u(180),u(41));action.topMargin=u(12);action.bottomMargin=u(15);c.addView(button("Add Photos",this::importPhotos),action);
            ScrollView scroll=new ScrollView(this);scroll.setVerticalScrollBarEnabled(false);scroll.setClipChildren(false);scroll.setPadding(u(8),u(10),u(8),u(18));LinearLayout grid=new LinearLayout(this);grid.setOrientation(1);grid.setClipChildren(false);int count=photos.isEmpty()?5:photos.size();
            if(tab.equals("Albums")){LinearLayout row=new LinearLayout(this);row.setClipChildren(false);row.addView(picture(photo(0),photos.isEmpty()?"Landscapes":"Your Photos",240,155,()->selectTab("Library")),new LinearLayout.LayoutParams(u(240),u(155)));grid.addView(row);}
            else for(int i=0;i<count;i+=4){LinearLayout row=new LinearLayout(this);row.setClipChildren(false);for(int j=i;j<Math.min(i+4,count);j++){final int index=j;LinearLayout.LayoutParams item=new LinearLayout.LayoutParams(u(195),u(125));item.setMargins(0,0,u(18),u(18));row.addView(picture(photo(j),"",195,125,()->showPhoto(index)),item);}grid.addView(row);}
            scroll.addView(grid);c.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        }
    }
    FocusCard picture(String image,String title,int width,int height,Runnable action){
        FocusCard card=new FocusCard(this);card.setFocusable(true);card.setClickable(true);card.setBackground(round(0xFF263243,12));card.setClipToOutline(true);card.setElevation(u(3));card.setContentDescription(title.isEmpty()?image:title);
        ImageView art=new ImageView(this);art.setScaleType(ImageView.ScaleType.CENTER_CROP);card.addView(art,new FrameLayout.LayoutParams(-1,-1));load(art,image,u(width)*2,false);
        if(!title.isEmpty()){View scrim=new View(this);scrim.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0,0xBE000000}));card.addView(scrim,new FrameLayout.LayoutParams(-1,u(height*.65f),Gravity.BOTTOM));TextView label=text(title,16,true);label.setPadding(u(12),u(8),u(12),u(12));card.addView(label,new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM));}
        card.setOnFocusChangeListener((v,f)->card.focused(f));card.setOnClickListener(v->{returnFocus=card;action.run();});return card;
    }
    void showPhoto(int index){photoIndex=index;if(detail==null){FrameLayout overlay=new FrameLayout(this);overlay.setBackgroundColor(Color.BLACK);overlay.setFocusable(true);overlay.setFocusableInTouchMode(true);root.addView(overlay,new FrameLayout.LayoutParams(-1,-1));detail=overlay;overlay.requestFocus();}
        FrameLayout overlay=(FrameLayout)detail;overlay.removeAllViews();ImageView art=new ImageView(this);art.setScaleType(ImageView.ScaleType.FIT_CENTER);overlay.addView(art,new FrameLayout.LayoutParams(-1,-1));load(art,photo(index),1920,false);art.setAlpha(0f);art.animate().alpha(1).setDuration(Motion.d(240)).start();}
    void importPhotos(){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("image/*").addCategory(Intent.CATEGORY_OPENABLE).putExtra(Intent.EXTRA_ALLOW_MULTIPLE,true);if(i.resolveActivity(getPackageManager())!=null)startActivityForResult(i,71);else Toast.makeText(this,"No photo picker is installed on this TV",Toast.LENGTH_SHORT).show();}
    protected void onActivityResult(int code,int result,Intent data){super.onActivityResult(code,result,data);if(code!=71||result!=RESULT_OK||data==null)return;ArrayList<Uri> selected=new ArrayList<>();if(data.getClipData()!=null)for(int i=0;i<data.getClipData().getItemCount();i++)selected.add(data.getClipData().getItemAt(i).getUri());else if(data.getData()!=null)selected.add(data.getData());
        for(Uri uri:selected){try{getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(SecurityException ignored){}if(!photos.contains(uri.toString()))photos.add(uri.toString());}JSONArray a=new JSONArray();for(String uri:photos)a.put(uri);Profiles.homePrefs(this).edit().putString("gallery_photos",a.toString()).apply();render();}
    static final String[][] ALBUMS={
        {"billie","HIT ME HARD AND SOFT","Billie Eilish","1739659134"},
        {"dua","Radical Optimism","Dua Lipa","1745741774"},
        {"sza","SOS","SZA","1658650093"},
        {"weeknd","Dawn FM","The Weeknd","1603164027"}
    };
    void music(){
        load(backdrop,tab.equals("Radio")?"weeknd":"billie",700,true);
        LinearLayout c=column(103);
        if(tab.equals("Library")){
            c.addView(text("Library",36,true));empty(c,"Your Music","Your saved music lives in your music player.");
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(u(220),u(46));lp.topMargin=u(26);c.addView(button("Open Music",()->openMusic("")),lp);return;
        }
        if(tab.equals("Radio")){
            c.addView(text("Radio",36,true));TextView sub=text("Music without interruption",18,false);sub.setTextColor(TvStyle.SECONDARY);sub.setPadding(0,u(12),0,u(28));c.addView(sub);
            LinearLayout stations=new LinearLayout(this);stations.setClipChildren(false);
            station(stations,"Apple Music 1","The sounds of now.","billie","https://music.apple.com/radio");
            station(stations,"Apple Music Hits","Songs you know and love.","weeknd","https://music.apple.com/radio");
            station(stations,"Apple Music Country","A home for country music.","dua","https://music.apple.com/radio");c.addView(stations);return;
        }
        ScrollView scroll=new ScrollView(this);scroll.setVerticalScrollBarEnabled(false);scroll.setClipChildren(false);scroll.setClipToPadding(false);scroll.setPadding(u(8),u(8),u(8),u(30));LinearLayout collection=new LinearLayout(this);collection.setOrientation(1);collection.setClipChildren(false);
        if(tab.equals("Home")){
            TextView heading=text("Albums to Spend Time With",24,true);heading.setPadding(0,0,0,u(24));collection.addView(heading);LinearLayout row=new LinearLayout(this);row.setClipChildren(false);
            for(String[] album:ALBUMS)album(row,album[0],album[1],album[2],"https://music.apple.com/album/"+album[3]);collection.addView(row);
            TextView below=text("Made for Listening",24,true);below.setPadding(0,u(35),0,u(18));collection.addView(below);collection.addView(button("Explore Radio",()->selectTab("Radio")),new LinearLayout.LayoutParams(u(230),u(46)));
        }else{
            TextView heading=text("Featured Releases",30,true);heading.setPadding(0,0,0,u(22));collection.addView(heading);
            LinearLayout feature=new LinearLayout(this);feature.setClipChildren(false);feature.setGravity(Gravity.CENTER_VERTICAL);
            String[] release=ALBUMS[1];feature.addView(picture(release[0],"",236,236,()->albumDetail(release[0],release[1],release[2],"https://music.apple.com/album/"+release[3])),new LinearLayout.LayoutParams(u(236),u(236)));
            LinearLayout info=new LinearLayout(this);info.setOrientation(1);info.setPadding(u(35),0,0,0);TextView artist=text("DUA LIPA",14,false);artist.setTextColor(TvStyle.SECONDARY);info.addView(artist);TextView title=text(release[1],34,true);title.setPadding(0,u(12),0,u(15));info.addView(title);TextView blurb=text("A fresh perspective. A brighter sound.",17,false);blurb.setTextColor(TvStyle.SECONDARY);info.addView(blurb);LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(u(210),u(45));bp.topMargin=u(25);info.addView(button("Explore Album",()->albumDetail(release[0],release[1],release[2],"https://music.apple.com/album/"+release[3])),bp);feature.addView(info);collection.addView(feature);
        }
        scroll.addView(collection);c.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
    }
    void station(LinearLayout row,String name,String subtitle,String art,String link){
        // Editorial station navigation, not a simulated audio stream or account recommendation.
        LinearLayout lockup=new LinearLayout(this);lockup.setOrientation(1);lockup.setClipChildren(false);
        FocusCard card=new FocusCard(this);card.setFocusable(true);card.setClickable(true);card.setContentDescription(name);card.setBackground(round(0xFF2A3345,15));card.setClipToOutline(true);
        ImageView diffuse=new ImageView(this);diffuse.setScaleType(ImageView.ScaleType.CENTER_CROP);card.addView(diffuse,new FrameLayout.LayoutParams(-1,-1));load(diffuse,art,500,true);
        View tint=new View(this);tint.setBackgroundColor(0x88303B52);card.addView(tint,new FrameLayout.LayoutParams(-1,-1));TextView wordmark=text(name.replace("Apple Music ","Music\n"),31,true);wordmark.setGravity(Gravity.CENTER);card.addView(wordmark,new FrameLayout.LayoutParams(-1,-1));card.setOnFocusChangeListener((v,on)->card.focused(on));card.setOnClickListener(v->openMusic(link));lockup.addView(card,new LinearLayout.LayoutParams(u(240),u(190)));
        TextView caption=text(subtitle,15,false);caption.setTextColor(TvStyle.SECONDARY);caption.setPadding(0,u(18),0,0);lockup.addView(caption);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(u(265),-2);lp.rightMargin=u(20);row.addView(lockup,lp);
    }
    void album(LinearLayout row,String art,String title,String artist,String link){
        LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setClipChildren(false);c.addView(picture(art,"",190,190,()->albumDetail(art,title,artist,link)),new LinearLayout.LayoutParams(u(190),u(190)));
        TextView t=text(title,15,true);t.setSingleLine(true);t.setEllipsize(android.text.TextUtils.TruncateAt.END);t.setPadding(0,u(14),0,u(6));c.addView(t);TextView label=text(artist,14,false);label.setTextColor(TvStyle.SECONDARY);c.addView(label);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(u(197),-2);lp.rightMargin=u(20);row.addView(c,lp);
    }
    void albumDetail(String art,String title,String artist,String link){
        if(detail!=null)root.removeView(detail);FrameLayout overlay=new FrameLayout(this);overlay.setBackgroundColor(0xFF172131);
        ImageView bg=new ImageView(this);bg.setScaleType(ImageView.ScaleType.CENTER_CROP);overlay.addView(bg,new FrameLayout.LayoutParams(-1,-1));load(bg,art,700,true);View tint=new View(this);tint.setBackgroundColor(0x99121A27);overlay.addView(tint,new FrameLayout.LayoutParams(-1,-1));
        ImageView cover=new ImageView(this);cover.setScaleType(ImageView.ScaleType.FIT_CENTER);FrameLayout.LayoutParams cp=new FrameLayout.LayoutParams(u(295),u(295));cp.leftMargin=u(60);cp.topMargin=u(95);overlay.addView(cover,cp);load(cover,art,1000,false);
        LinearLayout info=new LinearLayout(this);info.setOrientation(1);TextView heading=text(title,34,true);info.addView(heading);TextView who=text(artist,23,false);who.setPadding(0,u(14),0,u(24));who.setTextColor(TvStyle.SECONDARY);info.addView(who);TextView action=button("Open in Music",()->openMusic(link));info.addView(action,new LinearLayout.LayoutParams(u(230),u(48)));TextView detailText=text("Listen in your installed music player.",15,false);detailText.setTextColor(TvStyle.SECONDARY);detailText.setPadding(0,u(20),0,0);info.addView(detailText);
        FrameLayout.LayoutParams ip=new FrameLayout.LayoutParams(u(460),-2);ip.leftMargin=u(410);ip.topMargin=u(135);overlay.addView(info,ip);root.addView(overlay,new FrameLayout.LayoutParams(-1,-1));detail=overlay;action.requestFocus();
    }
    void openMusic(String link){Intent i=link.isEmpty()?getPackageManager().getLaunchIntentForPackage("com.apple.android.music"):new Intent(Intent.ACTION_VIEW,Uri.parse(link)).setPackage("com.apple.android.music");if(i==null||i.resolveActivity(getPackageManager())==null)i=getPackageManager().getLeanbackLaunchIntentForPackage("com.spotify.tv.android");if(i!=null)Suggestions.start(this,i);else Toast.makeText(this,"Install a music player to start listening",Toast.LENGTH_SHORT).show();}
    void faceTime(){
        body.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xFF1C3B37,0xFF162C32,0xFF10202B}));
        if(tab.equals("Recents")){LinearLayout c=column(125);c.addView(text("Recents",36,true));empty(c,"No Recent Calls","Calls are not available on this device.");return;}
        FrameLayout art=new FrameLayout(this);art.setBackground(round(0x303CCB81,45));FrameLayout.LayoutParams ap=new FrameLayout.LayoutParams(u(270),u(270));ap.leftMargin=u(90);ap.topMargin=u(145);body.addView(art,ap);
        ImageView symbol=new ImageView(this);symbol.setImageBitmap(Glyphs.get("present",u(100),Color.WHITE));symbol.setImageDrawable(IconPack.layer(this,"facetime",true,u(230)));FrameLayout.LayoutParams sp=new FrameLayout.LayoutParams(u(230),u(138),Gravity.CENTER);art.addView(symbol,sp);
        LinearLayout info=new LinearLayout(this);info.setOrientation(1);info.addView(text("FaceTime",42,true));TextView headline=text("Together on the big screen.",24,true);headline.setPadding(0,u(16),0,u(22));info.addView(headline);TextView note=text("FaceTime calling requires an Apple TV 4K and a compatible iPhone or iPad.",17,false);note.setTextColor(TvStyle.SECONDARY);note.setLineSpacing(0,1.15f);info.addView(note);TextView available=text("This launcher includes the interface only.",15,false);available.setTextColor(0xFF8FAAA8);available.setPadding(0,u(18),0,u(25));info.addView(available);info.addView(button("Recents",()->selectTab("Recents")),new LinearLayout.LayoutParams(u(200),u(45)));
        FrameLayout.LayoutParams ip=new FrameLayout.LayoutParams(u(420),-2);ip.leftMargin=u(430);ip.topMargin=u(140);body.addView(info,ip);
    }
    void collection(){
        boolean fitness=screen.equals("fitness");load(backdrop,fitness?"fitness":"arcade",1920,false);
        if(tab.equals("Library")||tab.equals("Your Games")){
            body.setBackgroundColor(0xE8152131);LinearLayout c=column(115);c.addView(text(fitness?"Your Library":"Your Games",36,true));
            if(fitness){empty(c,"No Saved Workouts","Your workout library is empty.");return;}
            android.content.pm.PackageManager pm=getPackageManager();LinearLayout row=new LinearLayout(this);row.setClipChildren(false);int count=0;
            for(android.content.pm.ResolveInfo ri:pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER),0)){
                android.content.pm.ApplicationInfo app=ri.activityInfo.applicationInfo;if((app.flags&android.content.pm.ApplicationInfo.FLAG_IS_GAME)==0&&(android.os.Build.VERSION.SDK_INT<26||app.category!=android.content.pm.ApplicationInfo.CATEGORY_GAME))continue;
                TextView game=button(ri.loadLabel(pm).toString(),()->Suggestions.start(this,pm.getLeanbackLaunchIntentForPackage(app.packageName)));LinearLayout.LayoutParams gp=new LinearLayout.LayoutParams(u(250),u(70));gp.rightMargin=u(20);row.addView(game,gp);if(++count==3)break;
            }c.addView(row);if(count==0)empty(c,"Ready When You Are","Installed TV games will appear here.");return;
        }
        View scrim=new View(this);scrim.setBackground(new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{0xD9101B28,0x95101B28,0x12101B28}));body.addView(scrim,new FrameLayout.LayoutParams(-1,-1));
        if(fitness&&tab.equals("Explore")){
            LinearLayout c=column(118);c.addView(text("Explore",38,true));TextView sub=text("Make room for movement.",20,false);sub.setTextColor(TvStyle.SECONDARY);sub.setPadding(0,u(16),0,u(28));c.addView(sub);
            for(String category:new String[]{"Strength","Yoga","HIIT","Mindfulness"}){TextView choice=button(category,()->workoutCategory(category));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(u(340),u(48));lp.bottomMargin=u(12);c.addView(choice,lp);}return;
        }
        LinearLayout hero=new LinearLayout(this);hero.setOrientation(1);TextView brand=text(fitness?"FITNESS":"ARCADE",16,true);brand.setTextColor(0xFFE4EBD7);hero.addView(brand);
        TextView heading=text(fitness?"A little more\nevery day.":"A world of\nadventure.",43,true);heading.setPadding(0,u(14),0,u(16));hero.addView(heading);TextView description=text(fitness?"Movement. Strength. Mindfulness.":"Explore your next great game.",19,false);description.setTextColor(0xFFCFD8DC);hero.addView(description);
        LinearLayout.LayoutParams buttonLp=new LinearLayout.LayoutParams(u(210),u(46));buttonLp.topMargin=u(27);hero.addView(button(fitness?"Explore":"Your Games",()->selectTab(fitness?"Explore":"Your Games")),buttonLp);
        FrameLayout.LayoutParams hp=new FrameLayout.LayoutParams(u(430),-2);hp.leftMargin=u(52);hp.topMargin=u(145);body.addView(hero,hp);
    }
    void workoutCategory(String category){FrameLayout overlay=new FrameLayout(this);overlay.setBackgroundColor(0xFF172434);LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setPadding(u(65),u(100),u(65),u(60));c.addView(text(category,40,true));empty(c,"Make It a Habit","This launcher does not provide an Apple Fitness+ subscription or video workouts.");TextView back=button("Back to Explore",this::onBackPressed);LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(u(220),u(46));bp.topMargin=u(30);c.addView(back,bp);overlay.addView(c);root.addView(overlay,new FrameLayout.LayoutParams(-1,-1));detail=overlay;back.requestFocus();}
    void empty(LinearLayout c,String title,String subtitle){TextView h=text(title,25,true);h.setPadding(0,u(30),0,u(12));c.addView(h);TextView sub=text(subtitle,16,false);sub.setTextColor(0xFFBBC3CD);c.addView(sub);}
    TextView button(String title,Runnable action){TextView b=text(title,17,false);b.setGravity(Gravity.CENTER);b.setFocusable(true);b.setClickable(true);b.setBackground(round(0xFF323C4B,13));b.setOnFocusChangeListener((v,on)->{b.setBackground(round(on?Color.WHITE:0xFF323C4B,13));b.setTextColor(on?0xFF141821:Color.WHITE);b.animate().cancel();b.animate().scaleX(on?1.04f:1).scaleY(on?1.04f:1).setDuration(Motion.d(160)).setInterpolator(Motion.SETTLE).start();});b.setOnClickListener(v->{returnFocus=b;action.run();});return b;}
    public void onBackPressed(){if(detail!=null){root.removeView(detail);detail=null;if(returnFocus!=null)returnFocus.requestFocus();else tabs.getChildAt(0).requestFocus();}else super.onBackPressed();}
    public boolean dispatchKeyEvent(KeyEvent e){MainActivity.navSound(this,e);if(e.getAction()==KeyEvent.ACTION_DOWN&&e.getKeyCode()>=19&&e.getKeyCode()<=22)FocusCard.navigation(e.getKeyCode());if(detail!=null&&screen.equals("photos")&&e.getAction()==KeyEvent.ACTION_DOWN&&(e.getKeyCode()==21||e.getKeyCode()==22)){int n=photos.isEmpty()?5:photos.size();showPhoto((photoIndex+(e.getKeyCode()==22?1:-1)+n)%n);return true;}return super.dispatchKeyEvent(e)||Clicks.moveFocus(getWindow(),e);}
    public void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putString("tab",tab);}
    protected void onDestroy(){alive=false;generation++;io.shutdownNow();super.onDestroy();}
}
