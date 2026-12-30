package com.tvappos.launcher;

import android.content.Context;
import android.net.Uri;
import java.io.*;
import java.net.*;
import java.util.*;

/** Optional downloadable NASA footage. No video payload is included in the APK. */
final class ScreenSaverMedia {
    static final String ID="orbit-2025";
    static final String[] LANDSCAPE_IDS={"landscape-0","landscape-1","landscape-2","landscape-3","landscape-4","fiery-mountain-reflections-at-sunset-ol-3840x2400.jpg"};
    static final String[] LANDSCAPE_NAMES={"Landscape 1","Landscape 2","Landscape 3","Landscape 4","Landscape 5","Mountain at Sunset"};
    static final String URL="https://upload.wikimedia.org/wikipedia/commons/5/53/Five_Minutes_in_Orbit_%28154728%29.webm";
    static final String SOURCE="https://commons.wikimedia.org/wiki/File:Five_Minutes_in_Orbit_%28154728%29.webm";
    static final long LIMIT=128L*1024*1024;
    static File directory(Context c){File dir=new File(c.getCacheDir(),"aerials");dir.mkdirs();return dir;}
    static File orbit(Context c){return new File(directory(c),ID+".webm");}
    static boolean available(Context c){return orbit(c).isFile()&&orbit(c).length()>1024;}
    static boolean vp9(){for(android.media.MediaCodecInfo codec:new android.media.MediaCodecList(android.media.MediaCodecList.REGULAR_CODECS).getCodecInfos())if(!codec.isEncoder())for(String type:codec.getSupportedTypes())if(type.equals("video/x-vnd.on2.vp9"))return true;return false;}
    static synchronized boolean download(Context c){
        File target=orbit(c),temp=new File(directory(c),ID+".part");if(available(c))return true;HttpURLConnection connection=null;
        try{connection=(HttpURLConnection)new URL(URL).openConnection();connection.setConnectTimeout(15000);connection.setReadTimeout(15000);connection.setRequestProperty("User-Agent","tvappOSPreview/0.26 (optional NASA screensaver)");connection.connect();if(connection.getResponseCode()!=200||connection.getContentLengthLong()>LIMIT)return false;long bytes=0;byte[] buffer=new byte[32768];try(InputStream in=connection.getInputStream();OutputStream out=new FileOutputStream(temp)){int n;while((n=in.read(buffer))!=-1){if(Thread.currentThread().isInterrupted())return false;bytes+=n;if(bytes>LIMIT)return false;out.write(buffer,0,n);}}if(bytes<1024)return false;return temp.renameTo(target);
        }catch(Exception ignored){return false;}finally{if(connection!=null)connection.disconnect();temp.delete();}
    }
    static void clear(Context c){File[] files=directory(c).listFiles();if(files!=null)for(File f:files)f.delete();}
    static boolean hidden(Context c,String id){return c.getSharedPreferences("screensaver",0).getStringSet("hidden",Collections.emptySet()).contains(id);}
    static void hide(Context c,String id){android.content.SharedPreferences p=c.getSharedPreferences("screensaver",0);Set<String> hidden=new HashSet<>(p.getStringSet("hidden",Collections.emptySet()));if(!hidden.remove(id))hidden.add(id);p.edit().putStringSet("hidden",hidden).apply();}
}
