package com.tvappos.launcher;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.LruCache;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/** Offline editorial artwork. Each item has an explicit app/content destination. */
final class ShelfArtwork {
    static Bitmap image(Context c, String name, int width) {
        String key = "art:" + name + ":" + width;
        Bitmap cached = ImageBudget.get(key);
        if (cached != null) return cached;
        try {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            try (InputStream in = c.getAssets().open("artwork/" + name + (name.endsWith(".png")||name.endsWith(".jpg")?"":".jpg"))) { BitmapFactory.decodeStream(in, null, o); }
            o.inSampleSize = 1;
            while (o.outWidth / (o.inSampleSize * 2) >= width) o.inSampleSize *= 2;
            o.inJustDecodeBounds = false;
            try (InputStream in = c.getAssets().open("artwork/" + name + (name.endsWith(".png")||name.endsWith(".jpg")?"":".jpg"))) {
                Bitmap b = BitmapFactory.decodeStream(in, null, o);
                if (b != null) ImageBudget.put(key, b);
                return b;
            }
        } catch (Exception e) { return null; }
    }
    private static org.json.JSONArray catalog;
    static synchronized List<Suggestions.Item> forApp(Context c,String pkg,String key,String label) {
        List<Suggestions.Item> out=new ArrayList<>();
        try {
            String local=Profiles.homePrefs(c).getString("shelf_art:"+key,"");
            if(!local.isEmpty()){Suggestions.Item item=new Suggestions.Item();item.type="editorial";item.pkg=pkg;item.key=key;item.id=local.hashCode();item.title=label;item.overview="";item.backdrop=local;item.logo="";item.year="";item.genres="";item.layout="cinematic";item.link="";out.add(item);return out;}
            if(key.equals("native:photos")){org.json.JSONArray photos=new org.json.JSONArray(Profiles.homePrefs(c).getString("gallery_photos","[]"));for(int i=0;i<photos.length();i++){Suggestions.Item item=new Suggestions.Item();item.type="editorial";item.pkg=pkg;item.key=key;item.id=i;item.title=label;item.overview="";item.backdrop=photos.getString(i);item.logo="";item.year="";item.genres="";item.layout="landscape";item.link="";out.add(item);}if(!out.isEmpty())return out;}
            if(catalog==null)try(InputStream in=c.getAssets().open("artwork/catalog.json")){
                catalog=new org.json.JSONObject(new String(Suggestions.readAll(in),java.nio.charset.StandardCharsets.UTF_8)).getJSONArray("collections");
            }
            for(int i=0;i<catalog.length();i++){
                org.json.JSONObject collection=catalog.getJSONObject(i);org.json.JSONArray owners=collection.getJSONArray("owners");boolean match=false;
                for(int j=0;j<owners.length();j++)if(owners.getString(j).equals(key)||(!pkg.isEmpty()&&owners.getString(j).equals(pkg)))match=true;
                org.json.JSONArray aliases=collection.optJSONArray("labels");if(!match&&aliases!=null)for(int j=0;j<aliases.length();j++)if(aliases.getString(j).equals(label))match=true;if(!match)continue;org.json.JSONArray items=collection.getJSONArray("items");
                for(int j=0;j<items.length();j++){
                    org.json.JSONObject data=items.getJSONObject(j);Suggestions.Item item=new Suggestions.Item();
                    item.type="editorial";item.pkg=pkg;item.key=key;item.id=(key+data.getString("art")).hashCode();item.title=data.getString("title");item.overview=data.optString("artist");String art=data.getString("art");org.json.JSONArray variants=data.optJSONArray("variants");if(variants!=null){int desired=Ui.screen(c).x,chosenWidth=Integer.MAX_VALUE;String best=art;for(int k=0;k<variants.length();k++){org.json.JSONObject variant=variants.getJSONObject(k);int width=variant.optInt("width");if(width>=desired&&width<chosenWidth){best=variant.getString("art");chosenWidth=width;}}art=best;}item.backdrop="asset:"+art;item.logo=data.optString("logo","");item.year="";item.genres="";item.link=data.optString("link");item.layout=collection.optString("layout","cinematic");item.focalX=(float)data.optDouble("focalX",.5);item.focalY=(float)data.optDouble("focalY",.5);item.wordmark=data.optBoolean("wordmark");out.add(item);
                }break;
            }
        }catch(Exception e){android.util.Log.w("tvappOS","Artwork catalog unavailable",e);}
        return out;
    }
    /** A branded fallback is used only after all real content sources have been checked. */
    static Suggestions.Item brandFallback(Context c,String pkg,String key,String label){
        if(pkg.isEmpty()||key.startsWith("native:"))return null;
        String icon=IconPack.idFor(c,pkg,key);if(icon.isEmpty())return null;
        Suggestions.Item item=new Suggestions.Item();item.type="editorial";item.pkg=pkg;item.key=key;
        item.id=(pkg+icon).hashCode();item.title=label;item.overview="";item.backdrop="icon:"+icon;
        item.logo="";item.year="";item.genres="";item.layout="app-brand";item.wordmark=true;item.link="";
        return item;
    }
}
