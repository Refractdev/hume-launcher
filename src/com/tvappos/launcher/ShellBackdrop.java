package com.tvappos.launcher;

import android.app.Activity;
import android.graphics.Bitmap;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.util.LruCache;
import java.lang.ref.WeakReference;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Static, pre-blurred wallpaper for launcher-owned pages outside the Home activity. */
final class ShellBackdrop {
    private static final ExecutorService worker=Executors.newSingleThreadExecutor();
    private static final LruCache<String,Bitmap> cache=new LruCache<String,Bitmap>(12*1024*1024){
        @Override protected int sizeOf(String key,Bitmap bitmap){return bitmap.getByteCount();}
    };
    private ShellBackdrop(){}

    static void apply(Activity activity,FrameLayout root,int tint){
        root.setBackground(ShellStyle.background());
        if(Profiles.homePrefs(activity).getBoolean("reduce_transparency",false))return;
        String wallpaper=Profiles.homePrefs(activity).getString("wallpaper","landscape-0");
        if(!(wallpaper.startsWith("landscape-")||wallpaper.endsWith(".jpg")))wallpaper="landscape-0";
        final String source=wallpaper;
        int screenW=Ui.screen(activity).x,screenH=Ui.screen(activity).y;
        int width=Math.min(screenW,Ui.blurWidth(activity));
        int height=Math.max(1,Math.round(width*screenH/(float)screenW));
        String key=source+":"+width+"x"+height;
        ImageView image=new ImageView(activity);image.setScaleType(ImageView.ScaleType.CENTER_CROP);image.setAlpha(0);
        root.addView(image,0,new FrameLayout.LayoutParams(-1,-1));
        View veil=new View(activity);veil.setBackgroundColor(tint);root.addView(veil,1,new FrameLayout.LayoutParams(-1,-1));
        Bitmap cached=cache.get(key);
        if(cached!=null){show(activity,root,image,cached);return;}
        WeakReference<Activity> host=new WeakReference<>(activity);WeakReference<FrameLayout> owner=new WeakReference<>(root);WeakReference<ImageView> target=new WeakReference<>(image);
        worker.execute(()->{
            Activity context=host.get();if(context==null)return;
            Bitmap sharp=ShelfArtwork.image(context,source,width);
            Bitmap blurred=sharp==null?null:Ui.blur(sharp,width,height,Math.max(8,width/68),3);
            if(blurred==null)return;
            cache.put(key,blurred);
            context.runOnUiThread(()->{FrameLayout frame=owner.get();ImageView view=target.get();if(frame!=null&&view!=null&&view.getParent()==frame)show(context,frame,view,blurred);});
        });
    }
    private static void show(Activity activity,FrameLayout root,ImageView image,Bitmap bitmap){
        if(image.getParent()!=root)return;
        image.setImageBitmap(bitmap);
        image.animate().cancel();
        image.animate().alpha(1).setDuration(Motion.d(ShellMotion.BACKDROP_FADE_MS)).setInterpolator(Motion.SETTLE).start();
    }
}
