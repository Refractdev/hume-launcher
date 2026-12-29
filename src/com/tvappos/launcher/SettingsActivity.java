package com.tvappos.launcher;

import android.app.Activity;
import android.content.*;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.*;
import android.os.Bundle;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.util.*;

/** Launcher-owned settings hierarchy with TV typography, focus rows and clear OS hand-offs. */
public class SettingsActivity extends Activity {
    FrameLayout root;
    final java.util.concurrent.ExecutorService io=java.util.concurrent.Executors.newSingleThreadExecutor();int renderGeneration;
    LinearLayout list;
    String section="root",restore="";
    final ArrayDeque<String> stack=new ArrayDeque<>();
    final Map<String,String> focusedRows=new HashMap<>();
    android.content.SharedPreferences prefs;
    int u(float value){return Ui.px(this,value);}
    protected void onCreate(Bundle state){super.onCreate(state);Clicks.init(this);Motion.init(this);section=getIntent().getStringExtra("section");if(section==null)section="root";if(state!=null){section=state.getString("section",section);String[] back=state.getStringArray("stack");if(back!=null)Collections.addAll(stack,back);restore=state.getString("focus","");Bundle rows=state.getBundle("rows");if(rows!=null)for(String key:rows.keySet())focusedRows.put(key,rows.getString(key,""));}}
    protected void onResume(){super.onResume();prefs=Profiles.homePrefs(this);render();}
    void go(String page){focusedRows.put(section,restore);stack.push(section);section=page;restore=focusedRows.getOrDefault(page,"");render();TvStyle.enter(list,true);}
    String heading(){switch(section){case "root":return "Settings";case "profiles":return "Profiles and\nAccounts";case "general":return "General";case "appearance":return "Appearance";case "video":return "Video and Audio";case "screensaver":return "Screen Saver";case "landscapes":return "Choose\nLandscapes";case "remotes":return "Remotes and\nDevices";case "apps":return "Apps";case "shelf":return "Top Shelf";case "network":return "Network";case "system":return "System";case "launcher":return "tvappOS";case "permissions":return "Permissions";default:return section.startsWith("profile:")?"Profile":"Settings";}}
    void render(){
        ++renderGeneration;
        root=TvStyle.frame(this);root.setBackground(TvStyle.backdrop(this));
        TextView title=TvStyle.text(this,heading().replace("\n"," "),27,"semibold");title.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams hp=new FrameLayout.LayoutParams(-1,u(50),Gravity.TOP);hp.topMargin=u(24);root.addView(title,hp);
        // The tvOS 26 Settings root uses a large square illustration beside the list.
        // Its size is estimated from a published tvOS 26 beta capture; subpages remain separate.
        FrameLayout illustration=TvStyle.frame(this);illustration.setBackground(TvStyle.rounded(this,0xFF46484A,section.equals("root")?66:38));
        FrameLayout.LayoutParams ip=section.equals("root")?new FrameLayout.LayoutParams(u(270),u(270),Gravity.LEFT|Gravity.TOP):new FrameLayout.LayoutParams(u(240),u(180),Gravity.LEFT|Gravity.CENTER_VERTICAL);ip.leftMargin=u(section.equals("root")?128:125);if(section.equals("root"))ip.topMargin=u(119);root.addView(illustration,ip);
        ImageView icon=new ImageView(this);icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        String glyph=section.equals("network")?"wifi":section.equals("video")?"audio":section.equals("screensaver")?"present":section.equals("remotes")?"controls":null;
        if(section.equals("profiles")||section.startsWith("profile:"))icon.setImageBitmap(Profiles.avatar(this,illustratedProfile(),u(150)));
        else if(glyph!=null)icon.setImageBitmap(Glyphs.get(glyph,u(120),0xFFD9DADC));
        else if(section.equals("root")){android.graphics.drawable.Drawable mark=IconPack.layer(this,"apple-tv",true,u(160));if(mark==null)mark=IconPack.artwork(this,"apple-tv",u(160));icon.setImageDrawable(mark);icon.setColorFilter(0xFF161719,android.graphics.PorterDuff.Mode.SRC_IN);}
        else icon.setImageDrawable(IconPack.artwork(this,"settings",u(160)));
        FrameLayout.LayoutParams picture=new FrameLayout.LayoutParams(u(160),u(96),Gravity.CENTER);illustration.addView(icon,picture);
        String explanation=description();if(!explanation.isEmpty()){TextView note=TvStyle.text(this,explanation,14,"regular");note.setTextColor(TvStyle.SECONDARY);note.setGravity(Gravity.CENTER);FrameLayout.LayoutParams np=new FrameLayout.LayoutParams(u(360),-2,Gravity.LEFT|Gravity.BOTTOM);np.leftMargin=u(65);np.bottomMargin=u(48);root.addView(note,np);}
        ScrollView scroll=new ScrollView(this);scroll.setVerticalScrollBarEnabled(false);scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);scroll.setClipChildren(false);scroll.setClipToPadding(false);scroll.setPadding(u(8),u(8),u(8),u(12));
        FrameLayout.LayoutParams sp=new FrameLayout.LayoutParams(u(400),u(440),Gravity.RIGHT|Gravity.TOP);sp.rightMargin=u(40);sp.topMargin=u(78);root.addView(scroll,sp);
        list=new LinearLayout(this);list.setOrientation(1);list.setClipChildren(false);scroll.addView(list);contents();TvStyle.showCanvas(this,root);Clicks.quiet(root);
        View found=restore.isEmpty()?null:list.findViewWithTag(restore);if(found!=null)found.requestFocus();else for(int i=0;i<list.getChildCount();i++)if(list.getChildAt(i).isFocusable()){list.getChildAt(i).requestFocus();break;}
    }
    String headingFor(String page){String prior=section;section=page;String title=heading();section=prior;return title;}
    String descriptionFor(String page){String prior=section;section=page;String text=description();section=prior;return text;}
    View navItem(String label,String target,String active){boolean selected=target.equals(active);TextView item=TvStyle.text(this,label,15,"medium");item.setGravity(Gravity.CENTER_VERTICAL);item.setPadding(u(15),0,u(8),0);item.setSingleLine(true);item.setEllipsize(android.text.TextUtils.TruncateAt.END);item.setFocusable(true);item.setClickable(true);item.setBackground(TvStyle.rounded(this,selected?0x42FFFFFF:Color.TRANSPARENT,13));TvStyle.Focus motion=new TvStyle.Focus(item,1.035f);item.setTextColor(selected?Color.WHITE:0xFFD4D5D8);item.setOnFocusChangeListener((v,on)->{item.setBackground(TvStyle.rounded(this,on?0xFFF6F6F7:selected?0x42FFFFFF:Color.TRANSPARENT,13));item.setTextColor(on?0xFF191A1D:0xFFD4D5D8);motion.set(on);});item.setOnClickListener(v->{focusedRows.put(section,restore);stack.clear();restore=focusedRows.getOrDefault(target,"");section=target;render();});return item;}
    boolean onBackFromHeader(){onBackPressed();return true;}
    Profiles.Profile illustratedProfile(){
        if(section.startsWith("profile:")){String id=section.substring(8);for(Profiles.Profile profile:Profiles.list(this))if(profile.id.equals(id))return profile;}
        return Profiles.current(this);
    }
    String description(){switch(section){case "root":return "";case "profiles":return "Each profile has its own Home Screen, favourites and photos.";case "apps":return "Choose what appears on Home and how apps open.";case "shelf":return "Artwork follows the app selected in the first row.";case "screensaver":return "Landscapes, local photos and optional downloaded NASA footage.";case "video":return "Display and sound controls use your TV’s actual capabilities.";case "permissions":return "Optional access is requested only for the feature you choose.";default:return "";}}
    void contents(){
        if(section.startsWith("profile:")){profile(section.substring(8));return;}
        switch(section){
            case "root":
                row("General","",()->go("general"));row("Profiles and Accounts",Profiles.current(this).name,()->go("profiles"));row("Video and Audio","",()->go("video"));row("Screen Saver","",()->go("screensaver"));row("Remotes and Devices","",()->go("remotes"));row("Apps","",()->go("apps"));row("Network",network(),()->go("network"));row("System","",()->go("system"));row("tvappOS","",()->go("launcher"));break;
            case "profiles":
                group("PROFILES");for(Profiles.Profile p:Profiles.list(this))row(Profiles.initials(p.name)+"  "+p.name,p.id.equals(Profiles.current(this).id)?"Current":"",()->go("profile:"+p.id));
                if(Profiles.canAdd(this))row("Add Profile","",()->name("New Profile","",value->{Profiles.add(this,value);render();}));
                toggle("Who’s Watching on Wake",Profiles.askOnWake(this),()->Profiles.setAskOnWake(this,!Profiles.askOnWake(this)));break;
            case "general":
                row("Appearance","",()->go("appearance"));row("Navigation Sounds",Clicks.enabled(this)?"On":"Off",()->{Clicks.setEnabled(this,!Clicks.enabled(this));render();});row("Motion",Motion.NAMES[Motion.level()],()->{Motion.cycle(this);render();});break;
            case "launcher":
                row("Home App",Perms.isDefaultHome(this)?"tvappOS":"Choose",()->Perms.requestDefaultHome(this));row("Home Button",PowerService.HomeButton.enabled(this)?"On":"Off",()->{boolean on=!PowerService.HomeButton.enabled(this);PowerService.HomeButton.setEnabled(this,on);if(on&&!Perms.hasAccessibility(this))Perms.requestAccessibility(this,"Return to tvappOS when you press Home.");render();});
                row("Startup App",Startup.label(this),this::startup);row("Run Setup Again","",()->startActivity(new Intent(this,SetupActivity.class)));row("Permissions","",()->go("permissions"));break;
            case "appearance":
                toggle("Large Icons",prefs.getBoolean("large_icons",false),()->prefs.edit().putBoolean("large_icons",!prefs.getBoolean("large_icons",false)).apply());
                toggle("Reduce Transparency",prefs.getBoolean("reduce_transparency",false),()->prefs.edit().putBoolean("reduce_transparency",!prefs.getBoolean("reduce_transparency",false)).apply());
                String wallpaper=prefs.getString("wallpaper","landscape-0");row("Wallpaper",wallpaperLabel(wallpaper),()->TvDialog.choose(this,"Choose Wallpaper",new String[]{"Aerial 1","Aerial 2","Aerial 3","Aerial 4","Aerial 5","Dark","Light"},which->{prefs.edit().putString("wallpaper",which<5?"landscape-"+which:which==5?"dark":"light").apply();render();}));break;
            case "video":
                android.graphics.Point screen=Ui.screen(this);row("Resolution",screen.x+" × "+screen.y,()->system(Settings.ACTION_DISPLAY_SETTINGS));row("Audio Output","Configure",()->system(Settings.ACTION_SOUND_SETTINGS));row("Subtitles and Captioning","",()->system(Settings.ACTION_CAPTIONING_SETTINGS));break;
            case "screensaver":
                row("Start After",getSharedPreferences("screensaver",0).getInt("idle_minutes",5)==0?"Off":getSharedPreferences("screensaver",0).getInt("idle_minutes",5)+" min",()->TvDialog.choose(this,"Start After",new String[]{"Off","2 min","5 min","10 min","15 min","30 min"},which->{int[] minutes={0,2,5,10,15,30};getSharedPreferences("screensaver",0).edit().putInt("idle_minutes",minutes[which]).apply();render();}));
                row("Choose Screen Savers","",()->startActivity(new Intent(this,ScreenSaverPickerActivity.class)));row("Preview","",()->startActivity(new Intent(this,ScreenSaverActivity.class)));
                toggle("Show Clock",getSharedPreferences("screensaver",0).getBoolean("clock",true),()->getSharedPreferences("screensaver",0).edit().putBoolean("clock",!getSharedPreferences("screensaver",0).getBoolean("clock",true)).apply());
                row("Source",getSharedPreferences("screensaver",0).getBoolean("photos",false)?"Your Photos":"Landscapes",()->{boolean next=!getSharedPreferences("screensaver",0).getBoolean("photos",false);getSharedPreferences("screensaver",0).edit().putBoolean("photos",next).apply();render();});row("System Screen Saver","Configure",()->system("android.settings.DREAM_SETTINGS"));break;
            case "landscapes":
                String[] names={"Northern Light","Blue Horizons","Into the Mountains","A Different Perspective","Quiet Places"};for(int i=0;i<5;i++){final int n=i;row(names[i],getSharedPreferences("screensaver",0).getInt("landscape",0)==n?"✓":"",()->{getSharedPreferences("screensaver",0).edit().putInt("landscape",n).apply();render();});}break;
            case "remotes":
                row("Bluetooth","Pair or Configure",()->system(Settings.ACTION_BLUETOOTH_SETTINGS));row("Keyboard Settings","",()->system(Settings.ACTION_INPUT_METHOD_SETTINGS));group("CONNECTED DEVICES");for(int id:InputDevice.getDeviceIds()){InputDevice d=InputDevice.getDevice(id);if(d!=null&&!d.isVirtual())info(d.getName(),"");}break;
            case "apps":
                row("Apps on Home",HomeCatalog.hidden(this).size()+" hidden",()->startActivity(new Intent(this,AppVisibilityActivity.class)));row("Top Shelf","",()->go("shelf"));row("Search Movies and Shows",Search.titlesEnabled(this)?"On":"Off",()->{Search.prefs(this).edit().putBoolean(Search.K_TITLES,!Search.titlesEnabled(this)).apply();render();});row("Manage Installed Apps","",()->system(Settings.ACTION_APPLICATION_SETTINGS));row("App Store","Play Store",()->{Intent i=getPackageManager().getLeanbackLaunchIntentForPackage("com.android.vending");if(i==null)i=getPackageManager().getLaunchIntentForPackage("com.android.vending");if(i!=null)open(i);else toast("Play Store is unavailable on this TV");});break;
            case "shelf":
                group("TOP SHELF");toggle("Rotate Artwork",prefs.getBoolean("shelf_rotate",true),()->prefs.edit().putBoolean("shelf_rotate",!prefs.getBoolean("shelf_rotate",true)).apply());
                toggle("Continue Watching",prefs.getBoolean("app_rows",true),()->{AppRows.setEnabled(this,!prefs.getBoolean("app_rows",true));if(prefs.getBoolean("app_rows",true)&&!WatchNext.granted(this))Perms.requestTvListings(this);});
                info("Artwork follows the selected app.","");break;
            case "network":
                info("Connection",network());try{ConnectivityManager cm=getSystemService(ConnectivityManager.class);LinkProperties link=cm.getLinkProperties(cm.getActiveNetwork());if(link!=null)for(LinkAddress address:link.getLinkAddresses())info("IP Address",address.getAddress().getHostAddress());}catch(Exception ignored){}
                row("Wi-Fi","Configure",()->system(Settings.ACTION_WIFI_SETTINGS));row("Network Settings","",()->system(Settings.ACTION_WIRELESS_SETTINGS));break;
            case "system":
                info("Name","tvappOS Launcher");try{info("Version",getPackageManager().getPackageInfo(getPackageName(),0).versionName);}catch(Exception ignored){}
                row("Permissions","",()->go("permissions"));row("Storage","",()->system(Settings.ACTION_INTERNAL_STORAGE_SETTINGS));row("System Update","",()->system("android.settings.SYSTEM_UPDATE_SETTINGS"));row("Device Settings","",()->system(Settings.ACTION_SETTINGS));
                row("Restart Launcher","",()->{Intent i=new Intent(this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK);startActivity(i);finish();});break;
            case "permissions":
                row("Sleep and Power",SleepReceiver.canSleep(this)?"Allowed":"Set Up",()->Perms.requestAdmin(this));row("TV App Artwork",WatchNext.granted(this)?"Allowed":"Set Up",()->Perms.requestTvListings(this));row("Do Not Disturb and Media",MediaWatchService.granted(this)?"Allowed":"Set Up",()->Perms.requestListener(this));row("Home Button",Perms.hasAccessibility(this)?"Allowed":"Set Up",()->Perms.requestAccessibility(this,"Use the Home button to return to your launcher."));break;
        }
    }
    void profile(String id){Profiles.Profile current=null;for(Profiles.Profile p:Profiles.list(this))if(p.id.equals(id))current=p;if(current==null){section="profiles";return;}final Profiles.Profile p=current;
        row("Switch to "+p.name,"",()->{Profiles.setCurrent(this,id);prefs=Profiles.homePrefs(this);section="profiles";render();});row("Name",p.name,()->name("Profile Name",p.name,value->{p.name=value;Profiles.update(this,p);render();}));
        row("Avatar",Profiles.COLOR_NAMES[Math.floorMod(p.color,Profiles.COLORS.length)],()->TvDialog.choose(this,"Choose Avatar",Profiles.COLOR_NAMES,which->{p.color=which;Profiles.update(this,p);render();}));
        if(Profiles.list(this).size()>1)row("Remove Profile","",()->TvDialog.confirm(this,"Remove "+p.name+"?","This removes this profile’s launcher layout and photo list.","Remove",()->{Profiles.delete(this,id);section="profiles";render();}));
    }
    String wallpaperLabel(String value){if(value.startsWith("landscape-")){try{return "Aerial "+(Integer.parseInt(value.substring(10))+1);}catch(Exception ignored){}}return value.equals("light")?"Light":"Dark";}
    void startup(){List<String[]> apps=Startup.apps(this);List<String> names=new ArrayList<>();names.add("Home Screen");for(String[] entry:apps)names.add(entry[1]);TvDialog.choose(this,"Startup App",names.toArray(new String[0]),w->{if(w==0)Startup.set(this,"","Home Screen");else Startup.set(this,"app:"+apps.get(w-1)[0],apps.get(w-1)[1]);render();});}
    void group(String label){TextView t=TvStyle.text(this,label,12,"semibold");t.setTextColor(TvStyle.SECONDARY);t.setPadding(u(16),u(20),0,u(12));list.addView(t);}
    void row(String title,String value,Runnable action){
        TvStyle.Row row=new TvStyle.Row(this,title,value,action);row.focused=()->restore=title;LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,u(37));lp.bottomMargin=u(4);list.addView(row,lp);
    }
    void info(String title,String value){TextView t=TvStyle.text(this,title+"\n"+value,15,"regular");t.setTextColor(TvStyle.SECONDARY);t.setPadding(u(18),u(12),u(18),u(12));list.addView(t);}
    void toggle(String label,boolean enabled,Runnable toggle){row(label,enabled?"On":"Off",()->{toggle.run();render();});}
    String network(){try{ConnectivityManager cm=getSystemService(ConnectivityManager.class);NetworkCapabilities caps=cm.getNetworkCapabilities(cm.getActiveNetwork());if(caps==null)return "Not Connected";return caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)?"Ethernet":caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)?"Wi-Fi":"Connected";}catch(Exception e){return "Unavailable";}}
    void name(String title,String value,java.util.function.Consumer<String> result){TvDialog.name(this,title,value,result);}
    void system(String action){open(new Intent(action));}
    void open(Intent intent){if(intent==null||!Suggestions.start(this,intent))toast("This setting is unavailable on this TV");}
    void toast(String text){TvDialog.confirm(this,"Unavailable",text,"Done",()->{});}
    public void onBackPressed(){if(!stack.isEmpty()){section=stack.pop();restore=focusedRows.getOrDefault(section,"");render();}else if(!section.equals("root")){section="root";restore=focusedRows.getOrDefault(section,"");render();}else finish();}
    public boolean dispatchKeyEvent(KeyEvent e){MainActivity.navSound(this,e);return super.dispatchKeyEvent(e)||Clicks.moveFocus(getWindow(),e);}
    protected void onDestroy(){renderGeneration++;io.shutdownNow();super.onDestroy();}
    protected void onSaveInstanceState(Bundle state){super.onSaveInstanceState(state);state.putString("section",section);state.putString("focus",restore);state.putStringArray("stack",stack.toArray(new String[0]));Bundle rows=new Bundle();for(Map.Entry<String,String> item:focusedRows.entrySet())rows.putString(item.getKey(),item.getValue());state.putBundle("rows",rows);}
}
