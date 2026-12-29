package com.tvappos.launcher;

import android.content.Context;
import org.json.*;
import java.util.*;

/** Profile-local albums reference existing photo URIs; removing never deletes the source file. */
final class GalleryStore {
    static final class Album {String id,title;final ArrayList<String> photos=new ArrayList<>();}
    final Context context;final ArrayList<Album> albums=new ArrayList<>();
    GalleryStore(Context c){context=c;try{JSONArray data=new JSONArray(Profiles.homePrefs(c).getString("gallery_albums_v1","[]"));for(int i=0;i<data.length();i++){JSONObject o=data.getJSONObject(i);Album a=new Album();a.id=o.getString("id");a.title=o.getString("title");JSONArray items=o.optJSONArray("photos");if(items!=null)for(int j=0;j<items.length();j++)a.photos.add(items.getString(j));albums.add(a);}}catch(Exception ignored){}}
    Album create(String name,Collection<String> photos){Album a=new Album();a.id=java.util.UUID.randomUUID().toString();a.title=name;a.photos.addAll(photos);albums.add(a);save();return a;}
    void removePhoto(String uri){for(Album a:albums)a.photos.remove(uri);save();}
    void save(){JSONArray data=new JSONArray();try{for(Album a:albums){JSONArray items=new JSONArray();for(String uri:a.photos)items.put(uri);data.put(new JSONObject().put("id",a.id).put("title",a.title).put("photos",items));}}catch(JSONException ignored){}Profiles.homePrefs(context).edit().putString("gallery_albums_v1",data.toString()).apply();}
}
