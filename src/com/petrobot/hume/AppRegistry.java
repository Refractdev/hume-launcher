package com.petrobot.hume;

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
                ActivityInfo info=ri.activityInfo;if((info.packageName.equals(c.getPackageName())||info.packageName.equals("com.petrobot.hume")||info.packageName.equals("com.petrobot.hume.preview"))||info.packageName.equals(MainActivity.TV_SETTINGS)||!packages.add(info.packageName))continue;
                MainActivity.AppEntry a=new MainActivity.AppEntry();a.pkg=info.packageName;a.key=new ComponentName(a.pkg,info.name).flattenToShortString();a.label=ri.loadLabel(pm).toString();a.system=(info.applicationInfo.flags&ApplicationInfo.FLAG_SYSTEM)!=0;a.icon=ri.loadIcon(pm);a.banner=IconPack.load(c,a.pkg,a.label,width);
                if(a.banner==null&&category.equals(Intent.CATEGORY_LEANBACK_LAUNCHER))a.banner=info.loadBanner(pm);
                a.launch=new Intent(Intent.ACTION_MAIN).addCategory(category).setComponent(new ComponentName(a.pkg,info.name)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);out.put(a.key,a);
            }
        }
        for(int i=0;i<MainActivity.NATIVE_ICONS.length;i++){
            String id=MainActivity.NATIVE_ICONS[i];MainActivity.AppEntry a=new MainActivity.AppEntry();a.key=id.equals("settings")?MainActivity.SETTINGS_KEY:"native:"+id;a.pkg="";a.label=MainActivity.NATIVE_NAMES[i];a.system=true;a.banner=IconPack.artwork(c,id,width);a.icon=a.banner;
            a.launch=id.equals("settings")?new Intent(c,SettingsActivity.class):new Intent(c,NativeUiActivity.class).putExtra("screen",id);out.put(a.key,a);
        }
        for(MainActivity.AppEntry a:out.values()){
            String id=IconPack.idFor(c,a.pkg,a.key);a.background=IconPack.layer(c,id,false,width);a.foreground=IconPack.layer(c,id,true,width);
        }
        return out;
    }
}
