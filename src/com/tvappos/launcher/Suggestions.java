package com.tvappos.launcher;

import android.app.SearchManager;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Shared media item, sampled artwork loading and real app deep links. No background catalog feed. */
final class Suggestions {
    static final class Provider {
        final int id;final String name,pkg,jwShort,jwTech;
        Provider(int id,String name,String pkg,String shortName,String tech){this.id=id;this.name=name;this.pkg=pkg;this.jwShort=shortName;this.jwTech=tech;}
    }
    static final List<Provider> PROVIDERS=Arrays.asList(
        new Provider(8,"Netflix","com.netflix.ninja","nfx","netflix"),
        new Provider(119,"Prime Video","com.amazon.amazonvideo.livingroom","prv","amazonprimevideo"),
        new Provider(350,"Apple TV","com.apple.atve.androidtv.appletv","atp","appletvplus"),
        new Provider(337,"Disney+","com.disney.disneyplus","dnp","disneyplus"),
        new Provider(1899,"Max","com.wbd.stream","hbm","hbomax")
    );
    static final int STREMIO_ID=-1,NUVIO_ID=-2;
    static final Provider STREMIO=new Provider(-1,"Stremio","com.stremio.one","",""),NUVIO=new Provider(-2,"Nuvio","com.nuvio.tv","","");
    static SharedPreferences prefs(Context c){return c.getSharedPreferences("suggestions",Context.MODE_PRIVATE);}
    static Provider stremioApp(Context c){return installed(c,STREMIO.pkg)?STREMIO:installed(c,NUVIO.pkg)?NUVIO:null;}
    static final class Item {
        int id, providerId;
        String layout="cinematic";
        float focalX=.5f,focalY=.5f;
        boolean wordmark;
        String type, title, overview, backdrop, logo, year, genres;
        /** Exact title page on the service (JustWatch), opened directly in the app when it supports it. */
        String link = "";
        /** Continue Watching entries: the app that played it, its store key, and progress. */
        String pkg = "", key = "";
        float progress = -1f;
        int remainingMin = -1;
        /** Continue Watching: when it was last played (ms), for ordering. */
        long played;
        double rating;
        /** News: when the story was published (ms), for "2 h ago". */
        long published;

        JSONObject toJson() throws Exception {
            return new JSONObject().put("id", id).put("providerId", providerId).put("type", type)
                    .put("title", title).put("overview", overview).put("backdrop", backdrop)
                    .put("logo", logo == null ? "" : logo).put("year", year).put("genres", genres).put("rating", rating)
                    .put("link", link).put("pub", published);
        }

        static Item fromJson(JSONObject o) {
            Item i = new Item();
            i.id = o.optInt("id");
            i.providerId = o.optInt("providerId");
            i.type = o.optString("type");
            i.title = o.optString("title");
            i.overview = o.optString("overview");
            i.backdrop = o.optString("backdrop");
            i.logo = o.optString("logo");
            if (i.logo.isEmpty()) i.logo = null;
            i.year = o.optString("year");
            i.genres = o.optString("genres");
            i.rating = o.optDouble("rating", 0);
            i.link = o.optString("link");
            i.published = o.optLong("pub");
            return i;
        }

        Provider provider() {
            for (Provider p : PROVIDERS) if (p.id == providerId) return p;
            return null;
        }

        /** The app that opens this title: its service, or for Stremio titles whichever player is installed. */
        Provider provider(Context c) {
            return providerId == STREMIO_ID ? stremioApp(c) : provider();
        }
    }

