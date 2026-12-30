package com.tvappos.launcher;

import android.app.Activity;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.util.concurrent.*;

/** Lifecycle and navigation host. Home, shelf, layout and modal presentation are separate owners. */
public class MainActivity extends Activity {
    static final String SETTINGS_KEY="special:settings",PREF_ORDER="order",PREF_HIDDEN="hidden",TV_SETTINGS="com.android.tv.settings";
    // Search excludes legacy synthetic entries while existing preference keys remain readable.
    static final String FOLDER_KEY="special:folder",INPUTS_KEY="special:inputs";
    static final String[] NATIVE_ICONS={"arcade","photos","facetime","apple-music","fitness","search","settings"};
    static final String[] NATIVE_NAMES={"Arcade","Gallery","FaceTime","Music","Fitness","Search","Settings"};
    static final android.view.animation.Interpolator LIFT=Motion.SETTLE;
    static class AppEntry {
        String key="",pkg="",label="";
        Drawable banner,icon,background,foreground;
        Intent launch;
        boolean system;
    }
    final Map<String,AppEntry> all=new LinkedHashMap<>();
    List<Suggestions.Item> heroItems=new ArrayList<>();
    List<Inputs.Input> inputs=new ArrayList<>();
    final Handler handler=new Handler(Looper.getMainLooper());
    final ExecutorService worker=Executors.newSingleThreadExecutor();
    SharedPreferences prefs;
    FrameLayout root;
    HomeLayout layout;
    HomeScreen home;
    TopShelf shelf;
    ShellOverlays overlays;
    SearchPanel search;
    LaunchTransition launchFX;
    float unit;
    int screenW,screenH,dockOuter;
    int loadGeneration;
    boolean returningFromSettings,active,alive=true,launching,menuHeld,wakePrompt;
    String loadedProfile="",artTarget="";
    BroadcastReceiver packages,wake;
    boolean menuPending,backHeld;
    final Runnable menuTap=()->{menuPending=false;showControlCenter();};
    final Runnable menuHold=()->{menuHeld=true;menuPending=false;handler.removeCallbacks(menuTap);showControlCenter();};
    final Runnable clockTick=new Runnable(){public void run(){if(home!=null)home.updateStatus();if(active)handler.postDelayed(this,30000);}};
    final Runnable idleSaver=()->{if(active&&search==null&&!overlays.opened()&&!home.moving)startSafe(new Intent(this,ScreenSaverActivity.class));else resetIdle();};
    void resetIdle(){handler.removeCallbacks(idleSaver);int minutes=getSharedPreferences("screensaver",0).getInt("idle_minutes",5);if(active&&minutes>0)handler.postDelayed(idleSaver,minutes*60000L);}
    final Runnable reloadApps=()->reload(home==null?null:home.current());
    protected void onCreate(Bundle state){
        super.onCreate(state);getWindow().setBackgroundDrawable(null);Clicks.init(this);Motion.init(this);prefs=Profiles.homePrefs(this);if(!prefs.getBoolean("wallpaper_default_migrated",false)){SharedPreferences.Editor wallpaper=prefs.edit().putBoolean("wallpaper_default_migrated",true);if("dark".equals(prefs.getString("wallpaper","")))wallpaper.putString("wallpaper","landscape-0");wallpaper.apply();}unit=Ui.unit(this);screenW=dp(960);screenH=dp(540);dockOuter=dp(45);
        FrameLayout stage=new FrameLayout(this);stage.setBackgroundColor(TvStyle.BACKGROUND);root=TvStyle.frame(this);FrameLayout.LayoutParams rp=new FrameLayout.LayoutParams(screenW,screenH,Gravity.CENTER);stage.addView(root,rp);setContentView(stage);
        shelf=new TopShelf(this);root.addView(shelf.view,match());shelf.neutral();home=new HomeScreen(this);root.addView(home.view,match());overlays=new ShellOverlays(this);launchFX=new LaunchTransition(this);Clicks.quiet(root);
        registerChanges();if(!SetupActivity.done(this))startActivity(new Intent(this,SetupActivity.class));
        if(getIntent().hasExtra("search"))handler.post(()->showSearch(getIntent().getStringExtra("search")));
        Startup.onBoot(this);
    }
    protected void onResume(){super.onResume();active=true;launching=false;Motion.init(this);handler.removeCallbacks(clockTick);clockTick.run();resetIdle();reload(home.current()==null?prefs.getString("last_key",null):home.current());}
    protected void onPause(){if(home.moving)home.finishMove(false);if(home.current()!=null)prefs.edit().putString("last_key",home.current()).putString("last_folder",home.folder==null?"":home.folder).apply();active=false;launchFX.cancel();shelf.pause();handler.removeCallbacks(menuHold);handler.removeCallbacks(menuTap);menuPending=false;handler.removeCallbacks(clockTick);handler.removeCallbacks(idleSaver);super.onPause();}
    public void onTrimMemory(int level){super.onTrimMemory(level);ImageBudget.trim(level);}
    boolean isActive(){return active;}
    protected void onNewIntent(Intent intent){super.onNewIntent(intent);setIntent(intent);if(search!=null)closeSearch();overlays.close();if(shelf.full)shelf.collapse();if(intent.hasExtra("search"))showSearch(intent.getStringExtra("search"));else if(home.folder!=null)home.closeFolder();else home.restoreFocus();}
    public void onConfigurationChanged(android.content.res.Configuration config){super.onConfigurationChanged(config);recreate();}
    void reload(String selected){
        prefs=Profiles.homePrefs(this);int request=++loadGeneration;String profile=Profiles.current(this).id;int width=Math.round(dp(prefs.getBoolean("large_icons",false)?160:125)*1.22f);
        worker.execute(()->{Map<String,AppEntry> found=AppRegistry.load(this,width);List<Inputs.Input> ports=Inputs.list(this);
            handler.post(()->{if(!alive||request!=loadGeneration)return;boolean initial=loadedProfile.isEmpty(),changed=!loadedProfile.equals(profile);loadedProfile=profile;all.clear();all.putAll(found);inputs=ports;layout=new HomeLayout(prefs);layout.load(all);home.updateStatus();if(changed){home.folder=null;shelf.owner=null;}if(initial){String savedFolder=prefs.getString("last_folder","");if(layout.folders.containsKey(savedFolder)){home.folder=savedFolder;home.folderReturn=savedFolder;}}
                if(home.folder!=null&&!layout.folders.containsKey(home.folder))home.folder=null;
                home.render(selected);if(wakePrompt&&Profiles.askOnWake(this)&&Profiles.list(this).size()>1){wakePrompt=false;overlays.profiles();}});});
    }
    void refreshAll(){AppRows.invalidate();shelf.owner=null;reload(home.current());}
    void setHidden(AppEntry entry,boolean hide){HomeCatalog.hidden(this,entry.key,hide);home.render(null);}
    void launchAnimated(View origin,AppEntry entry){
        if(launching)return;
        if(entry.key.equals("native:search")){showSearch("");return;}
        if(entry.launch==null)return;launching=true;noteLaunched(entry.pkg);noteRecent(entry.key);
        launchFX.start(origin,entry,()->startSafe(entry.launch));
        handler.postDelayed(()->launching=false,ShellMotion.LAUNCH_UNLOCK_MS);
    }
    void startSafe(Intent intent){if(intent==null)return;try{startActivity(intent);overridePendingTransition(android.R.anim.fade_in,android.R.anim.fade_out);}catch(ActivityNotFoundException|SecurityException e){launching=false;toast("This app is unavailable");}}
    void noteLaunched(String pkg){if(pkg==null||pkg.isEmpty()||pkg.equals(getPackageName()))return;List<String> recent=new ArrayList<>(Arrays.asList(getSharedPreferences("clean",0).getString("recent","").split(",")));recent.remove("");recent.remove(pkg);recent.add(0,pkg);while(recent.size()>10)recent.remove(recent.size()-1);getSharedPreferences("clean",0).edit().putString("recent",android.text.TextUtils.join(",",recent)).apply();}
    void noteRecent(String key){List<String> recent=new ArrayList<>(Arrays.asList(prefs.getString("recent_keys","").split(",")));recent.remove("");recent.remove(key);recent.add(0,key);while(recent.size()>10)recent.remove(recent.size()-1);prefs.edit().putString("recent_keys",android.text.TextUtils.join(",",recent)).apply();}
    void showControlCenter(){closeSearch();overlays.controls("General");}
    void showProfilePicker(boolean onWake){closeSearch();overlays.profiles();}
    void switchProfile(String id){closeSearch();overlays.close();Profiles.setCurrent(this,id);home.folder=null;shelf.owner=null;reload(null);}
    void showSearch(String query){if(search!=null)return;overlays.close();shelf.pause();if(shelf.full)shelf.collapse();search=new SearchPanel(this);root.addView(search.layer,match());home.view.setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);search.firstKey().requestFocus();search.layer.setAlpha(0);search.layer.animate().alpha(1).setDuration(Motion.d(ShellMotion.SEARCH_ENTER_MS)).setInterpolator(Motion.SETTLE).start();if(query!=null&&!query.isEmpty())search.setQuery(query);}
    void closeSearch(){if(search==null)return;SearchPanel old=search;search=null;old.release();old.layer.animate().cancel();old.layer.animate().alpha(0).setDuration(Motion.d(ShellMotion.SEARCH_EXIT_MS)).setInterpolator(Motion.SETTLE).withEndAction(()->root.removeView(old.layer)).start();handler.postDelayed(()->root.removeView(old.layer),Math.max(1,Motion.d(ShellMotion.SEARCH_CLEANUP_MS)));home.view.setDescendantFocusability(ViewGroup.FOCUS_AFTER_DESCENDANTS);home.restoreFocus();}
    void addBlurredBackdrop(FrameLayout layer,int dim){
        ImageView diffuse=new ImageView(this);diffuse.setBackground(TvStyle.backdrop(this));ClassicMaterial.alignBackdrop(this,diffuse);layer.addView(diffuse,match());boolean opaque=prefs.getBoolean("reduce_transparency",false);
        View veil=new View(this);veil.setBackgroundColor(opaque?TvStyle.BACKGROUND:dim);layer.addView(veil,match());
    }
    public boolean onGenericMotionEvent(android.view.MotionEvent event){if((event.getSource()&android.view.InputDevice.SOURCE_JOYSTICK)==android.view.InputDevice.SOURCE_JOYSTICK&&search==null&&!overlays.opened()&&getCurrentFocus() instanceof FocusCard)((FocusCard)getCurrentFocus()).lean(event.getAxisValue(android.view.MotionEvent.AXIS_X),event.getAxisValue(android.view.MotionEvent.AXIS_Y));return super.onGenericMotionEvent(event);}
    public boolean dispatchKeyEvent(KeyEvent event){
        navSound(this,event);if(event.getAction()==KeyEvent.ACTION_DOWN)resetIdle();int key=event.getKeyCode();
        if(key==KeyEvent.KEYCODE_BACK){
            if(event.getAction()==KeyEvent.ACTION_DOWN&&event.getRepeatCount()==0)backHeld=false;
            if(event.getAction()==KeyEvent.ACTION_DOWN&&event.isLongPress()){
                backHeld=true;if(search!=null)closeSearch();if(overlays.opened())overlays.close();if(home.moving)home.finishMove(false);if(shelf.full)shelf.collapse();if(home.folder!=null)home.closeFolder();home.focused=0;home.restoreFocus();return true;
            }
            if(backHeld){if(event.getAction()==KeyEvent.ACTION_UP)backHeld=false;return true;}
        }
        if(key==KeyEvent.KEYCODE_MENU){if(event.getAction()==KeyEvent.ACTION_DOWN&&event.getRepeatCount()==0){if(menuPending)handler.removeCallbacks(menuTap);menuHeld=false;handler.postDelayed(menuHold,ShellMotion.MENU_HOLD_MS);}else if(event.getAction()==KeyEvent.ACTION_UP){handler.removeCallbacks(menuHold);if(!menuHeld){if(menuPending){handler.removeCallbacks(menuTap);menuPending=false;overlays.switcher();}else{menuPending=true;handler.postDelayed(menuTap,ShellMotion.MENU_TAP_MS);}}}return true;}
        if(key==KeyEvent.KEYCODE_APP_SWITCH&&event.getAction()==KeyEvent.ACTION_DOWN){overlays.switcher();return true;}
        if(key==KeyEvent.KEYCODE_SEARCH&&event.getAction()==KeyEvent.ACTION_DOWN){showSearch("");return true;}
        if(search!=null&&search.dispatch(event))return true;
        if(overlays.handleKey(event))return true;
        if(search==null&&!overlays.opened()&&home.keys(event))return true;
        return super.dispatchKeyEvent(event)||Clicks.moveFocus(getWindow(),event);
    }
    public void onBackPressed(){if(search!=null){closeSearch();return;}if(overlays.opened()){overlays.back();return;}if(home.moving){home.finishMove(false);return;}if(shelf.full){shelf.collapse();return;}if(home.folder!=null){home.closeFolder();return;}home.focused=0;home.restoreFocus();}
    void chooseShelfArt(String key){artTarget=key;Intent pick=new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("image/*").addCategory(Intent.CATEGORY_OPENABLE);if(pick.resolveActivity(getPackageManager())!=null)startActivityForResult(pick,81);else TvDialog.confirm(this,"Photo Picker Unavailable","No photo picker is installed on this TV.","Done",()->{});}
    protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(search!=null&&request==SearchPanel.REQ_VOICE&&result==RESULT_OK)search.onVoice(data);if(request==81&&result==RESULT_OK&&data!=null&&data.getData()!=null&&!artTarget.isEmpty()){try{getContentResolver().takePersistableUriPermission(data.getData(),Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(SecurityException ignored){}prefs.edit().putString("shelf_art:"+artTarget,data.getData().toString()).apply();shelf.owner=null;home.restoreFocus();}}

    public void onRequestPermissionsResult(int code,String[] permissions,int[] grants){super.onRequestPermissionsResult(code,permissions,grants);if(search!=null&&code==SearchPanel.REQ_MIC)search.onMicPermission(grants.length>0&&grants[0]==android.content.pm.PackageManager.PERMISSION_GRANTED);}
    void registerChanges(){
        packages=new BroadcastReceiver(){public void onReceive(Context c,Intent i){handler.removeCallbacks(reloadApps);handler.postDelayed(reloadApps,ShellMotion.PACKAGE_RELOAD_MS);}};IntentFilter f=new IntentFilter();f.addAction(Intent.ACTION_PACKAGE_ADDED);f.addAction(Intent.ACTION_PACKAGE_REMOVED);f.addAction(Intent.ACTION_PACKAGE_CHANGED);f.addDataScheme("package");registerReceiver(packages,f);
        wake=new BroadcastReceiver(){public void onReceive(Context c,Intent i){wakePrompt=true;if(active&&Profiles.askOnWake(c)&&Profiles.list(c).size()>1){wakePrompt=false;overlays.profiles();}}};registerReceiver(wake,new IntentFilter(Intent.ACTION_SCREEN_ON));
    }
    protected void onDestroy(){alive=false;loadGeneration++;handler.removeCallbacksAndMessages(null);if(search!=null)search.release();overlays.dispose();launchFX.cancel();home.destroy();shelf.destroy();worker.shutdownNow();if(packages!=null)unregisterReceiver(packages);if(wake!=null)unregisterReceiver(wake);super.onDestroy();}
    static void navSound(Context c,KeyEvent event){if(event.getAction()!=KeyEvent.ACTION_DOWN)return;int k=event.getKeyCode();if(k>=19&&k<=22){FocusCard.navigation(k);if(c instanceof Activity){View root=((Activity)c).getWindow().getDecorView();View before=root.findFocus();int direction=k;root.post(()->{if(root.findFocus()!=before)Clicks.move(c,direction);});}}else if((k==23||k==66)&&event.getRepeatCount()==0)Clicks.select(c);else if(k==4&&event.getRepeatCount()==0)Clicks.back(c);}
    TextView text(float size,Typeface font,float alpha){TextView t=TvStyle.text(this,"",size,"regular");t.setTypeface(font);t.setAlpha(alpha);return t;}
    FrameLayout.LayoutParams match(){return new FrameLayout.LayoutParams(-1,-1);}
    int dp(float size){return Math.round(size*unit);}
    void toast(String message){TvDialog.confirm(this,"Unavailable",message,"Done",()->{});}
    static Bitmap makeWallpaperBase(String style) {
        int w=1280,h=720;
        Bitmap bitmap=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
        Canvas c=new Canvas(bitmap);Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.DITHER_FLAG);
        boolean light="light".equals(style);
        int[] colors=light?new int[]{0xFFC3C5C6,0xFFD1D2D3,0xFFBBBEC2}:new int[]{0xFF31343A,0xFF25272D,0xFF1C1E24};
        p.setShader(new LinearGradient(0,0,w,h,colors,null,Shader.TileMode.CLAMP));c.drawRect(0,0,w,h,p);
        p.setShader(new RadialGradient(w*.5f,h*.20f,w*.72f,light?0x38FFFFFF:0x1FD6D5DD,0x00000000,Shader.TileMode.CLAMP));c.drawRect(0,0,w,h,p);
        return bitmap;
    }

    static void drawGear(Canvas c, float cx, float cy, float r, int color, int holeColor) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        int teeth = 12;
        float tw = r * 0.30f, th = r * 0.30f;
        for (int i = 0; i < teeth; i++) {
            c.save();
            c.rotate(i * 360f / teeth, cx, cy);
            c.drawRoundRect(cx - tw / 2, cy - r - th * 0.55f, cx + tw / 2, cy - r + th, tw * 0.25f, tw * 0.25f, p);
            c.restore();
        }
        c.drawCircle(cx, cy, r, p);
        p.setColor(holeColor);
        c.drawCircle(cx, cy, r * 0.42f, p);
        p.setColor(color);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(r * 0.08f);
        c.drawCircle(cx, cy, r * 0.62f, p);
    }


}
