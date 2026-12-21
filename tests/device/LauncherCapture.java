package com.petrobot.hume;

import android.app.*;
import android.content.*;
import android.graphics.Bitmap;
import android.os.*;
import android.view.KeyEvent;
import java.io.*;
import java.util.*;

/** Review captures from actual Android windows. Emulated timings are not performance results. */
public class LauncherCapture extends Instrumentation {
    MainActivity home;File folder;
    void shot(String name)throws Exception{SystemClock.sleep(1700);Bitmap b=getUiAutomation().takeScreenshot();if(b==null)throw new IOException("No screen capture");try(FileOutputStream f=new FileOutputStream(new File(folder,name+".png"))){b.compress(Bitmap.CompressFormat.PNG,100,f);}b.recycle();}
    public void onCreate(Bundle args){super.onCreate(args);start();}
    public void onStart(){Bundle result=new Bundle();Context c=getTargetContext();SharedPreferences prefs=Profiles.homePrefs(c);String savedFolders=prefs.getString(HomeLayout.FOLDERS,"[]"),savedOrder=prefs.getString(MainActivity.PREF_ORDER,"");
        try{folder=new File(c.getExternalFilesDir(null),"review");folder.mkdirs();c.getSharedPreferences("setup",0).edit().putBoolean("setup_done",true).commit();home=(MainActivity)startActivitySync(new Intent(c,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            SystemClock.sleep(4000);waitForIdleSync();
            runOnMainSync(()->{home.home.focused=0;home.home.restoreFocus();});shot("home-apple-tv");
            long now=SystemClock.uptimeMillis();sendKeySync(new KeyEvent(now,now,KeyEvent.ACTION_DOWN,23,0));SystemClock.sleep(1000);sendKeySync(new KeyEvent(now,SystemClock.uptimeMillis(),KeyEvent.ACTION_UP,23,0));shot("context-menu");
            runOnMainSync(()->{if(!home.overlays.opened())throw new AssertionError("Held Select did not open context menu");home.overlays.close();home.overlays.profiles();});shot("profiles");
            runOnMainSync(()->{home.overlays.close();home.overlays.switcher();});shot("app-switcher");
            runOnMainSync(()->{home.overlays.close();String key="native:apple-music";String f=home.layout.createFolder("Media",key);home.home.render(f);home.home.enterFolder(f);});shot("folder");
            runOnMainSync(()->{home.home.closeFolder();home.overlays.close();home.showSearch("music");});shot("search");runOnMainSync(()->home.closeSearch());
            result.putString("result","PASS: hardware-style held Select, modal focus and review captures");
        }catch(Throwable error){result.putString("failure",android.util.Log.getStackTraceString(error));}
        finally{prefs.edit().putString(HomeLayout.FOLDERS,savedFolders).putString(MainActivity.PREF_ORDER,savedOrder).commit();}
        finish(result.containsKey("failure")?Activity.RESULT_CANCELED:Activity.RESULT_OK,result);
    }
}
