package com.tvappos.launcher;

import android.app.*;
import android.content.*;
import android.os.*;
import android.view.View;
import java.util.*;

/** Behavioral migration, layout, focus and routing checks; never shipped with the launcher. */
public class LauncherRegression extends Instrumentation {
    MainActivity home;int checks;
    void check(boolean ok,String message){if(!ok)throw new AssertionError(message);checks++;android.util.Log.i("tvappOSRegression","PASS "+message);}
    void restore(SharedPreferences prefs,Map<String,?> saved){SharedPreferences.Editor e=prefs.edit().clear();for(Map.Entry<String,?> entry:saved.entrySet()){Object v=entry.getValue();String k=entry.getKey();if(v instanceof String)e.putString(k,(String)v);else if(v instanceof Integer)e.putInt(k,(Integer)v);else if(v instanceof Boolean)e.putBoolean(k,(Boolean)v);else if(v instanceof Long)e.putLong(k,(Long)v);else if(v instanceof Float)e.putFloat(k,(Float)v);else if(v instanceof Set)e.putStringSet(k,new HashSet<>((Set<String>)v));}e.commit();}
    public void onCreate(Bundle args){super.onCreate(args);start();}
    public void onStart(){Bundle result=new Bundle();Context c=getTargetContext();SharedPreferences prefs=Profiles.homePrefs(c);Map<String,?> saved=new HashMap<>(prefs.getAll());
        try{
            c.getSharedPreferences("setup",0).edit().putBoolean("setup_done",true).commit();prefs.edit().remove(MainActivity.PREF_HIDDEN).remove(MainActivity.PREF_ORDER).remove(HomeLayout.FOLDERS).commit();
            home=(MainActivity)startActivitySync(new Intent(c,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            for(int n=0;n<200;n++){java.util.concurrent.atomic.AtomicBoolean ready=new java.util.concurrent.atomic.AtomicBoolean();runOnMainSync(()->ready.set(!home.all.isEmpty()));if(ready.get())break;SystemClock.sleep(100);}
            runOnMainSync(()->{
                check(!home.all.isEmpty(),"Installed/native catalog loads asynchronously");
                check(home.shelf.front.getImageAlpha()==255,"Top Shelf keeps drawable opacity during view crossfades");
                check(!home.all.containsKey("native:apple-tv"),"Apple TV never routes to a synthetic showcase");
                Set<String> expected=new HashSet<>(Arrays.asList("arcade","photos","facetime","apple-music","fitness","search"));Set<String> actual=new HashSet<>();for(String key:home.all.keySet())if(key.startsWith("native:"))actual.add(key.substring(7));check(actual.equals(expected),"Only requested native Home apps are registered");
                MainActivity.AppEntry music=home.all.get("native:apple-music");home.setHidden(music,true);
                check(home.home.shown.stream().noneMatch(a->a.key.equals(music.key)),"Hide removes app from Home immediately");check(home.home.shown.stream().noneMatch(a->a.key.startsWith("folder:")),"Hiding never manufactures a folder");
                HomeLayout reloaded=new HomeLayout(prefs);reloaded.load(home.all);check(reloaded.visible(home.all,null).stream().noneMatch(a->a.key.equals(music.key)),"Hidden selection survives reconstruction");home.setHidden(music,false);
                prefs.edit().putString(MainActivity.PREF_ORDER,"native:apple-music,native:photos").commit();home.layout.load(home.all);check(home.layout.visible(home.all,null).get(0).key.equals(music.key),"Saved order wins over default ordering");
                String folder=home.layout.createFolder("Favorites",music.key);check(home.layout.visible(home.all,null).stream().noneMatch(a->a.key.equals(music.key)),"Folder members do not duplicate on Home");
                HomeLayout roundtrip=new HomeLayout(prefs);roundtrip.load(home.all);check(roundtrip.visible(home.all,folder).get(0).key.equals(music.key),"Named folder membership survives reconstruction");
                home.layout=roundtrip;home.home.render(folder);home.home.enterFolder(folder);check(home.home.folder.equals(folder)&&home.home.shown.size()==1,"Folder opens its own three-column surface");home.home.closeFolder();check(home.home.folder==null,"Back from folder restores Home");
                home.layout.removeFromFolder(music.key);check(!home.layout.folders.containsKey(folder),"Empty folders dissolve without losing apps");
                home.home.render(music.key);home.home.startMove(music.key);List<String> before=new ArrayList<>(home.layout.order);String second=home.home.shown.get(1).key;home.layout.swap(music.key,second,null);home.home.finishMove(false);check(before.equals(home.layout.order),"Cancelling Move restores the original order");
                home.overlays.appMenu(music);check(home.overlays.opened(),"Long-press menu has a modal focus owner");home.overlays.close();check(!home.overlays.opened(),"Context dismissal restores Home");
                home.overlays.controls("General");check(home.overlays.opened(),"Control Center opens without privileged access");home.overlays.close();home.overlays.profiles();check(home.overlays.opened(),"Profile picker opens");home.overlays.close();home.overlays.switcher();check(home.overlays.opened(),"Empty/recent switcher opens safely");home.overlays.close();
                home.showSearch("music");check(home.search!=null,"Search opens over the new shell");home.closeSearch();check(home.search==null,"Search releases its workers on close");
                check(HomeCatalog.entries(c).stream().noneMatch(a->a.key.equals("native:apple-tv")),"Setup and Settings share the real app catalog");
            });
            for(String[] owner:new String[][]{{"","native:apple-music","Music"},{"","native:photos","Gallery"},{"com.netflix.ninja","fixture:netflix","Netflix"},{"com.apple.atve.androidtv.appletv","fixture:tv","Apple TV"}}){
                List<Suggestions.Item> art=ShelfArtwork.forApp(c,owner[0],owner[1],owner[2]);check(!art.isEmpty(),owner[2]+" has offline app-owned art");for(Suggestions.Item item:art){check(item.pkg.equals(owner[0])&&item.key.equals(owner[1]),"Artwork retains exact owner");check(Suggestions.image(c,item.backdrop,"",320)!=null,"Artwork decodes: "+item.backdrop);}
            }
            check(ShelfArtwork.forApp(c,"com.example.unknown","unknown","Netflix").isEmpty(),"A misleading app label cannot borrow another brand's art");
            runOnMainSync(()->{prefs.edit().putStringSet(MainActivity.PREF_HIDDEN,new HashSet<>(home.all.keySet())).commit();home.home.render(null);check(home.home.shown.isEmpty(),"All-hidden layout stays empty");check(home.home.grid.getChildCount()>0,"All-hidden Home has a visibility recovery action");});
            for(String screen:new String[]{"photos","apple-music","facetime","arcade","fitness"}){
                NativeUiActivity page=(NativeUiActivity)startActivitySync(new Intent(c,NativeUiActivity.class).putExtra("screen",screen).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));runOnMainSync(()->{check(page.body.getChildCount()>0,screen+" renders its own content");if(screen.equals("photos")){page.viewingPhotos=new ArrayList<>(Arrays.asList("landscape-0","landscape-1"));page.showPhoto(0);android.widget.ImageView image=(android.widget.ImageView)((android.widget.FrameLayout)page.detail).getChildAt(0);check(image.getImageAlpha()==255,"Full-screen photos keep their drawable opacity");page.onBackPressed();}if(screen.equals("apple-music")){for(String name:page.names())page.selectTab(name);check(page.tab.equals("Library"),"Music tabs have working destinations");}page.finish();});
            }
            GalleryStore gallery=new GalleryStore(c);int beforeAlbums=gallery.albums.size();GalleryStore.Album album=gallery.create("Regression",Arrays.asList("content://test/one","content://test/two"));GalleryStore reread=new GalleryStore(c);check(reread.albums.size()==beforeAlbums+1,"Local albums survive reconstruction");GalleryStore.Album restored=reread.albums.get(reread.albums.size()-1);check(restored.id.equals(album.id)&&restored.photos.size()==2,"Album IDs and URI order are preserved");reread.removePhoto("content://test/one");check(new GalleryStore(c).albums.get(beforeAlbums).photos.size()==1,"Removing a photo removes album references");
            runOnMainSync(()->{MotionValue value=new MotionValue(0,v->{});value.value=.3f;value.velocity=4;value.to(1);value.to(0);check(value.value==.3f&&value.velocity==4,"Retargeting motion preserves position and velocity");value.stop();});
            runOnMainSync(()->{int old=Motion.level();Motion.set(c,Motion.REDUCED);FocusCard card=new FocusCard(c);card.focused(true);check(card.getScaleX()==1f&&card.getRotationX()==0,"Reduced Motion keeps focus without spatial scaling or tilt");Motion.set(c,old);});
            SettingsActivity settings=(SettingsActivity)startActivitySync(new Intent(c,SettingsActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));runOnMainSync(()->{check(settings.list.getChildAt(0) instanceof TvStyle.Row,"Settings uses the shared TV preference row");View row=settings.list.findViewWithTag("Apps");row.requestFocus();settings.go("apps");settings.onBackPressed();check(settings.section.equals("root")&&"Apps".equals(settings.getCurrentFocus().getTag()),"Settings Back restores the original focused row");settings.finish();});
            android.content.SharedPreferences saver=c.getSharedPreferences("screensaver",0);Map<String,?> saverSnapshot=new HashMap<>(saver.getAll());runOnMainSync(()->{HashSet<String> hidden=new HashSet<>();for(int i=0;i<5;i++)hidden.add("landscape-"+i);saver.edit().putBoolean("photos",false).putStringSet("hidden",hidden).commit();ScreenSaverScene scene=new ScreenSaverScene(c);check(scene.sources.size()==1&&scene.sources.get(0).isEmpty(),"All hidden screensavers use a neutral state, never a hidden landscape");scene.release();});restore(saver,saverSnapshot);
            runOnMainSync(()->{home.overlays.controls("General");View timer=home.overlays.layer.findViewWithTag("timer");timer.requestFocus();home.overlays.timer();home.onBackPressed();check(home.overlays.controlsTab.equals("General")&&"timer".equals(home.getCurrentFocus().getTag()),"Back from Sleep Timer restores its Control Center tile");home.overlays.close();});
            check(ScreenSaverMedia.LIMIT<=128L*1024*1024,"Optional video downloads have a fixed size limit");
            result.putString("result","PASS: "+checks+" behavioral assertions");
        }catch(Throwable error){result.putString("failure",android.util.Log.getStackTraceString(error));}
        finally{restore(prefs,saved);if(home!=null)runOnMainSync(()->{if(!home.isDestroyed())home.reload(null);});}
        finish(result.containsKey("failure")?Activity.RESULT_CANCELED:Activity.RESULT_OK,result);
    }
}
