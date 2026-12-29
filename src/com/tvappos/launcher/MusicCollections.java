package com.tvappos.launcher;

import android.content.Context;
import org.json.*;
import java.util.*;

/** Local album collections, independent of Apple accounts or subscription playlists. */
final class MusicCollections {
    static final class Playlist {String id,name;final ArrayList<String> albums=new ArrayList<>();}
    final Context context;final ArrayList<Playlist> lists=new ArrayList<>();
    MusicCollections(Context c){context=c;try{JSONArray data=new JSONArray(Profiles.homePrefs(c).getString("music_collections_v1","[]"));for(int i=0;i<data.length();i++){JSONObject o=data.getJSONObject(i);Playlist p=new Playlist();p.id=o.getString("id");p.name=o.getString("name");JSONArray albums=o.getJSONArray("albums");for(int j=0;j<albums.length();j++)p.albums.add(albums.getString(j));lists.add(p);}}catch(Exception ignored){}}
    Playlist create(String name){Playlist p=new Playlist();p.id=java.util.UUID.randomUUID().toString();p.name=name;lists.add(p);save();return p;}
    void save(){JSONArray data=new JSONArray();try{for(Playlist p:lists){JSONArray albums=new JSONArray();for(String id:p.albums)albums.put(id);data.put(new JSONObject().put("id",p.id).put("name",p.name).put("albums",albums));}}catch(Exception ignored){}Profiles.homePrefs(context).edit().putString("music_collections_v1",data.toString()).apply();}
}
