package com.tvappos.launcher;

import android.graphics.Bitmap;
import android.util.LruCache;

/** One decoded-image cache shared by icons and editorial art. Views retain displayed frames. */
final class ImageBudget {
    private static final int LIMIT=(int)Math.min(48L*1024*1024,Runtime.getRuntime().maxMemory()/5);
    private static final LruCache<String,Bitmap> cache=new LruCache<String,Bitmap>(LIMIT){
        protected int sizeOf(String key,Bitmap bitmap){return bitmap.getAllocationByteCount();}
    };
    static int artworkWidth(int width){return Runtime.getRuntime().maxMemory()<256L*1024*1024?Math.min(width,1920):width;}
    static Bitmap get(String key){return cache.get(key);}
    static void put(String key,Bitmap bitmap){if(bitmap!=null&&bitmap.getAllocationByteCount()<=LIMIT)cache.put(key,bitmap);}
    static void trim(int level){if(level>=android.content.ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW)cache.evictAll();}
}
