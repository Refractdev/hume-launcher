package com.petrobot.hume;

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
    LinearLayout list;
    String section="root",restore="";
    final ArrayDeque<String> stack=new ArrayDeque<>();
    android.content.SharedPreferences prefs;
    int u(float value){return Ui.px(this,value);}
    protected void onCreate(Bundle state){super.onCreate(state);Clicks.init(this);Motion.init(this);section=getIntent().getStringExtra("section");if(section==null)section="root";if(state!=null){section=state.getString("section",section);String[] back=state.getStringArray("stack");if(back!=null)Collections.addAll(stack,back);restore=state.getString("focus","");}}
    protected void onResume(){super.onResume();prefs=Profiles.homePrefs(this);render();}
    void go(String page){stack.push(section);restore="";section=page;render();}
    String heading(){switch(section){case "root":return "Settings";case "profiles":return "Profiles and\nAccounts";case "general":return "General";case "appearance":return "Appearance";case "video":return "Video and Audio";case "screensaver":return "Screen Saver";case "landscapes":return "Choose\nLandscapes";case "remotes":return "Remotes and\nDevices";case "apps":return "Apps";case "shelf":return "Top Shelf";case "network":return "Network";case "system":return "System";case "permissions":return "Permissions";default:return section.startsWith("profile:")?"Profile":"Settings";}}
    void render(){
        root=TvStyle.frame(this);root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xFF29374C,0xFF142034,0xFF111B2B}));
        TextView breadcrumb=TvStyle.text(this,section.equals("root")?"":"‹  Settings",14,"medium");breadcrumb.setTextColor(TvStyle.SECONDARY);FrameLayout.LayoutParams bp=new FrameLayout.LayoutParams(-2,-2);bp.leftMargin=u(48);bp.topMargin=u(35);root.addView(breadcrumb,bp);
        TextView title=TvStyle.text(this,heading(),38,"display");FrameLayout.LayoutParams hp=new FrameLayout.LayoutParams(u(330),-2);hp.leftMargin=u(48);hp.topMargin=u(115);root.addView(title,hp);
        TextView note=TvStyle.text(this,description(),15,"regular");note.setTextColor(TvStyle.SECONDARY);note.setLineSpacing(0,1.15f);FrameLayout.LayoutParams np=new FrameLayout.LayoutParams(u(300),-2);np.leftMargin=u(48);np.topMargin=u(230);root.addView(note,np);
        ScrollView scroll=new ScrollView(this);scroll.setVerticalScrollBarEnabled(false);scroll.setClipChildren(false);scroll.setClipToPadding(false);scroll.setPadding(u(12),u(14),u(12),u(25));FrameLayout.LayoutParams sp=new FrameLayout.LayoutParams(u(510),-1,Gravity.RIGHT);sp.setMargins(0,u(70),u(40),u(35));root.addView(scroll,sp);
        list=new LinearLayout(this);list.setOrientation(1);list.setClipChildren(false);scroll.addView(list);contents();setContentView(root);Clicks.quiet(root);View found=restore.isEmpty()?null:list.findViewWithTag(restore);if(found!=null)found.requestFocus();else for(int i=0;i<list.getChildCount();i++)if(list.getChildAt(i).isFocusable()){list.getChildAt(i).requestFocus();break;}
    }
    String description(){switch(section){case "root":return "Make this screen your own.";case "profiles":return "Launcher profiles keep their own apps, layout and photos.";case "apps":return "Choose what appears on Home and how apps open.";case "shelf":return "Artwork follows the app selected in the first row.";case "screensaver":return "Full-screen landscapes and your photos. Bundled landscapes are still images.";case "video":return "Display and sound controls use your TV’s actual capabilities.";case "permissions":return "Optional access is requested only for the feature you choose.";default:return "";}}
    void contents(){
        if(section.startsWith("profile:")){profile(section.substring(8));return;}
        switch(section){
            case "root":
                row("Profiles and Accounts",Profiles.current(this).name,()->go("profiles"));row("General","",()->go("general"));row("Video and Audio","",()->go("video"));row("Screen Saver","",()->go("screensaver"));row("Remotes and Devices","",()->go("remotes"));row("Apps","",()->go("apps"));row("Network",network(),()->go("network"));row("System","",()->go("system"));break;
            case "profiles":
                group("PROFILES");for(Profiles.Profile p:Profiles.list(this))row(p.emoji+"  "+p.name,p.id.equals(Profiles.current(this).id)?"Current":"",()->go("profile:"+p.id));
                if(Profiles.canAdd(this))row("Add Profile","",()->name("New Profile","",value->{Profiles.add(this,value);render();}));
                toggle("Who’s Watching on Wake",Profiles.askOnWake(this),()->Profiles.setAskOnWake(this,!Profiles.askOnWake(this)));break;
            case "general":
                row("Appearance","",()->go("appearance"));row("Navigation Sounds",Clicks.enabled(this)?"On":"Off",()->{Clicks.setEnabled(this,!Clicks.enabled(this));render();});row("Motion",Motion.NAMES[Motion.level()],()->{Motion.cycle(this);render();});
                row("Home App",Perms.isDefaultHome(this)?"Hume":"Choose",()->Perms.requestDefaultHome(this));row("Home Button",PowerService.HomeButton.enabled(this)?"On":"Off",()->{boolean on=!PowerService.HomeButton.enabled(this);PowerService.HomeButton.setEnabled(this,on);if(on&&!Perms.hasAccessibility(this))Perms.requestAccessibility(this,"Return to Hume when you press Home.");render();});
                row("Startup App",Startup.label(this),this::startup);row("Run Setup Again","",()->startActivity(new Intent(this,SetupActivity.class)));break;
            case "appearance":
                toggle("Large Icons",prefs.getBoolean("large_icons",false),()->prefs.edit().putBoolean("large_icons",!prefs.getBoolean("large_icons",false)).apply());
                toggle("Reduce Transparency",prefs.getBoolean("reduce_transparency",false),()->prefs.edit().putBoolean("reduce_transparency",!prefs.getBoolean("reduce_transparency",false)).apply());
                row("Background",prefs.getString("wallpaper","dark").equals("light")?"Light":"Dark",()->{prefs.edit().putString("wallpaper",prefs.getString("wallpaper","dark").equals("light")?"dark":"light").apply();render();});break;
            case "video":
                android.graphics.Point screen=Ui.screen(this);row("Resolution",screen.x+" × "+screen.y,()->system(Settings.ACTION_DISPLAY_SETTINGS));row("Audio Output","Configure",()->system(Settings.ACTION_SOUND_SETTINGS));row("Subtitles and Captioning","",()->system(Settings.ACTION_CAPTIONING_SETTINGS));break;
            case "screensaver":
                row("Choose Landscapes","",()->go("landscapes"));row("Preview","",()->startActivity(new Intent(this,ScreenSaverActivity.class)));
                toggle("Show Clock",getSharedPreferences("screensaver",0).getBoolean("clock",true),()->getSharedPreferences("screensaver",0).edit().putBoolean("clock",!getSharedPreferences("screensaver",0).getBoolean("clock",true)).apply());
                row("Source",getSharedPreferences("screensaver",0).getBoolean("photos",false)?"Your Photos":"Landscapes",()->{boolean next=!getSharedPreferences("screensaver",0).getBoolean("photos",false);getSharedPreferences("screensaver",0).edit().putBoolean("photos",next).apply();render();});row("System Screen Saver","Configure",()->system("android.settings.DREAM_SETTINGS"));break;
            case "landscapes":
                String[] names={"Northern Light","Blue Horizons","Into the Mountains","A Different Perspective","Quiet Places"};for(int i=0;i<5;i++){final int n=i;row(names[i],getSharedPreferences("screensaver",0).getInt("landscape",0)==n?"✓":"",()->{getSharedPreferences("screensaver",0).edit().putInt("landscape",n).apply();render();});}break;
            case "remotes":
                row("Bluetooth","Pair or Configure",()->system(Settings.ACTION_BLUETOOTH_SETTINGS));row("Remote Settings","",()->system(Settings.ACTION_INPUT_METHOD_SETTINGS));group("CONNECTED DEVICES");for(int id:InputDevice.getDeviceIds()){InputDevice d=InputDevice.getDevice(id);if(d!=null&&!d.isVirtual())info(d.getName(),"");}break;
            case "apps":
                row("Apps on Home",HomeCatalog.hidden(this).size()+" hidden",()->startActivity(new Intent(this,AppVisibilityActivity.class)));row("Top Shelf","",()->go("shelf"));row("Manage Installed Apps","",()->system(Settings.ACTION_APPLICATION_SETTINGS));row("App Store","Play Store",()->{Intent i=getPackageManager().getLeanbackLaunchIntentForPackage("com.android.vending");if(i==null)i=getPackageManager().getLaunchIntentForPackage("com.android.vending");if(i!=null)open(i);else toast("Play Store is unavailable on this TV");});break;
            case "shelf":
                toggle("Rotate Artwork",prefs.getBoolean("shelf_rotate",true),()->prefs.edit().putBoolean("shelf_rotate",!prefs.getBoolean("shelf_rotate",true)).apply());
                toggle("From Your Apps",prefs.getBoolean("app_rows",true),()->{AppRows.setEnabled(this,!prefs.getBoolean("app_rows",true));if(prefs.getBoolean("app_rows",true)&&!WatchNext.granted(this))Perms.requestTvListings(this);});
                info("Offline Artwork","Included");info("App Ownership","Selected app only");break;
            case "network":
                info("Connection",network());try{ConnectivityManager cm=getSystemService(ConnectivityManager.class);LinkProperties link=cm.getLinkProperties(cm.getActiveNetwork());if(link!=null)for(LinkAddress address:link.getLinkAddresses())info("IP Address",address.getAddress().getHostAddress());}catch(Exception ignored){}
                row("Wi-Fi","Configure",()->system(Settings.ACTION_WIFI_SETTINGS));row("Network Settings","",()->system(Settings.ACTION_WIRELESS_SETTINGS));break;
            case "system":
                info("Name","Hume Launcher");try{info("Version",getPackageManager().getPackageInfo(getPackageName(),0).versionName);}catch(Exception ignored){}
                row("Permissions","",()->go("permissions"));row("Storage","",()->system(Settings.ACTION_INTERNAL_STORAGE_SETTINGS));row("System Update","",()->system("android.settings.SYSTEM_UPDATE_SETTINGS"));row("Device Settings","",()->system(Settings.ACTION_SETTINGS));
                row("Restart Launcher","",()->{Intent i=new Intent(this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK);startActivity(i);finish();});break;
            case "permissions":
                row("Sleep and Power",SleepReceiver.canSleep(this)?"Allowed":"Set Up",()->Perms.requestAdmin(this));row("TV App Artwork",WatchNext.granted(this)?"Allowed":"Set Up",()->Perms.requestTvListings(this));row("Do Not Disturb and Media",MediaWatchService.granted(this)?"Allowed":"Set Up",()->Perms.requestListener(this));row("Home Button",Perms.hasAccessibility(this)?"Allowed":"Set Up",()->Perms.requestAccessibility(this,"Use the Home button to return to your launcher."));break;
        }
    }
    void profile(String id){Profiles.Profile current=null;for(Profiles.Profile p:Profiles.list(this))if(p.id.equals(id))current=p;if(current==null){section="profiles";return;}final Profiles.Profile p=current;
        row("Switch to "+p.name,"",()->{Profiles.setCurrent(this,id);prefs=Profiles.homePrefs(this);section="profiles";render();});row("Name",p.name,()->name("Profile Name",p.name,value->{p.name=value;Profiles.update(this,p);render();}));
        row("Avatar",p.emoji,()->{List<String> emojis=Profiles.freeEmojis(this,p.id);String[] items=emojis.toArray(new String[0]);Clicks.dialog(this).setTitle("Choose Avatar").setItems(items,(d,which)->{p.emoji=items[which];Profiles.update(this,p);render();}).show();});
        if(Profiles.list(this).size()>1)row("Remove Profile","",()->Clicks.dialog(this).setTitle("Remove "+p.name+"?").setMessage("This removes this profile’s launcher layout and photo list.").setNegativeButton("Cancel",null).setPositiveButton("Remove",(d,w)->{Profiles.delete(this,id);section="profiles";render();}).show());
    }
    void startup(){List<String[]> apps=Startup.apps(this);List<String> names=new ArrayList<>();names.add("Home Screen");for(String[] entry:apps)names.add(entry[1]);Clicks.dialog(this).setTitle("Startup App").setItems(names.toArray(new String[0]),(d,w)->{if(w==0)Startup.set(this,"","Home Screen");else Startup.set(this,"app:"+apps.get(w-1)[0],apps.get(w-1)[1]);render();}).show();}
    void group(String label){TextView t=TvStyle.text(this,label,12,"semibold");t.setTextColor(TvStyle.SECONDARY);t.setPadding(u(16),u(20),0,u(12));list.addView(t);}
    void row(String title,String value,Runnable action){
        LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(u(20),0,u(18),0);row.setFocusable(true);row.setClickable(true);row.setTag(title);row.setBackground(TvStyle.rounded(this,0x2AFFFFFF,11));TextView label=TvStyle.text(this,title,17,"medium");row.addView(label,new LinearLayout.LayoutParams(0,-2,1));TextView detail=TvStyle.text(this,value+(value.isEmpty()?"":"  ")+"›",14,"regular");detail.setTextColor(TvStyle.SECONDARY);detail.setSingleLine(true);detail.setMaxWidth(u(190));detail.setEllipsize(android.text.TextUtils.TruncateAt.END);row.addView(detail);
        row.setOnFocusChangeListener((v,on)->{row.setBackground(TvStyle.rounded(this,on?Color.WHITE:0x2AFFFFFF,11));label.setTextColor(on?0xFF17202E:Color.WHITE);detail.setTextColor(on?0xFF4C5562:TvStyle.SECONDARY);if(on)restore=title;row.animate().cancel();row.animate().scaleX(on?1.025f:1).scaleY(on?1.025f:1).setDuration(Motion.d(180)).setInterpolator(Motion.SETTLE).start();});row.setOnClickListener(v->action.run());LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,u(52));lp.bottomMargin=u(6);list.addView(row,lp);
    }
    void info(String title,String value){TextView t=TvStyle.text(this,title+"\n"+value,15,"regular");t.setTextColor(TvStyle.SECONDARY);t.setPadding(u(18),u(12),u(18),u(12));list.addView(t);}
    void toggle(String label,boolean enabled,Runnable toggle){row(label,enabled?"On":"Off",()->{toggle.run();render();});}
    String network(){try{ConnectivityManager cm=getSystemService(ConnectivityManager.class);NetworkCapabilities caps=cm.getNetworkCapabilities(cm.getActiveNetwork());if(caps==null)return "Not Connected";return caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)?"Ethernet":caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)?"Wi-Fi":"Connected";}catch(Exception e){return "Unavailable";}}
    void name(String title,String value,java.util.function.Consumer<String> result){EditText edit=new EditText(this);edit.setText(value);edit.setSingleLine(true);edit.setTextColor(Color.WHITE);Ui.textSize(edit,20);edit.setPadding(u(20),u(15),u(20),u(15));Clicks.dialog(this).setTitle(title).setView(edit).setNegativeButton("Cancel",null).setPositiveButton("Save",(d,w)->{String text=edit.getText().toString().trim();if(!text.isEmpty())result.accept(text);}).show();}
    void system(String action){open(new Intent(action));}
    void open(Intent intent){if(intent==null||!Suggestions.start(this,intent))toast("This setting is unavailable on this TV");}
    void toast(String text){Toast.makeText(this,text,Toast.LENGTH_SHORT).show();}
    public void onBackPressed(){if(!stack.isEmpty()){section=stack.pop();restore="";render();}else if(!section.equals("root")){section="root";restore="";render();}else finish();}
    public boolean dispatchKeyEvent(KeyEvent e){MainActivity.navSound(this,e);return super.dispatchKeyEvent(e)||Clicks.moveFocus(getWindow(),e);}
    protected void onSaveInstanceState(Bundle state){super.onSaveInstanceState(state);state.putString("section",section);state.putString("focus",restore);state.putStringArray("stack",stack.toArray(new String[0]));}
}
