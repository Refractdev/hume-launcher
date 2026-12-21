package com.petrobot.hume;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.LruCache;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/** Offline editorial artwork. Each item has an explicit app/content destination. */
final class ShelfArtwork {
    private static final LruCache<String, Bitmap> images = new LruCache<String, Bitmap>((int)Math.min(20 * 1024 * 1024,Runtime.getRuntime().maxMemory()/10)) {
        protected int sizeOf(String key, Bitmap value) { return value.getByteCount(); }
    };
    static Bitmap image(Context c, String name, int width) {
        String key = name + ":" + width;
        Bitmap cached = images.get(key);
        if (cached != null) return cached;
        try {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            try (InputStream in = c.getAssets().open("artwork/" + name + ".jpg")) { BitmapFactory.decodeStream(in, null, o); }
            o.inSampleSize = 1;
            while (o.outWidth / (o.inSampleSize * 2) >= width) o.inSampleSize *= 2;
            o.inJustDecodeBounds = false;
            try (InputStream in = c.getAssets().open("artwork/" + name + ".jpg")) {
                Bitmap b = BitmapFactory.decodeStream(in, null, o);
                if (b != null) images.put(key, b);
                return b;
            }
        } catch (Exception e) { return null; }
    }
    private static org.json.JSONArray catalog;
    static synchronized List<Suggestions.Item> forApp(Context c,String pkg,String key,String label) {
        List<Suggestions.Item> out=new ArrayList<>();
        try {
            if(catalog==null)try(InputStream in=c.getAssets().open("artwork/catalog.json")){
                catalog=new org.json.JSONObject(new String(Suggestions.readAll(in),java.nio.charset.StandardCharsets.UTF_8)).getJSONArray("collections");
            }
            for(int i=0;i<catalog.length();i++){
                org.json.JSONObject collection=catalog.getJSONObject(i);org.json.JSONArray owners=collection.getJSONArray("owners");boolean match=false;
                for(int j=0;j<owners.length();j++)if(owners.getString(j).equals(key)||(!pkg.isEmpty()&&owners.getString(j).equals(pkg)))match=true;
                if(!match)continue;org.json.JSONArray items=collection.getJSONArray("items");
                for(int j=0;j<items.length();j++){
                    org.json.JSONObject data=items.getJSONObject(j);Suggestions.Item item=new Suggestions.Item();
                    item.type="editorial";item.pkg=pkg;item.key=key;item.id=(key+data.getString("art")).hashCode();item.title=data.getString("title");item.overview=data.optString("artist");item.backdrop="asset:"+data.getString("art");item.logo="";item.year="";item.genres="";item.link=data.optString("link");item.layout=collection.optString("layout","cinematic");item.wordmark=data.optBoolean("wordmark");out.add(item);
                }break;
            }
        }catch(Exception e){android.util.Log.w("Hume","Artwork catalog unavailable",e);}return out;
    }
}
