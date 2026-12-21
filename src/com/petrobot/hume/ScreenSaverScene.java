package com.petrobot.hume;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.widget.*;
import java.io.InputStream;
import java.util.concurrent.*;
import org.json.JSONArray;

/** Offline still-image screensaver. No frame loop or unbounded original-photo decode. */
final class ScreenSaverScene extends FrameLayout {
    final ImageView image;
    final TextClock clock;
    final Handler handler=new Handler(Looper.getMainLooper());
    final ExecutorService worker=Executors.newSingleThreadExecutor();
    boolean alive=true;
    int index,request;
    final Runnable advance=()->showNext();
    ScreenSaverScene(Context c){super(c);setBackgroundColor(0xFF000000);image=new ImageView(c);image.setScaleType(ImageView.ScaleType.CENTER_CROP);addView(image,new LayoutParams(-1,-1));clock=new TextClock(c);clock.setFormat12Hour("h:mm");clock.setFormat24Hour("HH:mm");clock.setTextColor(0xE6FFFFFF);clock.setTypeface(Ui.font(c,"medium"));Ui.textSize(clock,30);clock.setShadowLayer(3,0,2,0xA0000000);LayoutParams cp=new LayoutParams(-2,-2,Gravity.RIGHT|Gravity.BOTTOM);cp.rightMargin=Ui.px(c,48);cp.bottomMargin=Ui.px(c,38);addView(clock,cp);clock.setVisibility(c.getSharedPreferences("screensaver",0).getBoolean("clock",true)?VISIBLE:GONE);index=c.getSharedPreferences("screensaver",0).getInt("landscape",0);showNext();}
    void showNext(){int generation=++request;int art=index++%5;Context c=getContext();worker.execute(()->{
        Bitmap bitmap=null;try{if(c.getSharedPreferences("screensaver",0).getBoolean("photos",false)){JSONArray photos=new JSONArray(Profiles.homePrefs(c).getString("gallery_photos","[]"));if(photos.length()>0)bitmap=photo(c,photos.getString(art%photos.length()),1920);}}catch(Exception ignored){}
        if(bitmap==null)bitmap=ShelfArtwork.image(c,"landscape-"+art,1920);final Bitmap result=bitmap;handler.post(()->{if(!alive||request!=generation)return;image.setImageBitmap(result);handler.postDelayed(advance,25000);});});}
    static Bitmap photo(Context c,String uri,int width){try{BitmapFactory.Options opts=new BitmapFactory.Options();opts.inJustDecodeBounds=true;try(InputStream in=c.getContentResolver().openInputStream(Uri.parse(uri))){BitmapFactory.decodeStream(in,null,opts);}opts.inSampleSize=1;while(opts.outWidth/(opts.inSampleSize*2)>=width)opts.inSampleSize*=2;opts.inJustDecodeBounds=false;try(InputStream in=c.getContentResolver().openInputStream(Uri.parse(uri))){return BitmapFactory.decodeStream(in,null,opts);}}catch(Exception e){return null;}}
    void release(){alive=false;request++;handler.removeCallbacksAndMessages(null);worker.shutdownNow();image.setImageDrawable(null);}
}