    static Bitmap image(Context c, String path, String size, int maxWidth) {
        if (path == null || path.isEmpty()) return null;
        if(path.startsWith("asset:"))return ShelfArtwork.image(c,path.substring(6),maxWidth);
        if(path.startsWith("icon:")){android.graphics.drawable.Drawable d=IconPack.artwork(c,path.substring(5),maxWidth);return d instanceof android.graphics.drawable.BitmapDrawable?((android.graphics.drawable.BitmapDrawable)d).getBitmap():null;}
        if (path.startsWith("/")) {  // local artwork (Continue Watching)
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, o);
            o.inSampleSize = 1;
            while (o.outWidth / (o.inSampleSize * 2) >= maxWidth) o.inSampleSize *= 2;
            o.inJustDecodeBounds = false;
            return BitmapFactory.decodeFile(path, o);
        }
        if (path.startsWith("content:") || path.startsWith("android.resource:")) {  // Watch Next artwork
            try {
                Uri u = Uri.parse(path);
                BitmapFactory.Options o = new BitmapFactory.Options();
                o.inJustDecodeBounds = true;
                try (InputStream in = c.getContentResolver().openInputStream(u)) {
                    BitmapFactory.decodeStream(in, null, o);
                }
                o.inSampleSize = 1;
                while (o.outWidth / (o.inSampleSize * 2) >= maxWidth) o.inSampleSize *= 2;
                o.inJustDecodeBounds = false;
                try (InputStream in = c.getContentResolver().openInputStream(u)) {
                    return BitmapFactory.decodeStream(in, null, o);
                }
            } catch (Exception e) {
                return null;
            }
        }
        try {
            File dir = new File(c.getCacheDir(), "tmdb");
            dir.mkdirs();
            boolean abs = path.startsWith("http");
            File f = new File(dir, (abs ? "u" + Integer.toHexString(path.hashCode()) : size + "_" + path.replace("/", "")) + ".img");
            if (!f.exists()) {
                HttpURLConnection con = (HttpURLConnection) new URL(abs ? path : "https://image.tmdb.org/t/p/" + size + path).openConnection();
                con.setConnectTimeout(8000);
                con.setReadTimeout(15000);
                try {
                    if (con.getResponseCode() != 200) return null;
                    if (con.getContentLengthLong() > 16L * 1024 * 1024) return null;
                    File tmp = File.createTempFile("image-", ".part", dir);
                    try {
                        try (InputStream in = con.getInputStream(); OutputStream os = new FileOutputStream(tmp)) {
                            byte[] buffer = new byte[16384];
                            int n; long total = 0;
                            while ((n = in.read(buffer)) != -1) {
                                total += n;
                                if (total > 16L * 1024 * 1024) return null;
                                os.write(buffer, 0, n);
                            }
                        }
                        if (!tmp.renameTo(f) && !f.exists()) return null;
                    } finally { tmp.delete(); }
                } finally {
                    con.disconnect();
                }
            }
            f.setLastModified(System.currentTimeMillis());
            trimImageCache(dir, f, 64L * 1024 * 1024);
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(f.getPath(), o);
            o.inSampleSize = 1;
            while (o.outWidth / (o.inSampleSize * 2) >= maxWidth) o.inSampleSize *= 2;
            o.inJustDecodeBounds = false;
            return BitmapFactory.decodeFile(f.getPath(), o);
        } catch (Exception e) {
            return null;
        }
    }

    /** Called by image workers only. The file currently being decoded is never evicted. */
    private static synchronized void trimImageCache(File directory, File current, long limit) {
        File[] files = directory.listFiles((dir, name) -> name.endsWith(".img"));
        if (files == null) return;
        java.util.Arrays.sort(files, java.util.Comparator.comparingLong(File::lastModified));
        long total = 0;
        for (File file : files) total += file.length();
        for (File file : files) {
            if (total <= limit) break;
            if (!file.equals(current)) {
                long length = file.length();
                if (file.delete()) total -= length;
            }
        }
    }

    static byte[] readAll(InputStream in) throws Exception {
        try (InputStream is = in) {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[16384];
            int n;
            while ((n = is.read(buf)) > 0) bos.write(buf, 0, n);
            return bos.toByteArray();
        }
    }

    static boolean installed(Context c, String pkg) {
        try {
            c.getPackageManager().getPackageInfo(pkg, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    /**
     * Opens the title in its streaming app as directly as the app allows: the app's own search
     * for the title (search intent, then its web-search link), falling back to launching the app,
     * and to its Play Store page when it isn't installed. TMDB has no per-service title ids, so
     * search is the most precise link available.
     */
    static void open(Context c, Item it) {
        Provider p = it.provider(c);
        if (p == null) return;
        if (!installed(c, p.pkg)) {
            start(c, new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + p.pkg)));
            return;
        }
        if (it.providerId == STREMIO_ID) {
            openStremio(c, it, p);
            return;
        }
        String q = it.title;
        List<Intent> tries = new ArrayList<>();
        if (it.link != null && !it.link.isEmpty()) tries.add(view(it.link, p.pkg));
        Intent search = new Intent(Intent.ACTION_SEARCH).setPackage(p.pkg).putExtra(SearchManager.QUERY, q);
        tries.add(search);
        String enc;
        try {
            enc = URLEncoder.encode(q, "UTF-8");
        } catch (Exception e) {
            enc = q;
        }
        switch (p.id) {
            case 8: tries.add(view("https://www.netflix.com/search?q=" + enc, p.pkg)); break;
            case 119: tries.add(view("https://www.primevideo.com/search/?phrase=" + enc, p.pkg)); break;
            case 350: tries.add(view("https://tv.apple.com/search?term=" + enc, p.pkg)); break;
            default: break;
        }
        PackageManager pm = c.getPackageManager();
        for (Intent i : tries) {
            if (i.resolveActivity(pm) != null && start(c, i)) return;
        }
        Intent launch = pm.getLeanbackLaunchIntentForPackage(p.pkg);
        if (launch == null) launch = pm.getLaunchIntentForPackage(p.pkg);
        if (launch != null) start(c, launch);
    }

    /**
     * Stremio titles open on their detail page: Stremio takes stremio:///detail/{type}/{id}/{videoId},
     * Nuvio takes nuvio://detail/{type}/{id} (its stremio:// handler only installs add-ons).
     */
    static void openStremio(Context c, Item it, Provider p) {
        String type = it.type.equals("tv") ? "series" : "movie";
        String url = p.id == NUVIO_ID ? "nuvio://detail/" + type + "/" + it.link
                : "stremio:///detail/" + type + "/" + it.link + (type.equals("movie") ? "/" + it.link : "");
        PackageManager pm = c.getPackageManager();
        Intent i = view(url, p.pkg);
        if (i.resolveActivity(pm) != null && start(c, i)) return;
        Intent launch = pm.getLeanbackLaunchIntentForPackage(p.pkg);
        if (launch == null) launch = pm.getLaunchIntentForPackage(p.pkg);
        if (launch != null) start(c, launch);
    }

    static Intent view(String url, String pkg) {
        return new Intent(Intent.ACTION_VIEW, Uri.parse(url)).setPackage(pkg);
    }

    static boolean start(Context c, Intent i) {
        try {
            c.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            return true;
        } catch (ActivityNotFoundException | SecurityException e) {
            return false;
        }
    }
}
