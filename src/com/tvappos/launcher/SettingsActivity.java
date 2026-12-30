package com.tvappos.launcher;

import android.app.Activity;
import android.app.Dialog;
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
    LinearLayout list;
    String section="root",restore="";
    final ArrayDeque<String> stack=new ArrayDeque<>();
    final Map<String,String> focusedRows=new HashMap<>();
    android.content.SharedPreferences prefs;
    int u(float value){return Ui.px(this,value);}
    protected void onCreate(Bundle state){super.onCreate(state);Clicks.init(this);Motion.init(this);section=getIntent().getStringExtra("section");if(section==null)section="root";if(state!=null){section=state.getString("section",section);String[] back=state.getStringArray("stack");if(back!=null)Collections.addAll(stack,back);restore=state.getString("focus","");Bundle rows=state.getBundle("rows");if(rows!=null)for(String key:rows.keySet())focusedRows.put(key,rows.getString(key,""));}}
    protected void onResume(){super.onResume();prefs=Profiles.homePrefs(this);render();}
    void go(String page){focusedRows.put(section,restore);stack.push(section);section=page;restore=focusedRows.getOrDefault(page,"");render();TvStyle.enter(list,true);}
    String heading(){switch(section){case "root":return "Settings";case "profiles":return "Profiles and\nAccounts";case "general":return "General";case "appearance":return "Appearance";case "video":return "Video and Audio";case "screensaver":return "Screen Saver";case "landscapes":return "Choose\nLandscapes";case "airplay":return "AirPlay and Apple Home";case "remotes":return "Remotes and\nDevices";case "apps":return "Apps";case "shelf":return "Top Shelf";case "network":return "Network";case "system":return "System";case "launcher":return "tvappOS";case "permissions":return "Permissions";default:return section.startsWith("profile:")?"Profile":"Settings";}}
    void render(){
        root=TvStyle.frame(this);ShellBackdrop.apply(this,root,0x6C15191F);
        TextView title=TvStyle.text(this,heading().replace("\n"," "),30,"display");
        title.setMaxLines(2);
        title.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams headingBox=new FrameLayout.LayoutParams(-1,-2,Gravity.TOP|Gravity.CENTER_HORIZONTAL);
        headingBox.topMargin=u(30);root.addView(title,headingBox);

        FrameLayout illustration=new FrameLayout(this);
        illustration.setBackground(TvStyle.rounded(this,0xFF55565A,38));
        ImageView glyph=new ImageView(this);
        glyph.setImageResource(R.drawable.apple_tv_settings_mark);
        glyph.setScaleType(ImageView.ScaleType.FIT_CENTER);
        FrameLayout.LayoutParams symbolBox=new FrameLayout.LayoutParams(u(105),u(105),Gravity.CENTER);
        illustration.addView(glyph,symbolBox);
        FrameLayout.LayoutParams artBox=new FrameLayout.LayoutParams(u(270),u(270));
        artBox.leftMargin=u(128);artBox.topMargin=u(120);root.addView(illustration,artBox);

        String explanation=description();
        if(!explanation.isEmpty()){
            TextView note=TvStyle.text(this,explanation,15,"regular");
            note.setTextColor(ShellStyle.SECONDARY);
            note.setGravity(Gravity.CENTER);
            FrameLayout.LayoutParams noteBox=new FrameLayout.LayoutParams(u(350),-2);
            noteBox.leftMargin=u(60);noteBox.topMargin=u(418);root.addView(note,noteBox);
        }

        ScrollView scroll=new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.setClipToPadding(false);
        scroll.setClipChildren(false);
        scroll.setPadding(u(7),u(7),u(7),u(12));
        FrameLayout.LayoutParams sp=new FrameLayout.LayoutParams(u(390),u(440),Gravity.RIGHT|Gravity.TOP);
        sp.rightMargin=u(42);sp.topMargin=u(92);root.addView(scroll,sp);
        list=new LinearLayout(this);list.setOrientation(1);list.setClipChildren(false);scroll.addView(list);contents();TvStyle.showCanvas(this,root);Clicks.quiet(root);
        View found=restore.isEmpty()?null:list.findViewWithTag(restore);if(found!=null)found.requestFocus();else for(int i=0;i<list.getChildCount();i++)if(list.getChildAt(i).isFocusable()){list.getChildAt(i).requestFocus();break;}
    }
    String description(){switch(section){case "root":return "";case "profiles":return "Each profile has its own Home Screen, favourites and photos.";case "apps":return "Choose what appears on Home and how apps open.";case "shelf":return "Artwork follows the app selected in the first row.";case "screensaver":return "Landscapes, local photos and optional downloaded NASA footage.";case "video":return "Display and sound controls use your TV’s actual capabilities.";case "airplay":return "Apple Home and AirPlay need compatible Apple hardware.";case "permissions":return "Optional access is requested only for the feature you choose.";default:return "";}}
    void contents(){
        if(section.startsWith("profile:")){profile(section.substring(8));return;}
        switch(section){
            case "root":
                row("General","",()->go("general"));row("Users and Accounts",Profiles.current(this).name,()->go("profiles"));row("Video and Audio","",()->go("video"));row("Screen Saver","",()->go("screensaver"));row("AirPlay and Apple Home","",()->go("airplay"));row("Remotes and Devices","",()->go("remotes"));row("Accessibility","",()->system(Settings.ACTION_ACCESSIBILITY_SETTINGS));row("Apps","",()->go("apps"));row("Network",network(),()->go("network"));row("System","",()->go("system"));break;
            case "profiles":
                group("PROFILES");for(Profiles.Profile p:Profiles.list(this))row(Profiles.initials(p.name)+"  "+p.name,p.id.equals(Profiles.current(this).id)?"Current":"",()->go("profile:"+p.id));
                if(Profiles.canAdd(this))row("Add Profile","",()->name("New Profile","",value->{Profiles.add(this,value);render();}));
                toggle("Who’s Watching on Wake",Profiles.askOnWake(this),()->Profiles.setAskOnWake(this,!Profiles.askOnWake(this)));break;
            case "general":
                row("About","",()->system(Settings.ACTION_DEVICE_INFO_SETTINGS));
                row("Appearance","",()->go("appearance"));
                row("Sleep After",sleepAfterLabel(),this::sleepAfter);
                row("Restrictions","",this::restrictions);
                row("Privacy & Security","",()->open(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,android.net.Uri.parse("package:"+getPackageName()))));
                row("Legal & Regulatory","",()->system("android.settings.SHOW_REGULATORY_INFO"));
                group("LANGUAGE & REGION");
                row("Language",java.util.Locale.getDefault().getDisplayLanguage(java.util.Locale.getDefault()),()->system(Settings.ACTION_LOCALE_SETTINGS));
                row("Keyboard Layout","System",()->system(Settings.ACTION_INPUT_METHOD_SETTINGS));
                row("Dictation",getPackageManager().hasSystemFeature("android.hardware.microphone")?"Available":"Unavailable",()->system("android.settings.VOICE_INPUT_SETTINGS"));
                row("Region",region(),()->system(Settings.ACTION_LOCALE_SETTINGS));
                group("USAGE");
                row("Manage Storage","",()->system(Settings.ACTION_INTERNAL_STORAGE_SETTINGS));
                row("Background App Activity","Android Settings",()->open(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,android.net.Uri.parse("package:"+getPackageName()))));
                group("DATE & TIME");
                row("Set Automatically",automaticTime()?"On":"Off",()->system(Settings.ACTION_DATE_SETTINGS));
                row("Time Zone",java.util.TimeZone.getDefault().getID(),()->system(Settings.ACTION_DATE_SETTINGS));
                row("Time Format",android.text.format.DateFormat.is24HourFormat(this)?"24 Hour":"12 Hour",()->system(Settings.ACTION_DATE_SETTINGS));
                break;
            case "launcher":
                row("Home App",Perms.isDefaultHome(this)?"tvappOS":"Choose",()->Perms.requestDefaultHome(this));row("Home Button",PowerService.HomeButton.enabled(this)?"On":"Off",()->{boolean on=!PowerService.HomeButton.enabled(this);PowerService.HomeButton.setEnabled(this,on);if(on&&!Perms.hasAccessibility(this))Perms.requestAccessibility(this,"Return to tvappOS when you press Home.");render();});
                row("Startup App",Startup.label(this),this::startup);row("Motion",Motion.NAMES[Motion.level()],()->{Motion.cycle(this);render();});row("Navigation Sounds",Clicks.enabled(this)?"On":"Off",()->{Clicks.setEnabled(this,!Clicks.enabled(this));render();});row("Run Setup Again","",()->startActivity(new Intent(this,SetupActivity.class)));row("Permissions","",()->go("permissions"));
                row("Movie Database",Tmdb.token(this).isEmpty()?"Off":"On",this::movieDatabase);break;
            case "appearance":
                toggle("Large Icons",prefs.getBoolean("large_icons",false),()->prefs.edit().putBoolean("large_icons",!prefs.getBoolean("large_icons",false)).apply());
                toggle("Reduce Transparency",prefs.getBoolean("reduce_transparency",false),()->prefs.edit().putBoolean("reduce_transparency",!prefs.getBoolean("reduce_transparency",false)).apply());
                String wallpaper=prefs.getString("wallpaper","landscape-0");row("Wallpaper",wallpaperLabel(wallpaper),()->TvDialog.choose(this,"Choose Wallpaper",new String[]{"Landscape 1","Landscape 2","Landscape 3","Landscape 4","Landscape 5","Mountain at Sunset","Dark","Light"},which->{String selected=which<5?"landscape-"+which:which==5?"fiery-mountain-reflections-at-sunset-ol-3840x2400.jpg":which==6?"dark":"light";prefs.edit().putString("wallpaper",selected).apply();render();}));break;
            case "video":
                android.graphics.Point screen=Ui.screen(this);row("Resolution",screen.x+" × "+screen.y,()->system(Settings.ACTION_DISPLAY_SETTINGS));row("Audio Output","Configure",()->system(Settings.ACTION_SOUND_SETTINGS));row("Subtitles and Captioning","",()->system(Settings.ACTION_CAPTIONING_SETTINGS));break;
            case "airplay":
                group("AIRPLAY");info("AirPlay","Unavailable on Android TV.");row("Cast and Connected Displays","Configure",()->system("android.settings.CAST_SETTINGS"));
                group("APPLE HOME");info("Home Accessories","Apple Home requires a compatible Apple TV or Home hub.");break;
            case "screensaver":
                row("Start After",getSharedPreferences("screensaver",0).getInt("idle_minutes",5)==0?"Off":getSharedPreferences("screensaver",0).getInt("idle_minutes",5)+" min",()->TvDialog.choose(this,"Start After",new String[]{"Off","2 min","5 min","10 min","15 min","30 min"},which->{int[] minutes={0,2,5,10,15,30};getSharedPreferences("screensaver",0).edit().putInt("idle_minutes",minutes[which]).apply();render();}));
                row("Choose Screen Savers","",()->startActivity(new Intent(this,ScreenSaverPickerActivity.class)));row("Preview","",()->startActivity(new Intent(this,ScreenSaverActivity.class)));
                toggle("Show Clock",getSharedPreferences("screensaver",0).getBoolean("clock",true),()->getSharedPreferences("screensaver",0).edit().putBoolean("clock",!getSharedPreferences("screensaver",0).getBoolean("clock",true)).apply());
                row("Source",getSharedPreferences("screensaver",0).getBoolean("photos",false)?"Your Photos":"Landscapes",()->{boolean next=!getSharedPreferences("screensaver",0).getBoolean("photos",false);getSharedPreferences("screensaver",0).edit().putBoolean("photos",next).apply();render();});row("System Screen Saver","Configure",()->system("android.settings.DREAM_SETTINGS"));break;
            case "landscapes":
                for(int i=0;i<ScreenSaverMedia.LANDSCAPE_NAMES.length;i++){final int n=i;row(ScreenSaverMedia.LANDSCAPE_NAMES[i],getSharedPreferences("screensaver",0).getInt("landscape",0)==n?"✓":"",()->{getSharedPreferences("screensaver",0).edit().putInt("landscape",n).apply();render();});}break;
            case "remotes":
                row("Bluetooth","Pair or Configure",()->system(Settings.ACTION_BLUETOOTH_SETTINGS));row("Keyboard Settings","",()->system(Settings.ACTION_INPUT_METHOD_SETTINGS));group("CONNECTED DEVICES");for(int id:InputDevice.getDeviceIds()){InputDevice d=InputDevice.getDevice(id);if(d!=null&&!d.isVirtual())info(d.getName(),"");}break;
            case "apps":
                row("Apps on Home",HomeCatalog.hidden(this).size()+" hidden",()->startActivity(new Intent(this,AppVisibilityActivity.class)));row("Top Shelf","",()->go("shelf"));row("Search Movies and Shows",Search.titlesEnabled(this)?"On":"Off",()->{Search.prefs(this).edit().putBoolean(Search.K_TITLES,!Search.titlesEnabled(this)).apply();render();});row("Manage Installed Apps","",()->system(Settings.ACTION_APPLICATION_SETTINGS));row("App Store","Play Store",()->{Intent i=getPackageManager().getLeanbackLaunchIntentForPackage("com.android.vending");if(i==null)i=getPackageManager().getLaunchIntentForPackage("com.android.vending");if(i!=null)open(i);else toast("Play Store is unavailable on this TV");});row("Launcher Settings","",()->go("launcher"));break;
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
    String wallpaperLabel(String value){if(value.startsWith("landscape-")){try{return "Landscape "+(Integer.parseInt(value.substring(10))+1);}catch(Exception ignored){}}if(value.endsWith(".jpg"))return "Mountain at Sunset";return value.equals("light")?"Light":"Dark";}
    String sleepAfterLabel(){int minutes=SleepReceiver.timerLeft(this);return minutes>0?minutes+" min":"Never";}
    void sleepAfter(){String[] labels={"Never","15 minutes","30 minutes","1 hour","2 hours"};int[] minutes={0,15,30,60,120};TvDialog.choose(this,"Sleep After",labels,which->{if(minutes[which]>0&&!SleepReceiver.canSleep(this)){Perms.requestAdmin(this);return;}SleepReceiver.setTimer(this,minutes[which]);render();});}
    void restrictions(){TvDialog.confirm(this,"Restrictions Unavailable","Android TV does not expose tvOS Restrictions controls to launcher apps. Use the parental controls provided by this TV.","Done",()->{});}
    String region(){String country=java.util.Locale.getDefault().getDisplayCountry(java.util.Locale.getDefault());return country.isEmpty()?"System":country;}
    boolean automaticTime(){try{return android.provider.Settings.Global.getInt(getContentResolver(),android.provider.Settings.Global.AUTO_TIME,0)==1;}catch(Exception ignored){return false;}}
    void startup(){List<String[]> apps=Startup.apps(this);List<String> names=new ArrayList<>();names.add("Home Screen");for(String[] entry:apps)names.add(entry[1]);TvDialog.choose(this,"Startup App",names.toArray(new String[0]),w->{if(w==0)Startup.set(this,"","Home Screen");else Startup.set(this,"app:"+apps.get(w-1)[0],apps.get(w-1)[1]);render();});}
    void group(String label){TextView t=TvStyle.text(this,label,12,"semibold");t.setTextColor(TvStyle.SECONDARY);t.setPadding(u(16),u(20),0,u(12));list.addView(t);}
    void row(String title,String value,Runnable action){
        boolean navigable=section.equals("root")||value.isEmpty()||value.equals("Configure")||value.equals("Choose")||value.equals("Pair or Configure")
                ||title.equals("Startup App")||title.equals("Wallpaper")||title.equals("Start After")||title.equals("Sleep After")
                ||title.equals("Source")||title.equals("Avatar")||title.equals("Name")||title.equals("Language")
                ||title.equals("Keyboard Layout")||title.equals("Dictation")||title.equals("Region")
                ||title.equals("Background App Activity")||title.equals("Set Automatically")||title.equals("Time Zone")
                ||title.equals("Time Format")||title.equals("Manage Storage")||title.equals("Apps on Home")
                ||title.equals("Home App")||title.equals("Movie Database")
                ||title.equals("System Screen Saver")||title.equals("Resolution")||title.equals("Audio Output")
                ||title.equals("Subtitles and Captioning")||title.equals("Wi-Fi")||title.equals("System Update")
                ||title.equals("Sleep and Power")||title.equals("TV App Artwork")||title.equals("Do Not Disturb and Media");
        ShellStyle.PreferenceRow row=new ShellStyle.PreferenceRow(this,title,value,navigable);
        row.setOnClickListener(view->action.run());
        row.setFocusObserver((view,focused)->{if(focused)restore=title;});
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,u(section.equals("root")?34:31));
        lp.bottomMargin=u(section.equals("root")?6:5);list.addView(row,lp);
    }
    void info(String title,String value){TextView t=TvStyle.text(this,title+"\n"+value,15,"regular");t.setTextColor(TvStyle.SECONDARY);t.setPadding(u(18),u(12),u(18),u(12));list.addView(t);}
    void toggle(String label,boolean enabled,Runnable toggle){row(label,enabled?"On":"Off",()->{toggle.run();render();});}
    void movieDatabase(){
        Dialog dialog=new TvDialog.SurfaceDialog(this);
        LinearLayout content=TvDialog.content(this,dialog,"Movie Database",Tmdb.ATTRIBUTION);
        ImageView logo=new ImageView(this);
        logo.setImageResource(R.drawable.tmdb_attribution);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        logo.setContentDescription("TMDB");
        content.addView(logo,new LinearLayout.LayoutParams(-1,u(38)));
        EditText input=new EditText(this);
        input.setSingleLine(true);
        input.setHint(Texts.get(this,"TMDB API key or read access token"));
        input.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        input.setSaveEnabled(false);
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(ShellStyle.SECONDARY);
        content.addView(input,new LinearLayout.LayoutParams(-1,u(52)));
        TvDialog.action(this,content,"Save",()->{
            String value=input.getText().toString().trim();
            if(!Tmdb.validCredential(value)){input.setError(Texts.get(this,"Enter a TMDB API key or read access token"));return;}
            Tmdb.saveToken(this,value);
            Search.prefs(this).edit().putBoolean(Search.K_TITLES,true).apply();
            dialog.dismiss();render();
        });
        if(!Tmdb.token(this).isEmpty())TvDialog.action(this,content,"Disconnect",()->{Tmdb.saveToken(this,"");dialog.dismiss();render();});
        TvDialog.action(this,content,"Cancel",dialog::dismiss);
        TvDialog.show(this,dialog,content);
        dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        input.requestFocus();
    }
    String network(){try{ConnectivityManager cm=getSystemService(ConnectivityManager.class);NetworkCapabilities caps=cm.getNetworkCapabilities(cm.getActiveNetwork());if(caps==null)return "Not Connected";return caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)?"Ethernet":caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)?"Wi-Fi":"Connected";}catch(Exception e){return "Unavailable";}}
    void name(String title,String value,java.util.function.Consumer<String> result){TvDialog.name(this,title,value,result);}
    void system(String action){open(new Intent(action));}
    void open(Intent intent){if(intent==null||!Suggestions.start(this,intent))toast("This setting is unavailable on this TV");}
    void toast(String text){TvDialog.confirm(this,"Unavailable",text,"Done",()->{});}
    public void onBackPressed(){if(!stack.isEmpty()){section=stack.pop();restore=focusedRows.getOrDefault(section,"");render();TvStyle.enter(list,false);}else if(!section.equals("root")){section="root";restore=focusedRows.getOrDefault(section,"");render();TvStyle.enter(list,false);}else finish();}
    public boolean dispatchKeyEvent(KeyEvent e){MainActivity.navSound(this,e);return super.dispatchKeyEvent(e)||Clicks.moveFocus(getWindow(),e);}
    protected void onSaveInstanceState(Bundle state){super.onSaveInstanceState(state);state.putString("section",section);state.putString("focus",restore);state.putStringArray("stack",stack.toArray(new String[0]));Bundle rows=new Bundle();for(Map.Entry<String,String> item:focusedRows.entrySet())rows.putString(item.getKey(),item.getValue());state.putBundle("rows",rows);}
}
