package com.tvappos.launcher;

import android.content.Context;
import android.graphics.*;
import android.view.View;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;

/** Private, profile-scoped snapshots of tvappOS-owned windows only. External apps never enter here. */
final class RecentSnapshots {
    private static final ExecutorService io=Executors.newSingleThreadExecutor();
    static File directory(Context c){File dir=new File(c.getCacheDir(),"recent-windows");dir.mkdirs();return dir;}
    static File file(Context c,String profile,String screen){return new File(directory(c),profile+"-"+screen+".jpg");}
    static void save(Context c,View window,String screen){
        if(window.getWidth()<1||window.getHeight()<1)return;String profile=Profiles.current(c).id;int width=Math.min(1280,window.getWidth()),height=Math.round(width*window.getHeight()/(float)window.getWidth());Bitmap frame=Bitmap.createBitmap(width,height,Bitmap.Config.RGB_565);Canvas canvas=new Canvas(frame);canvas.scale(width/(float)window.getWidth(),height/(float)window.getHeight());window.draw(canvas);Context app=c.getApplicationContext();io.execute(()->{File f=file(app,profile,screen);File temp=new File(f.getPath()+".part");try(FileOutputStream out=new FileOutputStream(temp)){frame.compress(Bitmap.CompressFormat.JPEG,90,out);}catch(Exception ignored){}finally{frame.recycle();}if(temp.length()>0)temp.renameTo(f);trim(app);});
    }
    static Bitmap read(Context c,String key,int width){if(!key.startsWith("native:"))return null;File f=file(c,Profiles.current(c).id,key.substring(7));if(!f.isFile())return null;BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;BitmapFactory.decodeFile(f.getPath(),o);o.inSampleSize=1;while(o.outWidth/(o.inSampleSize*2)>=width)o.inSampleSize*=2;o.inJustDecodeBounds=false;return BitmapFactory.decodeFile(f.getPath(),o);}
    static void trim(Context c){File[] files=directory(c).listFiles();if(files==null)return;Arrays.sort(files,Comparator.comparingLong(File::lastModified));long bytes=0;for(File f:files)bytes+=f.length();for(File f:files)if(bytes>12L*1024*1024){long size=f.length();if(f.delete())bytes-=size;}}
}
