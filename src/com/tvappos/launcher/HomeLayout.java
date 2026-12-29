package com.tvappos.launcher;

import android.content.SharedPreferences;
import org.json.*;
import java.util.*;

/** Stable per-profile ordering, explicit folders and idempotent legacy migration. */
final class HomeLayout {
    static final String FOLDERS="folders_v1";
    static final class Folder {String key,name;final List<String> members=new ArrayList<>();}
    final SharedPreferences prefs;
    final Map<String,Folder> folders=new LinkedHashMap<>();
    final List<String> order=new ArrayList<>();
    HomeLayout(SharedPreferences prefs){this.prefs=prefs;}
    void load(Map<String,MainActivity.AppEntry> apps){
        folders.clear();order.clear();
        String apple="";for(MainActivity.AppEntry a:apps.values())if(a.pkg.equals("com.apple.atve.androidtv.appletv"))apple=a.key;
        Set<String> hidden=new HashSet<>(prefs.getStringSet(MainActivity.PREF_HIDDEN,Collections.emptySet()));
        boolean migrated=!apple.isEmpty()&&hidden.remove("native:apple-tv");if(migrated)hidden.add(apple);
        if(migrated)prefs.edit().putStringSet(MainActivity.PREF_HIDDEN,hidden).apply();
        try{
            JSONArray data=new JSONArray(prefs.getString(FOLDERS,"[]"));Set<String> seen=new HashSet<>();
            for(int i=0;i<data.length();i++){
                JSONObject o=data.getJSONObject(i);Folder f=new Folder();f.key=o.getString("key");f.name=o.optString("name","Folder");
                if(!f.key.startsWith("folder:")||folders.containsKey(f.key))continue;
                JSONArray members=o.getJSONArray("members");
                for(int j=0;j<members.length();j++){String key=members.getString(j);if(key.equals("native:apple-tv"))key=apple;
                    if(apps.containsKey(key)&&seen.add(key))f.members.add(key);}
                if(!f.members.isEmpty())folders.put(f.key,f);
            }
        }catch(JSONException ignored){}
        for(String key:prefs.getString(MainActivity.PREF_ORDER,"").split(",")){
            if(key.equals("native:apple-tv"))key=apple;
            if((apps.containsKey(key)||folders.containsKey(key))&&!order.contains(key))order.add(key);
        }
        List<MainActivity.AppEntry> rest=new ArrayList<>(apps.values());rest.sort((a,b)->{
            int x=rank(a),y=rank(b);return x==y?a.label.compareToIgnoreCase(b.label):Integer.compare(x,y);});
        for(MainActivity.AppEntry a:rest)if(!order.contains(a.key))order.add(a.key);
        for(String key:folders.keySet())if(!order.contains(key))order.add(key);
        save();
    }
    int rank(MainActivity.AppEntry a){
        if(a.pkg.equals("com.apple.atve.androidtv.appletv"))return -20;
        for(int i=0;i<MainActivity.NATIVE_ICONS.length;i++)if(a.key.equals("native:"+MainActivity.NATIVE_ICONS[i])||(MainActivity.NATIVE_ICONS[i].equals("settings")&&a.key.equals(MainActivity.SETTINGS_KEY)))return -19+i;
        String[] brands={"com.netflix.ninja","com.disney.disneyplus","com.amazon.amazonvideo.livingroom","com.google.android.youtube.tv"};
        for(int i=0;i<brands.length;i++)if(brands[i].equals(a.pkg))return i;return 100;
    }
    List<MainActivity.AppEntry> visible(Map<String,MainActivity.AppEntry> all,String folder){
        Set<String> hidden=prefs.getStringSet(MainActivity.PREF_HIDDEN,Collections.emptySet());
        List<MainActivity.AppEntry> out=new ArrayList<>();
        if(folder!=null){Folder f=folders.get(folder);if(f!=null)for(String key:f.members)if(all.containsKey(key)&&!hidden.contains(key))out.add(all.get(key));return out;}
        Set<String> nested=new HashSet<>();for(Folder f:folders.values())nested.addAll(f.members);
        for(String key:order){
            if(folders.containsKey(key)){Folder f=folders.get(key);boolean any=false;for(String k:f.members)if(all.containsKey(k)&&!hidden.contains(k))any=true;
                if(any){MainActivity.AppEntry a=new MainActivity.AppEntry();a.key=key;a.label=f.name;a.pkg="";a.system=true;out.add(a);}}
            else if(all.containsKey(key)&&!hidden.contains(key)&&!nested.contains(key))out.add(all.get(key));
        }return out;
    }
    String createFolder(String name,String member){Folder f=new Folder();f.key="folder:"+UUID.randomUUID();f.name=name.trim().isEmpty()?"Folder":name.trim();f.members.add(member);folders.put(f.key,f);int at=order.indexOf(member);order.add(Math.max(0,at),f.key);save();return f.key;}
    void moveInto(String member,String folder){for(Folder f:folders.values())f.members.remove(member);Folder f=folders.get(folder);if(f!=null)f.members.add(member);prune();save();}
    void removeFromFolder(String member){for(Folder f:folders.values())f.members.remove(member);prune();save();}
    void prune(){for(Iterator<Folder> it=folders.values().iterator();it.hasNext();)if(it.next().members.isEmpty())it.remove();order.removeIf(k->k.startsWith("folder:")&&!folders.containsKey(k));}
    void swap(String a,String b,String folder){List<String> list=folder==null?order:folders.get(folder).members;int x=list.indexOf(a),y=list.indexOf(b);if(x>=0&&y>=0)Collections.swap(list,x,y);}
    void save(){JSONArray arr=new JSONArray();try{for(Folder f:folders.values())arr.put(new JSONObject().put("key",f.key).put("name",f.name).put("members",new JSONArray(f.members)));}catch(JSONException ignored){}
        prefs.edit().putString(MainActivity.PREF_ORDER,android.text.TextUtils.join(",",order)).putString(FOLDERS,arr.toString()).apply();}
}
