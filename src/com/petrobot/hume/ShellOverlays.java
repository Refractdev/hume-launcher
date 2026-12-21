package com.petrobot.hume;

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
    View returnTo;
    ShellOverlays(MainActivity a){this.a=a;}
    boolean opened(){return layer!=null;}
    void begin(int tint){begin(tint,true);}
    void begin(int tint,boolean blur){
        if(layer!=null){a.root.removeView(layer);layer=null;}else returnTo=a.getCurrentFocus();
        layer=new FrameLayout(a);layer.setClickable(true);if(blur)a.addBlurredBackdrop(layer,tint);else layer.setBackgroundColor(tint);a.root.addView(layer,a.match());
        a.home.view.setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);a.shelf.view.setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
        layer.setAlpha(0);layer.animate().alpha(1).setDuration(Motion.d(220)).start();Clicks.quiet(layer);
    }
    void close(){
        if(layer==null)return;FrameLayout old=layer;layer=null;a.root.removeView(old);
        a.home.view.setDescendantFocusability(ViewGroup.FOCUS_AFTER_DESCENDANTS);a.shelf.view.setDescendantFocusability(ViewGroup.FOCUS_AFTER_DESCENDANTS);
        if(returnTo!=null&&returnTo.isAttachedToWindow()&&returnTo.isFocusable())returnTo.requestFocus();else a.home.restoreFocus();returnTo=null;
    }
    void dispose(){if(layer!=null)a.root.removeView(layer);layer=null;returnTo=null;}
    LinearLayout panel(String title,int width){
        LinearLayout p=new LinearLayout(a);p.setOrientation(1);p.setClipChildren(false);p.setPadding(a.dp(25),a.dp(24),a.dp(25),a.dp(24));p.setBackground(TvStyle.rounded(a,0xF0293343,23));
        TextView heading=TvStyle.text(a,title,24,"semibold");heading.setPadding(a.dp(8),0,0,a.dp(19));p.addView(heading);
        FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(a.dp(width),-2,Gravity.CENTER);layer.addView(p,lp);return p;
    }
    TextView action(LinearLayout p,String title,Runnable run){TextView b=TvStyle.button(a,title,()->{close();run.run();});b.setGravity(Gravity.CENTER_VERTICAL);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,a.dp(42));lp.bottomMargin=a.dp(7);p.addView(b,lp);return b;}
    void appMenu(MainActivity.AppEntry entry){
        if(a.layout==null)return;begin(0xA3101724);LinearLayout p=panel(entry.label,365);
        action(p,"Move",()->a.home.startMove(entry.key));
        if(entry.key.startsWith("folder:")){
            action(p,"Rename Folder",()->askName("Folder Name",entry.label,name->{HomeLayout.Folder f=a.layout.folders.get(entry.key);if(f!=null){f.name=name;a.layout.save();a.home.render(entry.key);}}));
            action(p,"Remove Folder",()->{a.layout.folders.remove(entry.key);a.layout.prune();a.layout.save();a.home.render(null);});
        }else{
            if(a.home.folder!=null)action(p,"Remove from Folder",()->{a.layout.removeFromFolder(entry.key);a.home.render(null);});
            else action(p,"Move to Folder",()->folders(entry));
            action(p,"Hide from Home",()->a.setHidden(entry,true));
            if(!entry.pkg.isEmpty()){
                action(p,"Change Icon",()->icons(entry));
                action(p,"App Information",()->a.startSafe(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,android.net.Uri.parse("package:"+entry.pkg))));
            }
        }
        action(p,"Cancel",()->{});p.getChildAt(1).requestFocus();
    }
    interface NameResult{void accept(String name);}
    void askName(String title,String current,NameResult result){
        EditText edit=new EditText(a);edit.setSingleLine(true);edit.setText(current);edit.setTextColor(Color.WHITE);Ui.textSize(edit,19);edit.setPadding(a.dp(25),a.dp(15),a.dp(25),a.dp(15));edit.setSelectAllOnFocus(true);
        Clicks.dialog(a).setTitle(title).setView(edit).setPositiveButton("Save",(d,w)->{String name=edit.getText().toString().trim();if(!name.isEmpty())result.accept(name);}).setNegativeButton("Cancel",null).show();
    }
    void folders(MainActivity.AppEntry entry){begin(0xBB111B2A);LinearLayout p=panel("Move to Folder",390);action(p,"New Folder",()->askName("Folder Name","",name->{String folder=a.layout.createFolder(name,entry.key);a.home.render(folder);}));for(HomeLayout.Folder f:a.layout.folders.values())action(p,f.name,()->{a.layout.moveInto(entry.key,f.key);a.home.render(f.key);});action(p,"Cancel",()->{});p.getChildAt(1).requestFocus();}
    void icons(MainActivity.AppEntry entry){
        begin(0xE2111A29);LinearLayout p=panel("Choose Icon",760);ScrollView scroll=new ScrollView(a);scroll.setVerticalScrollBarEnabled(false);scroll.setClipChildren(false);LinearLayout grid=new LinearLayout(a);grid.setOrientation(1);grid.setClipChildren(false);scroll.addView(grid);p.addView(scroll,new LinearLayout.LayoutParams(-1,a.dp(330)));
        List<String> ids=IconPack.choices(a);for(int start=0;start<ids.size();start+=5){LinearLayout row=new LinearLayout(a);row.setClipChildren(false);for(int i=start;i<Math.min(start+5,ids.size());i++){
            String id=ids.get(i);FocusCard card=new FocusCard(a);card.setFocusable(true);card.setClickable(true);card.setContentDescription(IconPack.title(id));ImageView image=new ImageView(a);image.setImageDrawable(IconPack.artwork(a,id,a.dp(110)));image.setScaleType(ImageView.ScaleType.FIT_XY);card.setBackground(TvStyle.rounded(a,0xFF283344,10));card.setClipToOutline(true);card.addView(image,new FrameLayout.LayoutParams(-1,-1));card.setOnFocusChangeListener((v,on)->card.focused(on));card.setOnClickListener(v->{a.prefs.edit().putString("icon_pack:"+entry.pkg,id).apply();close();a.reload(entry.key);});LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(a.dp(115),a.dp(69));lp.setMargins(a.dp(10),a.dp(10),a.dp(10),a.dp(10));row.addView(card,lp);
        }grid.addView(row);}grid.getChildAt(0).requestFocus();
    }
    void profiles(){
        begin(0xD5162132);TextView heading=TvStyle.text(a,"Who’s Watching?",38,"display");FrameLayout.LayoutParams h=new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.CENTER_HORIZONTAL);h.topMargin=a.dp(115);layer.addView(heading,h);
        LinearLayout row=new LinearLayout(a);row.setGravity(Gravity.CENTER);row.setClipChildren(false);String selected=Profiles.current(a).id;
        for(Profiles.Profile profile:Profiles.list(a)){
            LinearLayout lockup=new LinearLayout(a);lockup.setOrientation(1);lockup.setGravity(Gravity.CENTER);lockup.setClipChildren(false);ImageView face=new ImageView(a);face.setImageBitmap(Profiles.avatar(a,profile,a.dp(100)));face.setFocusable(true);face.setClickable(true);face.setContentDescription(profile.name+(profile.id.equals(selected)?", current profile":""));face.setOnFocusChangeListener((v,on)->{v.animate().cancel();v.animate().scaleX(on?1.12f:1).scaleY(on?1.12f:1).setDuration(Motion.d(250)).setInterpolator(Motion.SETTLE).start();});face.setOnClickListener(v->a.switchProfile(profile.id));lockup.addView(face,new LinearLayout.LayoutParams(a.dp(100),a.dp(100)));
            TextView name=TvStyle.text(a,profile.name+(profile.id.equals(selected)?"  ✓":""),18,"medium");name.setGravity(Gravity.CENTER);name.setPadding(0,a.dp(25),0,0);lockup.addView(name);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(a.dp(170),-2);row.addView(lockup,lp);
        }
        FrameLayout.LayoutParams rp=new FrameLayout.LayoutParams(-1,-2,Gravity.CENTER);layer.addView(row,rp);if(row.getChildCount()>0)((LinearLayout)row.getChildAt(0)).getChildAt(0).requestFocus();
        TextView manage=TvStyle.button(a,"Manage Profiles",()->{close();a.startSafe(new Intent(a,SettingsActivity.class).putExtra("section","profiles"));});FrameLayout.LayoutParams mp=new FrameLayout.LayoutParams(a.dp(220),a.dp(45),Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);mp.bottomMargin=a.dp(85);layer.addView(manage,mp);
    }
    List<MediaController> sessions(){try{MediaSessionManager manager=a.getSystemService(MediaSessionManager.class);if(manager!=null&&MediaWatchService.granted(a))return manager.getActiveSessions(new ComponentName(a,MediaWatchService.class));}catch(SecurityException ignored){}return Collections.emptyList();}
    void controls(String tab){
        begin(0x25000000,false);FrameLayout p=new FrameLayout(a);p.setClipChildren(false);p.setPadding(a.dp(10),a.dp(10),a.dp(10),a.dp(10));p.addView(new ClassicMaterial(a,0xBF293344,24),new FrameLayout.LayoutParams(-1,-1));FrameLayout.LayoutParams pp=new FrameLayout.LayoutParams(a.dp(262),a.dp(330),Gravity.RIGHT|Gravity.TOP);pp.rightMargin=a.dp(28);pp.topMargin=a.dp(65);layer.addView(p,pp);
        LinearLayout tabs=new LinearLayout(a);String[] names=sessions().isEmpty()?new String[]{"General","Profiles"}:new String[]{"General","Profiles","Playing"};
        for(String name:names){TextView t=TvStyle.button(a,name,()->controls(name));Ui.textSize(t,12);t.setPadding(a.dp(7),0,a.dp(7),0);if(name.equals(tab))t.setBackground(TvStyle.rounded(a,0x65FFFFFF,18));tabs.addView(t,new LinearLayout.LayoutParams(0,a.dp(34),1));}
        p.addView(tabs,new FrameLayout.LayoutParams(-1,a.dp(34)));FrameLayout body=new FrameLayout(a);FrameLayout.LayoutParams bp=new FrameLayout.LayoutParams(-1,-1);bp.topMargin=a.dp(47);p.addView(body,bp);
        if(tab.equals("Profiles")){LinearLayout list=new LinearLayout(a);list.setOrientation(1);for(Profiles.Profile profile:Profiles.list(a)){TextView t=TvStyle.button(a,profile.emoji+"  "+profile.name,()->a.switchProfile(profile.id));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,a.dp(45));lp.bottomMargin=a.dp(8);list.addView(t,lp);}body.addView(list);list.getChildAt(0).requestFocus();return;}
        if(tab.equals("Playing")){playing(body);return;}
        View first=tile(body,0,0,113,105,"power","Power Off",()->{close();if(!SleepReceiver.sleepNow(a))Perms.requestAdmin(a);});
        tile(body,122,0,113,48,"wifi","Wi-Fi",()->a.startSafe(new Intent(Settings.ACTION_WIFI_SETTINGS)));
        tile(body,122,57,113,48,"moon","Do Not Disturb",this::dnd);
        tile(body,0,114,113,62,"audio","Audio",()->audio());
        int minutes=SleepReceiver.timerLeft(a);tile(body,122,114,113,62,"timer",minutes>0?minutes+" min":"Sleep Timer",this::timer);
        tile(body,0,186,52,52,"search","",()->{close();a.showSearch("");});tile(body,61,186,52,52,"gear","",()->{close();a.startSafe(new Intent(a,SettingsActivity.class));});tile(body,122,186,52,52,"present","",()->{close();a.startSafe(new Intent(a,ScreenSaverActivity.class));});tile(body,183,186,52,52,"controls","",this::switcher);
        first.requestFocus();
    }
    View tile(FrameLayout parent,int x,int y,int w,int h,String glyph,String text,Runnable action){
        FrameLayout tile=new FrameLayout(a);tile.setId(View.generateViewId());tile.setFocusable(true);tile.setClickable(true);tile.setContentDescription(text.isEmpty()?glyph:text);tile.setBackground(TvStyle.rounded(a,0x99212B3A,15));ImageView icon=new ImageView(a);int size=h>90?42:24;icon.setImageBitmap(Glyphs.get(glyph,a.dp(size),Color.WHITE));FrameLayout.LayoutParams ip=new FrameLayout.LayoutParams(a.dp(size),a.dp(size),Gravity.TOP|Gravity.CENTER_HORIZONTAL);ip.topMargin=a.dp(h>90?15:text.isEmpty()?14:7);tile.addView(icon,ip);
        TextView label=TvStyle.text(a,text,h>90?13:11,"medium");label.setGravity(Gravity.CENTER);FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-1,a.dp(25),Gravity.BOTTOM);lp.bottomMargin=a.dp(4);tile.addView(label,lp);FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(a.dp(w),a.dp(h));p.leftMargin=a.dp(x);p.topMargin=a.dp(y);parent.addView(tile,p);
        tile.setOnFocusChangeListener((v,on)->{tile.setBackground(TvStyle.rounded(a,on?Color.WHITE:0x99212B3A,15));label.setTextColor(on?0xFF15202F:Color.WHITE);icon.setColorFilter(on?0xFF15202F:Color.WHITE);tile.animate().cancel();tile.animate().scaleX(on?1.045f:1).scaleY(on?1.045f:1).setDuration(Motion.d(180)).setInterpolator(Motion.SETTLE).start();});tile.setOnClickListener(v->action.run());return tile;
    }
    void dnd(){NotificationManager nm=a.getSystemService(NotificationManager.class);try{if(nm.isNotificationPolicyAccessGranted()||MediaWatchService.instance!=null){int filter=nm.getCurrentInterruptionFilter()==NotificationManager.INTERRUPTION_FILTER_ALL?NotificationManager.INTERRUPTION_FILTER_PRIORITY:NotificationManager.INTERRUPTION_FILTER_ALL;if(nm.isNotificationPolicyAccessGranted())nm.setInterruptionFilter(filter);else MediaWatchService.instance.requestInterruptionFilter(filter);controls("General");return;}}catch(SecurityException ignored){}Perms.requestListener(a);}
    void timer(){begin(0xA5101927);LinearLayout p=panel("Sleep Timer",360);for(int minutes:new int[]{0,15,30,60,120})action(p,minutes==0?"Off":minutes+" minutes",()->{if(minutes>0&&!SleepReceiver.canSleep(a)){Perms.requestAdmin(a);return;}SleepReceiver.setTimer(a,minutes);controls("General");});p.getChildAt(1).requestFocus();}
    void audio(){begin(0xA5101927);LinearLayout p=panel("Audio Output",390);AudioManager manager=a.getSystemService(AudioManager.class);for(AudioDeviceInfo device:manager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)){TextView t=TvStyle.text(a,device.getProductName().toString(),16,"medium");t.setPadding(a.dp(12),a.dp(8),0,a.dp(8));p.addView(t);}action(p,"Configure Audio",()->a.startSafe(new Intent(Settings.ACTION_SOUND_SETTINGS)));p.getChildAt(p.getChildCount()-1).requestFocus();}
    void playing(FrameLayout body){List<MediaController> live=sessions();if(live.isEmpty())return;MediaController controller=live.get(0);MediaMetadata metadata=controller.getMetadata();LinearLayout col=new LinearLayout(a);col.setOrientation(1);TextView title=TvStyle.text(a,metadata==null?controller.getPackageName():String.valueOf(metadata.getText(MediaMetadata.METADATA_KEY_TITLE)),19,"semibold");col.addView(title);TextView artist=TvStyle.text(a,metadata==null?"":String.valueOf(metadata.getText(MediaMetadata.METADATA_KEY_ARTIST)),14,"regular");artist.setPadding(0,a.dp(10),0,a.dp(25));col.addView(artist);LinearLayout buttons=new LinearLayout(a);for(String name:new String[]{"Previous","Play/Pause","Next"}){TextView b=TvStyle.button(a,name,()->{MediaController.TransportControls c=controller.getTransportControls();if(name.equals("Previous"))c.skipToPrevious();else if(name.equals("Next"))c.skipToNext();else if(controller.getPlaybackState()!=null&&controller.getPlaybackState().getState()==PlaybackState.STATE_PLAYING)c.pause();else c.play();});Ui.textSize(b,11);b.setPadding(a.dp(6),a.dp(10),a.dp(6),a.dp(10));buttons.addView(b,new LinearLayout.LayoutParams(0,a.dp(45),1));}col.addView(buttons);body.addView(col);buttons.getChildAt(1).requestFocus();}
    void switcher(){
        begin(0xDD101A2B);TextView title=TvStyle.text(a,"Recent Apps",30,"semibold");FrameLayout.LayoutParams tp=new FrameLayout.LayoutParams(-2,-2);tp.leftMargin=a.dp(48);tp.topMargin=a.dp(60);layer.addView(title,tp);
        HorizontalScrollView scroll=new HorizontalScrollView(a);scroll.setHorizontalScrollBarEnabled(false);scroll.setClipChildren(false);scroll.setClipToPadding(false);scroll.setPadding(a.dp(48),a.dp(25),a.dp(48),a.dp(25));LinearLayout row=new LinearLayout(a);row.setClipChildren(false);
        String recent=a.getSharedPreferences("clean",0).getString("recent","");Set<String> seen=new HashSet<>();for(String pkg:recent.split(","))for(MainActivity.AppEntry entry:a.all.values())if(entry.pkg.equals(pkg)&&!pkg.isEmpty()&&seen.add(pkg)){
            FrameLayout card=new FrameLayout(a);card.setFocusable(true);card.setClickable(true);card.setBackground(TvStyle.rounded(a,0xFF28364B,18));ImageView icon=new ImageView(a);icon.setScaleType(ImageView.ScaleType.FIT_CENTER);icon.setImageDrawable(entry.banner!=null?entry.banner:entry.icon);FrameLayout.LayoutParams ip=new FrameLayout.LayoutParams(a.dp(160),a.dp(96),Gravity.CENTER);card.addView(icon,ip);TextView name=TvStyle.text(a,entry.label,18,"medium");name.setGravity(Gravity.CENTER);FrameLayout.LayoutParams np=new FrameLayout.LayoutParams(-1,a.dp(42),Gravity.BOTTOM);np.bottomMargin=a.dp(8);card.addView(name,np);card.setContentDescription(entry.label);card.setOnFocusChangeListener((v,on)->{v.animate().cancel();v.animate().scaleX(on?1.06f:1).scaleY(on?1.06f:1).setDuration(Motion.d(220)).setInterpolator(Motion.SETTLE).start();});card.setOnClickListener(v->{close();a.launchAnimated(null,entry);});LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(a.dp(300),a.dp(210));cp.rightMargin=a.dp(35);row.addView(card,cp);
        }
        if(row.getChildCount()==0){TextView empty=TvStyle.button(a,"No recent apps · Back to Home",this::close);row.addView(empty,new LinearLayout.LayoutParams(a.dp(400),a.dp(70)));}
        scroll.addView(row);FrameLayout.LayoutParams sp=new FrameLayout.LayoutParams(-1,-2,Gravity.CENTER_VERTICAL);layer.addView(scroll,sp);row.getChildAt(0).requestFocus();
    }
}
