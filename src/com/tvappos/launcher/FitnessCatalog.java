package com.tvappos.launcher;

import android.content.Context;
import org.json.*;
import java.util.*;

/** Public Apple editorial identities and source links; no fabricated workout sessions. */
final class FitnessCatalog {
    static final class Item {String id,name,art,link;}
    static List<Item> load(Context c,String file){ArrayList<Item> items=new ArrayList<>();try(java.io.InputStream in=c.getAssets().open("fitness/"+file+".json")){JSONArray data=new JSONArray(new String(Suggestions.readAll(in),java.nio.charset.StandardCharsets.UTF_8));for(int i=0;i<data.length();i++){JSONObject o=data.getJSONObject(i);Item item=new Item();item.id=o.getString("id");item.name=o.getString("name");item.art=o.getString("art");item.link=o.optString("link","https://www.apple.com/apple-fitness-plus/");items.add(item);}}catch(Exception ignored){}return items;}
}
