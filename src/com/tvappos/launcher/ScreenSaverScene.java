package com.tvappos.launcher;

import android.content.Context;
import android.graphics.*;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.*;
import org.json.JSONArray;

/** Still/local-photo sequences and optional downloaded footage, with bounded decode and fallback. */
final class ScreenSaverScene extends FrameLayout implements TextureView.SurfaceTextureListener {
    final ImageView image,previous;final TextClock clock;final TextureView video;
    final Handler handler=new Handler(Looper.getMainLooper());final ExecutorService worker=Executors.newSingleThreadExecutor();
    final ArrayList<String> sources=new ArrayList<>();boolean alive=true;int index,request;MediaPlayer player;Surface surface;
    final Runnable advance=()->step(1);
    ScreenSaverScene(Context c){
        super(c);setBackgroundColor(0xFF000000);previous=new ImageView(c);previous.setScaleType(ImageView.ScaleType.CENTER_CROP);addView(previous,new LayoutParams(-1,-1));image=new ImageView(c);image.setScaleType(ImageView.ScaleType.CENTER_CROP);addView(image,new LayoutParams(-1,-1));video=new TextureView(c);video.setOpaque(false);video.setSurfaceTextureListener(this);addView(video,new LayoutParams(-1,-1));video.setVisibility(GONE);
        clock=new TextClock(c);clock.setFormat12Hour("h:mm");clock.setFormat24Hour("HH:mm");clock.setTextColor(0xE6FFFFFF);clock.setTypeface(Ui.font(c,"medium"));boolean portrait=c.getSharedPreferences("screensaver",0).getBoolean("portrait_clock",false);Ui.textSize(clock,portrait?90:30);clock.setShadowLayer(3,0,2,0xA0000000);LayoutParams cp=new LayoutParams(-2,-2,portrait?Gravity.TOP|Gravity.CENTER_HORIZONTAL:Gravity.RIGHT|Gravity.BOTTOM);cp.rightMargin=portrait?0:Ui.px(c,48);cp.bottomMargin=Ui.px(c,38);cp.topMargin=portrait?Ui.px(c,55):0;addView(clock,cp);clock.setVisibility(c.getSharedPreferences("screensaver",0).getBoolean("clock",true)?VISIBLE:GONE);
        android.content.SharedPreferences p=c.getSharedPreferences("screensaver",0);
        if(p.getBoolean("photos",false))try{JSONArray photos=new JSONArray(Profiles.homePrefs(c).getString("gallery_photos","[]"));for(int i=0;i<photos.length();i++)sources.add(photos.getString(i));}catch(Exception ignored){}
        if(sources.isEmpty())for(String id:ScreenSaverMedia.LANDSCAPE_IDS)if(!ScreenSaverMedia.hidden(c,id))sources.add(id);
        if(sources.isEmpty())sources.add("");int selected=Math.max(0,Math.min(ScreenSaverMedia.LANDSCAPE_IDS.length-1,p.getInt("landscape",0)));index=Math.max(0,sources.indexOf(ScreenSaverMedia.LANDSCAPE_IDS[selected]));show();
    }
    void showNext(){step(1);}
    void step(int delta){handler.removeCallbacks(advance);index=Math.floorMod(index+delta,sources.size());stopVideo();show();}
    void show(){
        int generation=++request;Context c=getContext();String source=sources.get(Math.floorMod(index,sources.size()));int width=Math.min(Ui.screen(c).x,Runtime.getRuntime().maxMemory()<192L*1024*1024?1920:3840);
        worker.execute(()->{Bitmap bitmap=source.isEmpty()?null:source.startsWith("content:")?photo(c,source,width):ShelfArtwork.image(c,source,width);if(bitmap==null)bitmap=MainActivity.makeWallpaperBase("dark");final Bitmap result=bitmap;handler.post(()->{if(!alive||request!=generation)return;previous.setImageDrawable(image.getDrawable());image.animate().cancel();image.setImageBitmap(result);image.setAlpha(0);image.animate().alpha(1).setDuration(Motion.d(ShellMotion.SCREENSAVER_FADE_MS)).setInterpolator(Motion.SETTLE).withEndAction(()->previous.setImageDrawable(null)).start();if(c.getSharedPreferences("screensaver",0).getBoolean("video",false)&&ScreenSaverMedia.available(c)&&ScreenSaverMedia.vp9()&&!ScreenSaverMedia.hidden(c,ScreenSaverMedia.ID)){video.setVisibility(VISIBLE);if(video.isAvailable())playVideo(video.getSurfaceTexture());}else handler.postDelayed(advance,Motion.d(ShellMotion.SCREENSAVER_HOLD_MS));});});
    }
    void playVideo(SurfaceTexture texture){if(!alive||player!=null||texture==null)return;MediaPlayer next=new MediaPlayer();player=next;surface=new Surface(texture);try{next.setSurface(surface);next.setVolume(0,0);next.setDataSource(ScreenSaverMedia.orbit(getContext()).getAbsolutePath());next.setOnPreparedListener(p->{if(alive&&player==p){fit(p.getVideoWidth(),p.getVideoHeight());p.start();}});next.setOnVideoSizeChangedListener((p,w,h)->fit(w,h));next.setOnCompletionListener(p->{stopVideo();handler.postDelayed(advance,ShellMotion.SCREENSAVER_ADVANCE_MS);});next.setOnErrorListener((p,w,e)->{stopVideo();handler.postDelayed(advance,ShellMotion.SCREENSAVER_HOLD_MS);return true;});next.prepareAsync();}catch(Exception ignored){stopVideo();handler.postDelayed(advance,ShellMotion.SCREENSAVER_HOLD_MS);}}
    void fit(int width,int height){if(width<1||height<1||video.getWidth()<1)return;float scale=Math.max(video.getWidth()/(float)width,video.getHeight()/(float)height);Matrix matrix=new Matrix();matrix.setScale(width*scale/video.getWidth(),height*scale/video.getHeight(),video.getWidth()/2f,video.getHeight()/2f);video.setTransform(matrix);}
    void stopVideo(){if(player!=null){player.reset();player.release();player=null;}if(surface!=null){surface.release();surface=null;}video.setVisibility(GONE);}
    public void onSurfaceTextureAvailable(SurfaceTexture s,int w,int h){playVideo(s);}
    public void onSurfaceTextureSizeChanged(SurfaceTexture s,int w,int h){if(player!=null)try{fit(player.getVideoWidth(),player.getVideoHeight());}catch(Exception ignored){}}
    public boolean onSurfaceTextureDestroyed(SurfaceTexture s){stopVideo();return true;}
    public void onSurfaceTextureUpdated(SurfaceTexture s){}
    static Bitmap photo(Context c,String uri,int width){try{BitmapFactory.Options opts=new BitmapFactory.Options();opts.inJustDecodeBounds=true;try(InputStream in=c.getContentResolver().openInputStream(Uri.parse(uri))){BitmapFactory.decodeStream(in,null,opts);}opts.inSampleSize=1;while(opts.outWidth/(opts.inSampleSize*2)>=width)opts.inSampleSize*=2;opts.inJustDecodeBounds=false;try(InputStream in=c.getContentResolver().openInputStream(Uri.parse(uri))){return BitmapFactory.decodeStream(in,null,opts);}}catch(Exception e){return null;}}
    void release(){alive=false;request++;handler.removeCallbacksAndMessages(null);worker.shutdownNow();stopVideo();image.setImageDrawable(null);previous.setImageDrawable(null);}
}
