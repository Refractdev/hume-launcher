package com.tvappos.launcher;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/** Bundled TV artwork. Package matches only: never guess a brand from an app label. */
final class IconPack {
    private static final Map<String, String> files = new HashMap<>();
    private static final Map<String, String> labels = new HashMap<>();
    private static final Map<String, String> ids = new java.util.LinkedHashMap<>();
    private static final Map<String, String> titles = new HashMap<>();
    private static boolean loaded;
    private static final Map<String,Integer> widths=new HashMap<>();
    private static float cornerFraction = .10f;

    static synchronized Drawable load(Context context, String pkg, String label, int width) {
        if (!loaded) {
            try (InputStream in = context.getAssets().open("iconpack/manifest.json")) {
                java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
                byte[] buffer = new byte[4096];
                int n;
                while ((n = in.read(buffer)) != -1) out.write(buffer, 0, n);
                JSONObject manifest = new JSONObject(out.toString("UTF-8"));
                cornerFraction = (float) Math.max(.04, Math.min(.2, manifest.optDouble("cornerRadiusRatio", .10)));
                JSONArray icons = manifest.getJSONArray("icons");
                for (int i = 0; i < icons.length(); i++) {
                    JSONObject icon = icons.getJSONObject(i);
                    String file = icon.getString("file");
                    if (!file.matches("[a-z0-9-]+\\.png")) continue;
                    String id = icon.getString("id");
                    ids.put(id, file);int pixels=icon.optInt("pixelWidth",manifest.optInt("width",800));widths.put(file,pixels);widths.put("layers/"+id+"-foreground.png",pixels);widths.put("layers/"+id+"-background.png",pixels);
                    titles.put(id, icon.optString("title", id));
                    JSONArray packages = icon.getJSONArray("packages");
                    for (int j = 0; j < packages.length(); j++) files.put(packages.getString(j), file);
                    JSONArray aliases = icon.optJSONArray("labels");
                    for (int j = 0; aliases != null && j < aliases.length(); j++)
                        labels.put(aliases.getString(j), file);
                }
            } catch (Exception e) {
                android.util.Log.w("tvappOS", "Icon pack unavailable", e);
            }
            loaded = true;
        }
        String chosen = Profiles.homePrefs(context).getString("icon_pack:" + pkg, "");
        String file = ids.get(chosen);
        if (file == null) file = files.get(pkg);
        // Explicit aliases only for apps whose published package ID is still unconfirmed.
        if (file == null) file = labels.get(label);
        if (file == null) return null;
        return decode(context, file, width);
    }

    static java.util.List<String> choices(Context context) {
        load(context, "", "", 1);
        return new java.util.ArrayList<>(ids.keySet());
    }

    static String title(String id) { return titles.get(id); }

    static int cornerRadius(Context context, float width) {
        load(context, "", "", 1);
        return Math.round(width * cornerFraction);
    }

    static Drawable artwork(Context context, String id, int width) {
        load(context, "", "", 1);
        String file = ids.get(id);
        return file == null ? null : decode(context, file, width);
    }

    static String idFor(Context c,String pkg,String key) {
        if(!loaded)load(c,"","",1);
        if(key.startsWith("native:"))return key.substring(7);
        if(MainActivity.SETTINGS_KEY.equals(key))return "settings";
        String chosen=Profiles.homePrefs(c).getString("icon_pack:"+pkg,"");
        if(ids.containsKey(chosen))return chosen;
        String file=files.get(pkg);return file==null?"":file.replace(".png","");
    }
    static Drawable layer(Context c,String id,boolean front,int width) {
        if(id.isEmpty())return null;
        return decode(c,"layers/"+id+(front?"-foreground.png":"-background.png"),Math.round(width*1.2f));
    }

    private static Drawable decode(Context context, String file, int width) {
        int sample=1,master=widths.getOrDefault(file,800);while(master/(sample*2)>=Math.max(1,width))sample*=2;String key="icon:"+file+":"+sample;
        Bitmap cached=ImageBudget.get(key);if(cached!=null)return new BitmapDrawable(context.getResources(),cached);
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sample;
        try (InputStream in = context.getAssets().open("iconpack/" + file)) {
            Bitmap bitmap = BitmapFactory.decodeStream(in, null, options);
            if(bitmap!=null)ImageBudget.put(key,bitmap);
            if(bitmap==null)return null;
            BitmapDrawable drawable=new BitmapDrawable(context.getResources(),bitmap);drawable.setFilterBitmap(true);drawable.setDither(true);return drawable;
        } catch (Exception e) {
            return null;
        }
    }
}
