package com.tvappos.launcher;

import android.content.*;
import android.content.pm.*;
import java.util.*;

/** The same visibility keys are used by Home, setup and Settings. */
final class HomeCatalog {
    static final class Entry {
        String key, name;
        Entry(String key,String name){this.key=key;this.name=name;}
    }
    static List<Entry> entries(Context c) {
        Map<String,Entry> entries=new LinkedHashMap<>();Set<String> packages=new HashSet<>();
        PackageManager pm=c.getPackageManager();
        for(String category:new String[]{Intent.CATEGORY_LEANBACK_LAUNCHER,Intent.CATEGORY_LAUNCHER})
            for(ResolveInfo ri:pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(category),0)){
                ActivityInfo a=ri.activityInfo;
                if((a.packageName.equals(c.getPackageName())||a.packageName.equals("com.tvappos.launcher")||a.packageName.equals("com.tvappos.launcher.preview"))||a.packageName.equals(MainActivity.TV_SETTINGS)||!packages.add(a.packageName))continue;
                String key=new ComponentName(a.packageName,a.name).flattenToShortString();
                entries.put(key,new Entry(key,ri.loadLabel(pm).toString()));
            }
        for(int i=0;i<MainActivity.NATIVE_ICONS.length;i++){
            String id=MainActivity.NATIVE_ICONS[i];String key=id.equals("settings")?MainActivity.SETTINGS_KEY:"native:"+id;
            entries.put(key,new Entry(key,Texts.get(c,MainActivity.NATIVE_NAMES[i])));
        }
        List<Entry> result=new ArrayList<>(entries.values());result.sort((a,b)->a.name.compareToIgnoreCase(b.name));return result;
    }
    static Set<String> hidden(Context c){return new HashSet<>(Profiles.homePrefs(c).getStringSet(MainActivity.PREF_HIDDEN,Collections.emptySet()));}
    static void hidden(Context c,String key,boolean hide){Set<String> set=hidden(c);if(hide)set.add(key);else set.remove(key);Profiles.homePrefs(c).edit().putStringSet(MainActivity.PREF_HIDDEN,set).apply();}
}
