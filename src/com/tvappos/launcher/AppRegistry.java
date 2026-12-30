package com.tvappos.launcher;

import android.content.*;
import android.content.pm.*;
import android.graphics.drawable.Drawable;
import java.util.*;

/** Installed app discovery and artwork resolution, called on the shell worker. */
final class AppRegistry {
    static Map<String,MainActivity.AppEntry> load(Context c,int width){
        Map<String,MainActivity.AppEntry> out=new LinkedHashMap<>();Set<String> packages=new HashSet<>();PackageManager pm=c.getPackageManager();
        for(String category:new String[]{Intent.CATEGORY_LEANBACK_LAUNCHER,Intent.CATEGORY_LAUNCHER}){
            for(ResolveInfo ri:pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(category),0)){
                ActivityInfo info=ri.activityInfo;if((info.packageName.equals(c.getPackageName())||info.packageName.equals("com.tvappos.launcher")||info.packageName.equals("com.tvappos.launcher.preview"))||info.packageName.equals(MainActivity.TV_SETTINGS)||!packages.add(info.packageName))continue;
                MainActivity.AppEntry a=new MainActivity.AppEntry();a.pkg=info.packageName;a.key=new ComponentName(a.pkg,info.name).flattenToShortString();a.label=ri.loadLabel(pm).toString();a.system=(info.applicationInfo.flags&ApplicationInfo.FLAG_SYSTEM)!=0;a.icon=ri.loadIcon(pm);a.banner=banner(ri,pm);

                a.launch=new Intent(Intent.ACTION_MAIN).addCategory(category).setComponent(new ComponentName(a.pkg,info.name)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);out.put(a.key,a);
            }
        }
        for(int i=0;i<MainActivity.NATIVE_ICONS.length;i++){
            String id=MainActivity.NATIVE_ICONS[i];MainActivity.AppEntry a=new MainActivity.AppEntry();a.key=id.equals("settings")?MainActivity.SETTINGS_KEY:"native:"+id;a.pkg="";a.label=Texts.get(c,MainActivity.NATIVE_NAMES[i]);a.system=true;a.banner=null;a.icon=IconPack.artwork(c,id,80);
            a.launch=id.equals("settings")?new Intent(c,SettingsActivity.class):new Intent(c,NativeUiActivity.class).putExtra("screen",id);out.put(a.key,a);
        }
        return out;
    }

    /** Use a publisher supplied TV banner when one exists; never crop a square app icon into 5:3. */
    private static Drawable banner(ResolveInfo info,PackageManager pm){
        try{Drawable result=info.activityInfo.loadBanner(pm);if(result!=null)return result;}catch(RuntimeException ignored){}
        try{return info.activityInfo.applicationInfo.loadBanner(pm);}catch(RuntimeException ignored){return null;}
    }
}
