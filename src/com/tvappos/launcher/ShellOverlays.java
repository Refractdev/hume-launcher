package com.tvappos.launcher;

import android.app.NotificationManager;
import android.content.*;
import android.graphics.Color;
import android.media.*;
import android.media.session.*;
import android.media.session.MediaController;
import android.os.Build;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.util.*;

/** Modal focus ownership, context actions, profiles, real media controls and app switcher. */
final class ShellOverlays {
    final MainActivity a;
    FrameLayout layer;
    boolean recentAppsOpen;
    View returnTo;
    String lastControl="power",controlsTab="";
    MediaController media;MediaController.Callback mediaCallback;
    final android.os.Handler handler=new android.os.Handler(android.os.Looper.getMainLooper());
    final Runnable mediaTick=new Runnable(){public void run(){if(layer!=null&&media!=null){updateProgress();handler.postDelayed(this,ShellMotion.MEDIA_REFRESH_MS);}}};
    TextView mediaProgress;FrameLayout mediaTrack;View mediaFill;
    ShellOverlays(MainActivity a){this.a=a;}
    boolean opened(){return layer!=null;}
    void begin(int tint){begin(tint,true);}
    void begin(int tint,boolean blur){
        if(a.search!=null)a.closeSearch();
        a.shelf.pause();
        recentAppsOpen=false;
        a.home.status.setVisibility(View.VISIBLE);controlsTab="";releaseMedia();if(layer!=null){a.root.removeView(layer);layer=null;}else returnTo=a.getCurrentFocus();
        layer=new FrameLayout(a);layer.setClipChildren(false);layer.setClipToPadding(false);layer.setClickable(true);if(blur)a.addBlurredBackdrop(layer,tint);else layer.setBackgroundColor(tint);a.root.addView(layer,a.match());
        a.home.view.setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);a.shelf.view.setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
        layer.setAlpha(0);layer.animate().alpha(1).setDuration(Motion.d(ShellMotion.OVERLAY_ENTER_MS)).setInterpolator(Motion.SETTLE).start();Clicks.quiet(layer);
    }
    void close(){
        recentAppsOpen=false;
        releaseMedia();if(layer==null)return;FrameLayout old=layer;layer=null;old.animate().cancel();old.animate().alpha(0).setDuration(Motion.d(ShellMotion.OVERLAY_EXIT_MS)).setInterpolator(Motion.SETTLE).withEndAction(()->a.root.removeView(old)).start();a.handler.postDelayed(()->{if(old!=layer)a.root.removeView(old);},Math.max(1,Motion.d(ShellMotion.OVERLAY_CLEANUP_MS)));a.home.status.setVisibility(View.VISIBLE);
        a.home.view.setDescendantFocusability(ViewGroup.FOCUS_AFTER_DESCENDANTS);a.shelf.view.setDescendantFocusability(ViewGroup.FOCUS_AFTER_DESCENDANTS);
        if(returnTo!=null&&returnTo.isAttachedToWindow()&&returnTo.isFocusable())returnTo.requestFocus();else a.home.restoreFocus();returnTo=null;
    }
    void dispose(){releaseMedia();if(layer!=null)a.root.removeView(layer);layer=null;returnTo=null;}
    LinearLayout panel(String title,int width){
        LinearLayout p=new LinearLayout(a);p.setOrientation(1);p.setClipChildren(false);p.setPadding(a.dp(25),a.dp(24),a.dp(25),a.dp(24));p.setBackground(ShellStyle.panel(a,0x9830353B,25));
        TextView heading=TvStyle.text(a,title,24,"semibold");heading.setGravity(Gravity.CENTER);heading.setPadding(0,0,0,a.dp(21));p.addView(heading);
        FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(a.dp(width),-2,Gravity.CENTER);layer.addView(p,lp);return p;
    }
    TextView action(LinearLayout p,String title,Runnable run){TextView b=ShellStyle.button(a,title,()->{close();run.run();});b.setGravity(Gravity.CENTER);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,a.dp(42));lp.bottomMargin=a.dp(7);p.addView(b,lp);return b;}
    void appMenu(MainActivity.AppEntry entry){
        if(a.layout==null)return;
        View anchor=a.getCurrentFocus();
        begin(0x96101014,true);
        LinearLayout p=panel(entry.label,365);
        if(anchor!=null&&anchor.isAttachedToWindow())p.post(()->anchorMenu(p,anchor));
        action(p,"Edit Home Screen",()->a.home.startMove(entry.key));
        if(entry.key.startsWith("folder:")){
            action(p,"Rename Folder",()->askName("Folder Name",entry.label,name->{HomeLayout.Folder f=a.layout.folders.get(entry.key);if(f!=null){f.name=name;a.layout.save();a.home.render(entry.key);}}));
            action(p,"Remove Folder",()->{a.layout.folders.remove(entry.key);a.layout.prune();a.layout.save();a.home.render(null);});
        }else{
            if(a.home.folder!=null)action(p,"Remove from Folder",()->{a.layout.removeFromFolder(entry.key);a.home.render(null);});
            else action(p,"Move to Folder",()->folders(entry));
            action(p,"Top Shelf Artwork",()->TvDialog.choose(a,"Top Shelf Artwork",new String[]{"Choose Local Image","Use App Artwork"},which->{if(which==0)a.chooseShelfArt(entry.key);else{a.prefs.edit().remove("shelf_art:"+entry.key).apply();a.shelf.owner=null;a.home.restoreFocus();}}));
            action(p,"Hide from Home",()->a.setHidden(entry,true));
            if(!entry.pkg.isEmpty()){
                action(p,"Change Icon",()->icons(entry));
                action(p,"App Information",()->a.startSafe(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,android.net.Uri.parse("package:"+entry.pkg))));
            }
        }
        action(p,"Cancel",()->{});p.getChildAt(1).requestFocus();
    }
    private void anchorMenu(LinearLayout panel,View anchor){
        if(layer==null||panel.getParent()!=layer||panel.getWidth()==0)return;
        int[] position=new int[2];int[] origin=new int[2];
        anchor.getLocationOnScreen(position);layer.getLocationOnScreen(origin);
        int margin=a.dp(32),gap=a.dp(16);
        int x=position[0]-origin[0]+anchor.getWidth()+gap;
        if(x+panel.getWidth()>a.screenW-margin)x=position[0]-origin[0]-panel.getWidth()-gap;
        int y=position[1]-origin[1]-panel.getHeight()/2+anchor.getHeight()/2;
        FrameLayout.LayoutParams box=(FrameLayout.LayoutParams)panel.getLayoutParams();
        box.gravity=Gravity.TOP|Gravity.LEFT;
        box.leftMargin=Math.max(margin,Math.min(x,a.screenW-margin-panel.getWidth()));
        box.topMargin=Math.max(margin,Math.min(y,a.screenH-margin-panel.getHeight()));
        panel.setLayoutParams(box);
    }
    interface NameResult{void accept(String name);}
    void askName(String title,String current,NameResult result){
        TvDialog.name(a,title,current,result::accept);
    }
    void folders(MainActivity.AppEntry entry){begin(0xBB111B2A);LinearLayout p=panel("Move to Folder",390);action(p,"New Folder",()->askName("Folder Name","",name->{String folder=a.layout.createFolder(name,entry.key);a.home.render(folder);}));for(HomeLayout.Folder f:a.layout.folders.values())action(p,f.name,()->{a.layout.moveInto(entry.key,f.key);a.home.render(f.key);});action(p,"Cancel",()->{});p.getChildAt(1).requestFocus();}
    void icons(MainActivity.AppEntry entry){
        begin(0xE2111A29);LinearLayout p=panel("Choose Icon",760);ScrollView scroll=new ScrollView(a);scroll.setVerticalScrollBarEnabled(false);scroll.setClipChildren(false);LinearLayout grid=new LinearLayout(a);grid.setOrientation(1);grid.setClipChildren(false);scroll.addView(grid);p.addView(scroll,new LinearLayout.LayoutParams(-1,a.dp(330)));
        List<String> ids=IconPack.choices(a);for(int start=0;start<ids.size();start+=5){LinearLayout row=new LinearLayout(a);row.setClipChildren(false);for(int i=start;i<Math.min(start+5,ids.size());i++){
            String id=ids.get(i);FocusCard card=new FocusCard(a);card.setFocusable(true);card.setClickable(true);card.setContentDescription(IconPack.title(id));ImageView image=new ImageView(a);image.setImageDrawable(null);FrameLayout currentLayer=layer;a.worker.execute(()->{android.graphics.drawable.Drawable art=IconPack.artwork(a,id,a.dp(110));a.handler.post(()->{if(layer==currentLayer)image.setImageDrawable(art);});});image.setScaleType(ImageView.ScaleType.FIT_XY);card.setBackground(TvStyle.rounded(a,0xFF283344,10));card.setClipToOutline(true);card.addView(image,new FrameLayout.LayoutParams(-1,-1));card.setOnFocusChangeListener((v,on)->card.focused(on));card.setOnClickListener(v->{a.prefs.edit().putString("icon_pack:"+entry.pkg,id).apply();close();a.reload(entry.key);});LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(a.dp(115),a.dp(69));lp.setMargins(a.dp(10),a.dp(10),a.dp(10),a.dp(10));row.addView(card,lp);
        }grid.addView(row);}grid.getChildAt(0).requestFocus();
    }
    void profiles(){
        begin(0xD5162132);TextView heading=TvStyle.text(a,"Who’s Watching?",38,"display");FrameLayout.LayoutParams h=new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.CENTER_HORIZONTAL);h.topMargin=a.dp(115);layer.addView(heading,h);
        LinearLayout row=new LinearLayout(a);row.setGravity(Gravity.CENTER);row.setClipChildren(false);String selected=Profiles.current(a).id;
        for(Profiles.Profile profile:Profiles.list(a)){
            LinearLayout lockup=new LinearLayout(a);lockup.setOrientation(1);lockup.setGravity(Gravity.CENTER);lockup.setClipChildren(false);ImageView face=new ImageView(a);face.setImageBitmap(Profiles.avatar(a,profile,a.dp(100)));face.setFocusable(true);face.setClickable(true);face.setContentDescription(profile.name+(profile.id.equals(selected)?", current profile":""));TvStyle.Focus avatarFocus=new TvStyle.Focus(face,1.12f);face.setOnFocusChangeListener((v,on)->avatarFocus.set(on));face.setOnClickListener(v->a.switchProfile(profile.id));lockup.addView(face,new LinearLayout.LayoutParams(a.dp(100),a.dp(100)));
            TextView name=TvStyle.text(a,profile.name+(profile.id.equals(selected)?"  ✓":""),18,"medium");name.setGravity(Gravity.CENTER);name.setPadding(0,a.dp(25),0,0);lockup.addView(name);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(a.dp(135),-2);row.addView(lockup,lp);
        }
        FrameLayout.LayoutParams rp=new FrameLayout.LayoutParams(-1,-2,Gravity.CENTER);layer.addView(row,rp);if(row.getChildCount()>0)((LinearLayout)row.getChildAt(0)).getChildAt(0).requestFocus();
        TextView manage=ShellStyle.button(a,"Manage Profiles",()->{close();a.startSafe(new Intent(a,SettingsActivity.class).putExtra("section","profiles"));});FrameLayout.LayoutParams mp=new FrameLayout.LayoutParams(a.dp(220),a.dp(45),Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);mp.bottomMargin=a.dp(85);layer.addView(manage,mp);
    }
    List<MediaController> sessions(){try{MediaSessionManager manager=a.getSystemService(MediaSessionManager.class);if(manager!=null&&MediaWatchService.granted(a))return manager.getActiveSessions(new ComponentName(a,MediaWatchService.class));}catch(SecurityException ignored){}return Collections.emptyList();}
    void controls(String tab){
        begin(0x40101014,true);controlsTab=tab;a.home.status.setVisibility(View.INVISIBLE);
        LinearLayout toolbar=new LinearLayout(a);toolbar.setGravity(Gravity.CENTER_VERTICAL);toolbar.setClipChildren(false);toolbar.setPadding(a.dp(7),a.dp(5),a.dp(7),a.dp(5));toolbar.setBackground(ShellStyle.panel(a,0x94303236,18));
        TextView clock=TvStyle.text(a,android.text.format.DateFormat.getTimeFormat(a).format(new Date()),12,"medium");clock.setPadding(0,0,a.dp(9),0);toolbar.addView(clock);
        String[][] categories=sessions().isEmpty()?new String[][]{{"General","controls"},{"Profiles","profile"},{"Audio","audio"}}:new String[][]{{"General","controls"},{"Playing","play"},{"Audio","audio"},{"Profiles","profile"}};
        for(String[] category:categories){String name=category[0];FrameLayout icon=new FrameLayout(a);icon.setId(View.generateViewId());icon.setFocusable(true);icon.setClickable(true);icon.setContentDescription(name);boolean chosen=name.equals(tab)||(tab.equals("Timer")&&name.equals("General"));icon.setBackground(TvStyle.rounded(a,chosen?0xFFF4F4F5:0x30232629,16));ImageView glyph=new ImageView(a);if(name.equals("Profiles"))glyph.setImageBitmap(Profiles.avatar(a,Profiles.current(a),a.dp(24)));else glyph.setImageBitmap(Glyphs.get(category[1],a.dp(19),chosen?0xFF17181A:Color.WHITE));FrameLayout.LayoutParams gp=new FrameLayout.LayoutParams(a.dp(24),a.dp(24),Gravity.CENTER);icon.addView(glyph,gp);TvStyle.Focus iconFocus=new TvStyle.Focus(icon,1.08f);icon.setOnFocusChangeListener((v,on)->{iconFocus.set(on);boolean active=name.equals(tab)||(tab.equals("Timer")&&name.equals("General"));icon.setBackground(on&&!active?TvStyle.material(a,0x554B4D50,16):TvStyle.rounded(a,active?0xFFF4F4F5:0x30232629,16));});icon.setOnClickListener(v->controls(name));LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(a.dp(33),a.dp(33));ip.leftMargin=a.dp(5);toolbar.addView(icon,ip);}
        FrameLayout.LayoutParams tp=new FrameLayout.LayoutParams(-2,a.dp(32),Gravity.TOP|Gravity.RIGHT);tp.rightMargin=a.dp(32);tp.topMargin=a.dp(22);layer.addView(toolbar,tp);
        FrameLayout body=new FrameLayout(a);body.setClipChildren(false);FrameLayout.LayoutParams bp=new FrameLayout.LayoutParams(a.dp(218),a.dp(tab.equals("Playing")?350:tab.equals("Timer")?325:tab.equals("Audio")?340:255),Gravity.TOP|Gravity.RIGHT);bp.rightMargin=a.dp(34);bp.topMargin=a.dp(68);layer.addView(body,bp);
        if(tab.equals("Profiles")){LinearLayout list=new LinearLayout(a);list.setOrientation(1);for(Profiles.Profile profile:Profiles.list(a)){TextView t=ShellStyle.button(a,profile.name+(profile.id.equals(Profiles.current(a).id)?"  ✓":""),()->a.switchProfile(profile.id));t.setCompoundDrawablePadding(a.dp(9));android.graphics.drawable.BitmapDrawable avatar=new android.graphics.drawable.BitmapDrawable(a.getResources(),Profiles.avatar(a,profile,a.dp(26)));avatar.setBounds(0,0,a.dp(26),a.dp(26));t.setCompoundDrawables(avatar,null,null,null);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,a.dp(44));lp.bottomMargin=a.dp(7);list.addView(t,lp);}body.addView(list);list.getChildAt(0).requestFocus();return;}
        if(tab.equals("Playing")){playing(body);return;}
        if(tab.equals("Audio")){audioBody(body);return;}if(tab.equals("Timer")){timerBody(body);return;}
        View first=tile(body,0,0,104,104,"power","Power Off",()->{close();if(!SleepReceiver.sleepNow(a))Perms.requestAdmin(a);});
        String network="Offline";boolean wired=false;try{android.net.ConnectivityManager cm=a.getSystemService(android.net.ConnectivityManager.class);android.net.NetworkCapabilities caps=cm.getNetworkCapabilities(cm.getActiveNetwork());if(caps!=null){wired=caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_ETHERNET);network="Online";}}catch(Exception ignored){}
        final boolean ethernet=wired;
        tile(body,113,0,105,48,ethernet?"ethernet":"wifi",(ethernet?"Ethernet":"Wi-Fi")+"\n"+network,()->a.startSafe(new Intent(ethernet?Settings.ACTION_WIRELESS_SETTINGS:Settings.ACTION_WIFI_SETTINGS)));
        NotificationManager nm=a.getSystemService(NotificationManager.class);boolean dnd=nm!=null&&nm.getCurrentInterruptionFilter()!=NotificationManager.INTERRUPTION_FILTER_ALL;
        tile(body,113,55,105,48,"moon","Do Not\nDisturb "+(dnd?"On":"Off"),dnd,this::dnd);
        tile(body,0,112,104,48,"audio","Audio\n"+volume(),()->controls("Audio"));
        int minutes=SleepReceiver.timerLeft(a);tile(body,113,112,105,48,"timer",minutes>0?minutes+" min":"Sleep Timer",minutes>0,this::timer);
        tile(body,0,164,47,47,"search","",()->{close();a.showSearch("");});tile(body,57,164,47,47,"gear","",()->{close();a.startSafe(new Intent(a,SettingsActivity.class));});tile(body,114,164,47,47,"display","",()->{close();a.startSafe(new Intent(a,ScreenSaverActivity.class));});tile(body,171,164,47,47,"controls","",this::switcher);
        first.setNextFocusUpId(toolbar.getChildAt(1).getId());View remembered=body.findViewWithTag(lastControl);if(remembered!=null)remembered.requestFocus();else first.requestFocus();
    }
    String volume(){AudioManager manager=a.getSystemService(AudioManager.class);return manager==null?"Unavailable":Math.round(manager.getStreamVolume(AudioManager.STREAM_MUSIC)*100f/Math.max(1,manager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)))+"%";}
    View tile(FrameLayout parent,int x,int y,int w,int h,String glyph,String text,Runnable action){return tile(parent,x,y,w,h,glyph,text,false,action);}
    View tile(FrameLayout parent,int x,int y,int w,int h,String glyph,String text,boolean active,Runnable action){
        float radius=h>90?22f:Math.min(w,h)/2f;
        FocusCard tile=new FocusCard(a);tile.focusScale=ShellMotion.CONTROL_FOCUS_SCALE;tile.setTag(glyph);tile.setId(View.generateViewId());tile.setFocusable(true);tile.setClickable(true);tile.setContentDescription(text.isEmpty()?glyph:text);tile.addView(new ClassicMaterial(a,active?0xAA44464C:0x99303338,radius),new FrameLayout.LayoutParams(-1,-1));tile.setBackground(TvStyle.rounded(a,Color.TRANSPARENT,radius));tile.setClipToOutline(true);
        ImageView icon=new ImageView(a);int size=h>90?44:text.isEmpty()?23:23;int glyphColor=(glyph.equals("wifi")||glyph.equals("ethernet"))?0xFF5BAEF2:glyph.equals("audio")?0xFF9DBFFF:Color.WHITE;icon.setImageBitmap(Glyphs.get(glyph,a.dp(size),glyphColor));FrameLayout.LayoutParams ip=new FrameLayout.LayoutParams(a.dp(size),a.dp(size),h>90?Gravity.TOP|Gravity.CENTER_HORIZONTAL:text.isEmpty()?Gravity.CENTER:Gravity.LEFT|Gravity.CENTER_VERTICAL);ip.topMargin=a.dp(h>90?18:0);ip.leftMargin=text.isEmpty()||h>90?0:a.dp(11);tile.addView(icon,ip);
        TextView label=TvStyle.text(a,text,h>90?12:9,"medium");label.setMaxLines(h>90?1:2);label.setEllipsize(android.text.TextUtils.TruncateAt.END);label.setGravity(h>90?Gravity.CENTER:Gravity.CENTER_VERTICAL);FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(h>90?-1:a.dp(w-34),h>90?a.dp(25):-1,h>90?Gravity.BOTTOM:Gravity.RIGHT);lp.bottomMargin=a.dp(h>90?9:0);lp.rightMargin=a.dp(h>90?0:4);tile.addView(label,lp);FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(a.dp(w),a.dp(h));p.leftMargin=a.dp(x);p.topMargin=a.dp(y);parent.addView(tile,p);
        View light=new View(a);light.setBackgroundColor(ShellStyle.ACCENT);light.setAlpha(0);tile.addView(light,new FrameLayout.LayoutParams(-1,-1));tile.illumination=light;
        tile.setOnFocusChangeListener((v,on)->{tile.focused(on);label.setTextColor(on?Color.WHITE:0xFFE7ECF2);if(on)lastControl=glyph;});tile.setOnClickListener(v->action.run());return tile;
    }
    void audioBody(FrameLayout body){LinearLayout col=new LinearLayout(a);col.setOrientation(1);col.setPadding(a.dp(16),a.dp(14),a.dp(16),a.dp(13));col.setBackground(TvStyle.rounded(a,0xDE202225,22));col.addView(TvStyle.text(a,"Available Outputs",18,"semibold"));AudioManager manager=a.getSystemService(AudioManager.class);Set<String> seen=new HashSet<>();if(manager!=null)for(AudioDeviceInfo device:manager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)){String label=device.getProductName()==null?"":device.getProductName().toString().trim();if(label.isEmpty())label=deviceLabel(device.getType());if(!seen.add(label))continue;LinearLayout item=new LinearLayout(a);item.setGravity(Gravity.CENTER_VERTICAL);ImageView glyph=new ImageView(a);glyph.setImageBitmap(Glyphs.get("audio",a.dp(20),0xFFD5D6D8));item.addView(glyph,new LinearLayout.LayoutParams(a.dp(25),a.dp(25)));TextView name=TvStyle.text(a,label,13,"medium");name.setMaxLines(1);name.setEllipsize(android.text.TextUtils.TruncateAt.END);name.setPadding(a.dp(8),0,0,0);item.addView(name,new LinearLayout.LayoutParams(0,a.dp(33),1));col.addView(item);}if(seen.isEmpty()){TextView none=TvStyle.text(a,"No output details reported by Android.",13,"regular");none.setTextColor(TvStyle.SECONDARY);none.setPadding(0,a.dp(14),0,a.dp(8));col.addView(none);}TextView volume=TvStyle.text(a,"Volume  "+volume(),14,"medium");volume.setPadding(0,a.dp(13),0,a.dp(10));col.addView(volume);TextView configure=ShellStyle.button(a,"Audio Settings",()->a.startSafe(new Intent(Settings.ACTION_SOUND_SETTINGS)));col.addView(configure,new LinearLayout.LayoutParams(-1,a.dp(40)));body.addView(col,new FrameLayout.LayoutParams(-1,-2));configure.requestFocus();}
    String deviceLabel(int type){switch(type){case AudioDeviceInfo.TYPE_HDMI:case AudioDeviceInfo.TYPE_HDMI_ARC:case AudioDeviceInfo.TYPE_HDMI_EARC:return "HDMI Audio";case AudioDeviceInfo.TYPE_BLUETOOTH_A2DP:case AudioDeviceInfo.TYPE_BLE_HEADSET:return "Bluetooth Audio";case AudioDeviceInfo.TYPE_WIRED_HEADPHONES:case AudioDeviceInfo.TYPE_WIRED_HEADSET:return "Headphones";case AudioDeviceInfo.TYPE_BUILTIN_SPEAKER:return "TV Speakers";default:return "Audio Device";}}
    void dnd(){NotificationManager nm=a.getSystemService(NotificationManager.class);try{if(nm.isNotificationPolicyAccessGranted()||MediaWatchService.instance!=null){int filter=nm.getCurrentInterruptionFilter()==NotificationManager.INTERRUPTION_FILTER_ALL?NotificationManager.INTERRUPTION_FILTER_PRIORITY:NotificationManager.INTERRUPTION_FILTER_ALL;if(nm.isNotificationPolicyAccessGranted())nm.setInterruptionFilter(filter);else MediaWatchService.instance.requestInterruptionFilter(filter);controls("General");return;}}catch(SecurityException ignored){}Perms.requestListener(a);}
    void timer(){controls("Timer");}
    void back(){if(controlsTab.equals("Timer"))controls("General");else close();}
    void timerBody(FrameLayout body){LinearLayout p=new LinearLayout(a);p.setOrientation(1);p.setPadding(a.dp(14),a.dp(18),a.dp(14),a.dp(14));p.setBackground(TvStyle.material(a,0xDE202225,23));TextView title=TvStyle.text(a,"Sleep Timer",20,"semibold");title.setGravity(Gravity.CENTER);title.setPadding(0,0,0,a.dp(14));p.addView(title);int left=SleepReceiver.timerLeft(a);for(int minutes:new int[]{0,15,30,60,120}){TextView option=ShellStyle.button(a,minutes==0?"Off":minutes+" min",()->{if(minutes>0&&!SleepReceiver.canSleep(a)){Perms.requestAdmin(a);return;}SleepReceiver.setTimer(a,minutes);controls("General");});LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,a.dp(40));lp.bottomMargin=a.dp(6);p.addView(option,lp);if((minutes==0&&left==0)||(minutes>0&&Math.abs(left-minutes)<2))option.setActivated(true);}body.addView(p,new FrameLayout.LayoutParams(-1,-2));p.getChildAt(1).requestFocus();}
    void audio(){begin(0x3E101114,true);LinearLayout p=panel("Available Audio Outputs",390);AudioManager manager=a.getSystemService(AudioManager.class);if(manager!=null)for(AudioDeviceInfo device:manager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)){String name=device.getProductName()==null?"":device.getProductName().toString().trim();if(name.isEmpty())name=deviceLabel(device.getType());TextView t=TvStyle.text(a,name,16,"medium");t.setPadding(a.dp(12),a.dp(8),0,a.dp(8));p.addView(t);}action(p,"Audio Settings",()->a.startSafe(new Intent(Settings.ACTION_SOUND_SETTINGS)));p.getChildAt(p.getChildCount()-1).requestFocus();}
    void releaseMedia(){handler.removeCallbacksAndMessages(null);if(media!=null&&mediaCallback!=null)media.unregisterCallback(mediaCallback);media=null;mediaCallback=null;mediaProgress=null;mediaTrack=null;mediaFill=null;}
    static String safe(CharSequence value){return value==null?"":value.toString();}
    void updateProgress(){if(media==null||mediaProgress==null)return;MediaMetadata metadata=media.getMetadata();PlaybackState state=media.getPlaybackState();long duration=metadata==null?0:metadata.getLong(MediaMetadata.METADATA_KEY_DURATION);if(duration<=0||state==null){mediaProgress.setVisibility(View.GONE);if(mediaTrack!=null)mediaTrack.setVisibility(View.GONE);return;}long position=state.getPosition();if(state.getState()==PlaybackState.STATE_PLAYING)position+=(long)((android.os.SystemClock.elapsedRealtime()-state.getLastPositionUpdateTime())*state.getPlaybackSpeed());position=Math.max(0,Math.min(duration,position));mediaProgress.setText(time(position)+"  /  "+time(duration));mediaProgress.setVisibility(View.VISIBLE);if(mediaTrack!=null&&mediaFill!=null){mediaTrack.setVisibility(View.VISIBLE);final float fraction=Math.max(0,Math.min(1,position/(float)duration));mediaTrack.post(()->{if(mediaTrack==null||mediaFill==null)return;FrameLayout.LayoutParams lp=(FrameLayout.LayoutParams)mediaFill.getLayoutParams();lp.width=Math.max(a.dp(1),Math.round(mediaTrack.getWidth()*fraction));mediaFill.setLayoutParams(lp);});}}
    String time(long ms){long seconds=ms/1000;return String.format(Locale.ROOT,"%d:%02d",seconds/60,seconds%60);}
    void playing(FrameLayout body){List<MediaController> live=sessions();if(live.isEmpty()){controls("General");return;}releaseMedia();media=live.get(0);MediaController controller=media;MediaMetadata metadata=controller.getMetadata();PlaybackState state=controller.getPlaybackState();LinearLayout col=new LinearLayout(a);col.setOrientation(1);col.setPadding(a.dp(16),a.dp(16),a.dp(16),a.dp(16));col.setBackground(TvStyle.rounded(a,0xDE202225,22));
        android.graphics.Bitmap cover=metadata==null?null:metadata.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);if(cover==null&&metadata!=null)cover=metadata.getBitmap(MediaMetadata.METADATA_KEY_ART);if(cover!=null){ImageView image=new ImageView(a);image.setScaleType(ImageView.ScaleType.CENTER_CROP);image.setImageBitmap(cover);LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(a.dp(150),a.dp(150));cp.gravity=Gravity.CENTER;cp.bottomMargin=a.dp(15);col.addView(image,cp);}
        String title=metadata==null?"":safe(metadata.getText(MediaMetadata.METADATA_KEY_TITLE));if(title.isEmpty())try{title=a.getPackageManager().getApplicationLabel(a.getPackageManager().getApplicationInfo(controller.getPackageName(),0)).toString();}catch(Exception ignored){title=controller.getPackageName();}
        TextView name=TvStyle.text(a,title,18,"semibold");name.setMaxLines(2);col.addView(name);String artist=metadata==null?"":safe(metadata.getText(MediaMetadata.METADATA_KEY_ARTIST));if(!artist.isEmpty()){TextView by=TvStyle.text(a,artist,14,"regular");by.setTextColor(TvStyle.SECONDARY);by.setPadding(0,a.dp(8),0,a.dp(12));col.addView(by);}mediaTrack=new FrameLayout(a);mediaTrack.setBackground(TvStyle.rounded(a,0x4AFFFFFF,3));mediaFill=new View(a);mediaFill.setBackground(TvStyle.rounded(a,0xFFF4F4F5,3));mediaTrack.addView(mediaFill,new FrameLayout.LayoutParams(0,-1));LinearLayout.LayoutParams trackLp=new LinearLayout.LayoutParams(-1,a.dp(4));trackLp.topMargin=a.dp(11);col.addView(mediaTrack,trackLp);mediaProgress=TvStyle.text(a,"",12,"regular");mediaProgress.setPadding(0,a.dp(8),0,a.dp(10));col.addView(mediaProgress);updateProgress();
        LinearLayout buttons=new LinearLayout(a);long actions=state==null?0:state.getActions();if((actions&PlaybackState.ACTION_SKIP_TO_PREVIOUS)!=0)mediaButton(buttons,"Previous","previous",()->controller.getTransportControls().skipToPrevious());
        boolean playing=state!=null&&state.getState()==PlaybackState.STATE_PLAYING;long required=playing?PlaybackState.ACTION_PAUSE:PlaybackState.ACTION_PLAY;if((actions&(required|PlaybackState.ACTION_PLAY_PAUSE))!=0)mediaButton(buttons,playing?"Pause":"Play",playing?"pause":"play",()->{if(playing)controller.getTransportControls().pause();else controller.getTransportControls().play();});if((actions&PlaybackState.ACTION_SKIP_TO_NEXT)!=0)mediaButton(buttons,"Next","next",()->controller.getTransportControls().skipToNext());col.addView(buttons);body.addView(col,new FrameLayout.LayoutParams(-1,-2));if(buttons.getChildCount()>0)buttons.getChildAt(0).requestFocus();else body.getRootView().findFocus();
        mediaCallback=new MediaController.Callback(){public void onMetadataChanged(MediaMetadata data){refresh();}public void onPlaybackStateChanged(PlaybackState data){refresh();}public void onSessionDestroyed(){controls("General");}void refresh(){handler.post(()->{if(layer!=null&&media==controller)controls("Playing");});}};controller.registerCallback(mediaCallback,handler);handler.postDelayed(mediaTick,ShellMotion.MEDIA_REFRESH_MS);
    }
    void mediaButton(LinearLayout row,String description,String glyph,Runnable action){FocusCard button=new FocusCard(a);button.focusScale=1.07f;button.setFocusable(true);button.setClickable(true);button.setContentDescription(description);button.setBackground(TvStyle.rounded(a,0x30232629,16));ImageView image=new ImageView(a);image.setImageBitmap(Glyphs.get(glyph,a.dp(23),Color.WHITE));button.addView(image,new FrameLayout.LayoutParams(a.dp(25),a.dp(25),Gravity.CENTER));button.setOnFocusChangeListener((v,on)->{button.focused(on);button.setBackground(TvStyle.rounded(a,on?0xFFF4F4F5:0x30232629,16));image.setImageBitmap(Glyphs.get(glyph,a.dp(23),on?0xFF17181A:Color.WHITE));});button.setOnClickListener(v->action.run());LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,a.dp(43),1);lp.setMargins(a.dp(3),0,a.dp(3),0);row.addView(button,lp);}
    void switcher(){switcher(0);}

    boolean handleKey(KeyEvent event){
        if(!recentAppsOpen||event.getKeyCode()!=KeyEvent.KEYCODE_DPAD_UP)return false;
        if(event.getAction()!=KeyEvent.ACTION_DOWN||event.getRepeatCount()!=0)return true;
        View focus=layer==null?null:layer.findFocus();
        if(focus!=null&&focus.getTag() instanceof MainActivity.AppEntry){
            MainActivity.AppEntry entry=(MainActivity.AppEntry)focus.getTag();
            ArrayList<String> keys=new ArrayList<>(recentKeys());
            int index=keys.indexOf(entry.key);
            if(index>=0){
                keys.remove(index);
                a.prefs.edit().putString("recent_keys",android.text.TextUtils.join(",",keys)).apply();
                switcher(index);
            }
        }
        return true;
    }

    LinkedHashSet<String> recentKeys(){
        LinkedHashSet<String> keys=new LinkedHashSet<>();
        String recent=a.prefs.getString("recent_keys",null);
        if(recent!=null){
            for(String key:recent.split(","))if(a.all.containsKey(key))keys.add(key);
        }else{
            String legacy=a.getSharedPreferences("clean",0).getString("recent","");
            for(String pkg:legacy.split(","))if(!pkg.isEmpty())for(MainActivity.AppEntry app:a.all.values())if(app.pkg.equals(pkg))keys.add(app.key);
        }
        return keys;
    }

    void switcher(int selected){
        begin(0xE0101014,false);
        recentAppsOpen=true;
        FrameLayout owner=layer;
        HorizontalScrollView scroll=new HorizontalScrollView(a);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setClipChildren(false);
        scroll.setClipToPadding(false);
        scroll.setPadding(a.dp(48),a.dp(14),a.dp(48),a.dp(14));
        LinearLayout row=new LinearLayout(a);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setClipChildren(false);
        LinkedHashSet<String> keys=recentKeys();
        MotionValue position=new MotionValue(0,v->scroll.scrollTo(Math.round(v),0));
        scroll.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){
            public void onViewAttachedToWindow(View v){}
            public void onViewDetachedFromWindow(View v){position.stop();}
        });
        for(String key:keys){
            MainActivity.AppEntry entry=a.all.get(key);if(entry==null)continue;
            FrameLayout card=TvStyle.frame(a);card.setFocusable(true);card.setClickable(true);
            card.setContentDescription(entry.label);card.setTag(entry);card.setId(View.generateViewId());
            FrameLayout window=new FrameLayout(a);window.setBackground(ShellStyle.panel(a,ShellStyle.SURFACE,20));window.setClipToOutline(true);
            card.addView(window,new FrameLayout.LayoutParams(-1,a.dp(154)));
            ImageView art=new ImageView(a);art.setImageDrawable(entry.banner!=null?entry.banner:entry.icon);
            art.setScaleType(TvStyle.artworkScale(entry.banner!=null?entry.banner:entry.icon));
            window.addView(art,new FrameLayout.LayoutParams(-1,-1));
            a.worker.execute(()->{
                android.graphics.Bitmap snapshot=key.startsWith("native:")?RecentSnapshots.read(a,key,a.dp(480)):null;
                android.graphics.drawable.Drawable branded=key.startsWith("native:")?IconPack.artwork(a,key.substring(7),a.dp(270)):IconPack.load(a,entry.pkg,entry.label,a.dp(270));
                a.handler.post(()->{if(layer!=owner)return;if(snapshot!=null){art.setImageBitmap(snapshot);art.setScaleType(ImageView.ScaleType.CENTER_CROP);}else if(branded!=null){art.setImageDrawable(branded);art.setScaleType(TvStyle.artworkScale(branded));}});
            });
            TextView name=TvStyle.text(a,entry.label,18,"medium");name.setGravity(Gravity.CENTER);
            FrameLayout.LayoutParams np=new FrameLayout.LayoutParams(-1,a.dp(36));np.topMargin=a.dp(164);card.addView(name,np);
            MotionValue scale=new MotionValue(ShellMotion.RECENT_REST_SCALE,v->{card.setScaleX(v);card.setScaleY(v);});
            scale.snap(ShellMotion.RECENT_REST_SCALE);
            card.setOnFocusChangeListener((v,on)->{
                scale.to(on?ShellMotion.RECENT_FOCUS_SCALE:ShellMotion.RECENT_REST_SCALE);
                window.setBackground(TvStyle.material(a,on?0xFF595B61:ShellStyle.SURFACE,20));
                name.setTextColor(on?ShellStyle.ACCENT:Color.WHITE);
                if(on)scroll.post(()->position.to(Math.max(0,card.getLeft()-(scroll.getWidth()-card.getWidth())/2)));
            });
            card.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){public void onViewAttachedToWindow(View v){}public void onViewDetachedFromWindow(View v){scale.stop();}});
            card.setOnClickListener(v->{close();a.launchAnimated(null,entry);});
            LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(a.dp(270),a.dp(212));cp.rightMargin=a.dp(16);row.addView(card,cp);
        }
        if(row.getChildCount()==0){TextView empty=ShellStyle.button(a,"No recent apps · Back to Home",this::close);row.addView(empty,new LinearLayout.LayoutParams(a.dp(400),a.dp(70)));}scroll.addView(row);FrameLayout.LayoutParams sp=new FrameLayout.LayoutParams(-1,-2,Gravity.CENTER_VERTICAL);layer.addView(scroll,sp);row.getChildAt(Math.min(selected,row.getChildCount()-1)).requestFocus();
    }
}
