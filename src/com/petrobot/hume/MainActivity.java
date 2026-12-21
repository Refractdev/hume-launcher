package com.petrobot.hume;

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
    String loadedProfile="";
    BroadcastReceiver packages,wake;
    final Runnable menuHold=()->{menuHeld=true;overlays.switcher();};
    final Runnable clockTick=new Runnable(){public void run(){if(home!=null)home.updateStatus();if(active)handler.postDelayed(this,30000);}};
    final Runnable reloadApps=()->reload(home==null?null:home.current());
    protected void onCreate(Bundle state){
        super.onCreate(state);getWindow().setBackgroundDrawable(null);Clicks.init(this);Motion.init(this);prefs=Profiles.homePrefs(this);unit=Ui.unit(this);screenW=dp(960);screenH=dp(540);dockOuter=dp(45);
        FrameLayout stage=new FrameLayout(this);stage.setBackgroundColor(TvStyle.BACKGROUND);root=TvStyle.frame(this);FrameLayout.LayoutParams rp=new FrameLayout.LayoutParams(screenW,screenH,Gravity.CENTER);stage.addView(root,rp);setContentView(stage);
        shelf=new TopShelf(this);root.addView(shelf.view,match());shelf.neutral();home=new HomeScreen(this);root.addView(home.view,match());overlays=new ShellOverlays(this);launchFX=new LaunchTransition(this);Clicks.quiet(root);
        registerChanges();if(!SetupActivity.done(this))startActivity(new Intent(this,SetupActivity.class));
        if(getIntent().hasExtra("search"))handler.post(()->showSearch(getIntent().getStringExtra("search")));
        Startup.onBoot(this);
    }
    protected void onResume(){super.onResume();active=true;launching=false;Motion.init(this);handler.removeCallbacks(clockTick);clockTick.run();reload(home.current());}
    protected void onPause(){active=false;launchFX.cancel();shelf.pause();handler.removeCallbacks(menuHold);handler.removeCallbacks(clockTick);super.onPause();}
    boolean isActive(){return active;}
    protected void onNewIntent(Intent intent){super.onNewIntent(intent);setIntent(intent);if(search!=null)closeSearch();overlays.close();if(shelf.full)shelf.collapse();if(intent.hasExtra("search"))showSearch(intent.getStringExtra("search"));else if(home.folder!=null)home.closeFolder();else home.restoreFocus();}
    public void onConfigurationChanged(android.content.res.Configuration config){super.onConfigurationChanged(config);recreate();}
    void reload(String selected){
        prefs=Profiles.homePrefs(this);int request=++loadGeneration;String profile=Profiles.current(this).id;int width=dp(prefs.getBoolean("large_icons",false)?160:125);
        worker.execute(()->{Map<String,AppEntry> found=AppRegistry.load(this,width);List<Inputs.Input> ports=Inputs.list(this);
            handler.post(()->{if(!alive||request!=loadGeneration)return;boolean changed=!loadedProfile.equals(profile);loadedProfile=profile;all.clear();all.putAll(found);inputs=ports;layout=new HomeLayout(prefs);layout.load(all);home.updateStatus();if(changed){home.folder=null;shelf.owner=null;}
                if(home.folder!=null&&!layout.folders.containsKey(home.folder))home.folder=null;
                home.render(selected);if(wakePrompt&&Profiles.askOnWake(this)&&Profiles.list(this).size()>1){wakePrompt=false;overlays.profiles();}});});
    }
    void refreshAll(){AppRows.invalidate();shelf.owner=null;reload(home.current());}
    void setHidden(AppEntry entry,boolean hide){HomeCatalog.hidden(this,entry.key,hide);home.render(null);}
    void launchAnimated(View origin,AppEntry entry){
        if(launching)return;
        if(entry.key.equals("native:search")){showSearch("");return;}
        if(entry.launch==null)return;launching=true;noteLaunched(entry.pkg);
        launchFX.start(origin,entry,()->startSafe(entry.launch));
        handler.postDelayed(()->launching=false,500);
    }
    void startSafe(Intent intent){if(intent==null)return;try{startActivity(intent);overridePendingTransition(android.R.anim.fade_in,android.R.anim.fade_out);}catch(ActivityNotFoundException|SecurityException e){launching=false;toast("This app is unavailable");}}
    void noteLaunched(String pkg){if(pkg==null||pkg.isEmpty()||pkg.equals(getPackageName()))return;List<String> recent=new ArrayList<>(Arrays.asList(getSharedPreferences("clean",0).getString("recent","").split(",")));recent.remove("");recent.remove(pkg);recent.add(0,pkg);while(recent.size()>10)recent.remove(recent.size()-1);getSharedPreferences("clean",0).edit().putString("recent",android.text.TextUtils.join(",",recent)).apply();}
    void showControlCenter(){closeSearch();overlays.controls("General");}
    void showProfilePicker(boolean onWake){closeSearch();overlays.profiles();}
    void switchProfile(String id){closeSearch();overlays.close();Profiles.setCurrent(this,id);home.folder=null;shelf.owner=null;reload(null);}
    void showSearch(String query){if(search!=null)return;overlays.close();if(shelf.full)shelf.collapse();search=new SearchPanel(this);root.addView(search.layer,match());home.view.setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);search.firstKey().requestFocus();search.layer.setAlpha(0);search.layer.animate().alpha(1).setDuration(Motion.d(220)).start();if(query!=null&&!query.isEmpty())search.setQuery(query);}
    void closeSearch(){if(search==null)return;SearchPanel old=search;search=null;old.release();root.removeView(old.layer);home.view.setDescendantFocusability(ViewGroup.FOCUS_AFTER_DESCENDANTS);home.restoreFocus();}
    void addBlurredBackdrop(FrameLayout layer,int dim){
        ImageView diffuse=new ImageView(this);diffuse.setScaleType(ImageView.ScaleType.CENTER_CROP);diffuse.setImageBitmap(shelf.blurred);layer.addView(diffuse,match());View tint=new View(this);tint.setBackgroundColor(prefs.getBoolean("reduce_transparency",false)?0xFF202B3C:dim);layer.addView(tint,match());
    }
    public boolean dispatchKeyEvent(KeyEvent event){
        navSound(this,event);int key=event.getKeyCode();
        if(key==KeyEvent.KEYCODE_MENU){if(event.getAction()==KeyEvent.ACTION_DOWN&&event.getRepeatCount()==0){menuHeld=false;handler.postDelayed(menuHold,600);}else if(event.getAction()==KeyEvent.ACTION_UP){handler.removeCallbacks(menuHold);if(!menuHeld)showControlCenter();}return true;}
        if(key==KeyEvent.KEYCODE_APP_SWITCH&&event.getAction()==KeyEvent.ACTION_DOWN){overlays.switcher();return true;}
        if(key==KeyEvent.KEYCODE_SEARCH&&event.getAction()==KeyEvent.ACTION_DOWN){showSearch("");return true;}
        if(search!=null&&search.dispatch(event))return true;
        if(search==null&&!overlays.opened()&&home.keys(event))return true;
        return super.dispatchKeyEvent(event)||Clicks.moveFocus(getWindow(),event);
    }
    public void onBackPressed(){if(search!=null){closeSearch();return;}if(overlays.opened()){overlays.close();return;}if(home.moving){home.finishMove(false);return;}if(shelf.full){shelf.collapse();return;}if(home.folder!=null){home.closeFolder();return;}home.focused=0;home.restoreFocus();}
    protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(search!=null&&request==SearchPanel.REQ_VOICE&&result==RESULT_OK)search.onVoice(data);}
    public void onRequestPermissionsResult(int code,String[] permissions,int[] grants){super.onRequestPermissionsResult(code,permissions,grants);if(search!=null&&code==SearchPanel.REQ_MIC)search.onMicPermission(grants.length>0&&grants[0]==android.content.pm.PackageManager.PERMISSION_GRANTED);}
    void registerChanges(){
        packages=new BroadcastReceiver(){public void onReceive(Context c,Intent i){handler.removeCallbacks(reloadApps);handler.postDelayed(reloadApps,350);}};IntentFilter f=new IntentFilter();f.addAction(Intent.ACTION_PACKAGE_ADDED);f.addAction(Intent.ACTION_PACKAGE_REMOVED);f.addAction(Intent.ACTION_PACKAGE_CHANGED);f.addDataScheme("package");registerReceiver(packages,f);
        wake=new BroadcastReceiver(){public void onReceive(Context c,Intent i){wakePrompt=true;if(active&&Profiles.askOnWake(c)&&Profiles.list(c).size()>1){wakePrompt=false;overlays.profiles();}}};registerReceiver(wake,new IntentFilter(Intent.ACTION_SCREEN_ON));
    }
    protected void onDestroy(){alive=false;loadGeneration++;handler.removeCallbacksAndMessages(null);if(search!=null)search.release();overlays.dispose();launchFX.cancel();home.destroy();shelf.destroy();worker.shutdownNow();if(packages!=null)unregisterReceiver(packages);if(wake!=null)unregisterReceiver(wake);super.onDestroy();}
    static void navSound(Context c,KeyEvent event){if(event.getAction()!=KeyEvent.ACTION_DOWN)return;int k=event.getKeyCode();if(k>=19&&k<=22){FocusCard.navigation(k);Clicks.move(c,k);}else if((k==23||k==66)&&event.getRepeatCount()==0)Clicks.select(c);else if(k==4&&event.getRepeatCount()==0)Clicks.back(c);}
    TextView text(float size,Typeface font,float alpha){TextView t=TvStyle.text(this,"",size,"regular");t.setTypeface(font);t.setAlpha(alpha);return t;}
    FrameLayout.LayoutParams match(){return new FrameLayout.LayoutParams(-1,-1);}
    int dp(float size){return Math.round(size*unit);}
    void toast(String message){Toast.makeText(this,message,Toast.LENGTH_SHORT).show();}
    static Bitmap makeWallpaperBase(String style) {
        int w=1280,h=720;
        Bitmap bitmap=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
        Canvas c=new Canvas(bitmap);Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.DITHER_FLAG);
        boolean light="light".equals(style);
        int[] colors=light?new int[]{0xFFADB8C8,0xFFCBD0D7,0xFFA8AFBA}:new int[]{0xFF27384F,0xFF1A263B,0xFF101722};
        p.setShader(new LinearGradient(0,0,w,h,colors,null,Shader.TileMode.CLAMP));c.drawRect(0,0,w,h,p);
        p.setShader(new RadialGradient(w*.5f,h*.20f,w*.72f,light?0x38FFFFFF:0x1F9AB7D9,0x00000000,Shader.TileMode.CLAMP));c.drawRect(0,0,w,h,p);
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
