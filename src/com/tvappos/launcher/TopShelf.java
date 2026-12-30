package com.tvappos.launcher;

import android.graphics.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.util.concurrent.*;

/** Per-owner artwork, independent of playback history. Decoding never runs during focus drawing. */
final class TopShelf {
    final MainActivity a;
    final FrameLayout view,details;
    ImageView front,back;
    final TextView title,provider,open;
    final View shade,expandIndicator;
    final ImageView albumCover,wordmark;
    final TextView albumTitle,albumArtist;final MotionValue expansion;
    final ExecutorService worker=Executors.newFixedThreadPool(2);
    volatile int generation;
    Bitmap blurred;
    MainActivity.AppEntry owner;
    List<Suggestions.Item> items=Collections.emptyList();
    int index;
    boolean full,alive=true;
    String neutralWallpaper="";
    private final Runnable rotate=()->step(1,false);
    TopShelf(MainActivity a){
        this.a=a;view=new FrameLayout(a);front=image();back=image();view.addView(back,a.match());view.addView(front,a.match());
        shade=new View(a);shade.setBackground(new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0x080B0C0E,0,0xB3101114}));view.addView(shade,a.match());
        wordmark=new ImageView(a);wordmark.setScaleType(ImageView.ScaleType.FIT_START);FrameLayout.LayoutParams wm=new FrameLayout.LayoutParams(a.dp(282),a.dp(76));wm.leftMargin=a.dp(48);wm.topMargin=a.dp(86);view.addView(wordmark,wm);
        albumCover=new ImageView(a);albumCover.setScaleType(ImageView.ScaleType.FIT_CENTER);FrameLayout.LayoutParams cover=new FrameLayout.LayoutParams(a.dp(280),a.dp(280));cover.leftMargin=a.dp(615);cover.topMargin=a.dp(75);view.addView(albumCover,cover);albumCover.setVisibility(View.GONE);
        albumTitle=TvStyle.text(a,"",31,"display");FrameLayout.LayoutParams at=new FrameLayout.LayoutParams(a.dp(480),-2);at.leftMargin=a.dp(48);at.topMargin=a.dp(140);view.addView(albumTitle,at);
        albumArtist=TvStyle.text(a,"",19,"medium");FrameLayout.LayoutParams aa=new FrameLayout.LayoutParams(a.dp(480),-2);aa.leftMargin=a.dp(48);aa.topMargin=a.dp(240);view.addView(albumArtist,aa);
        // Small affordance visible in the tvOS 26 Home reference; its fade is an approximation.
        expandIndicator=new View(a){final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);protected void onDraw(Canvas c){super.onDraw(c);pen.setColor(0xCCFFFFFF);pen.setStyle(Paint.Style.STROKE);pen.setStrokeCap(Paint.Cap.ROUND);pen.setStrokeJoin(Paint.Join.ROUND);pen.setStrokeWidth(a.dp(2));Path mark=new Path();mark.moveTo(getWidth()*.18f,getHeight()*.65f);mark.lineTo(getWidth()*.5f,getHeight()*.32f);mark.lineTo(getWidth()*.82f,getHeight()*.65f);c.drawPath(mark,pen);}};
        FrameLayout.LayoutParams hint=new FrameLayout.LayoutParams(a.dp(31),a.dp(14),Gravity.TOP|Gravity.CENTER_HORIZONTAL);hint.topMargin=a.dp(369);view.addView(expandIndicator,hint);expandIndicator.setVisibility(View.GONE);
        details=new FrameLayout(a);view.addView(details,a.match());
        provider=TvStyle.text(a,"",14,"semibold");FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(-2,-2);p.leftMargin=a.dp(48);p.topMargin=a.dp(345);details.addView(provider,p);
        title=TvStyle.text(a,"",35,"display");title.setMaxWidth(a.dp(450));title.setMaxLines(2);title.setEllipsize(android.text.TextUtils.TruncateAt.END);FrameLayout.LayoutParams t=new FrameLayout.LayoutParams(-2,-2);t.leftMargin=a.dp(48);t.topMargin=a.dp(373);details.addView(title,t);
        open=ShellStyle.button(a,"Open",this::open);FrameLayout.LayoutParams b=new FrameLayout.LayoutParams(a.dp(190),a.dp(46));b.leftMargin=a.dp(48);b.topMargin=a.dp(452);details.addView(open,b);details.setVisibility(View.GONE);
        expansion=new MotionValue(0,v->{if(a.home!=null)a.home.fullProgress(v);details.setAlpha(v);details.setVisibility(v<=0?View.GONE:View.VISIBLE);albumTitle.setAlpha(1-v);albumArtist.setAlpha(1-v);});
    }
    ImageView image(){return new FocalImageView(a);}
    void select(MainActivity.AppEntry app){
        if(owner!=null&&owner.key.equals(app.key)){
            if(items.isEmpty()&&!a.prefs.getString("wallpaper","landscape-0").equals(neutralWallpaper)){neutral();return;}
            if(items.size()>1&&a.isActive()&&!full&&a.prefs.getBoolean("shelf_rotate",true)){a.handler.removeCallbacks(rotate);a.handler.postDelayed(rotate,ShellMotion.SHELF_ROTATE_MS);}return;
        }
        owner=app;index=0;items=Collections.emptyList();a.heroItems=new ArrayList<>();a.handler.removeCallbacks(rotate);int request=++generation;
        worker.execute(()->{
            if(request!=generation||!alive)return;
            List<Suggestions.Item> next=ShelfArtwork.forApp(a,app.pkg,app.key,app.label);
            if(next.isEmpty()&&!app.pkg.isEmpty()&&AppRows.enabled(a)){
                List<Suggestions.Item> own=AppRows.load(a).byApp.get(app.pkg);if(own!=null)next=new ArrayList<>(own);
            }
            if(next.isEmpty()){
                Suggestions.Item fallback=ShelfArtwork.brandFallback(a,app.pkg,app.key,app.label);
                if(fallback!=null)next.add(fallback);
            }
            final List<Suggestions.Item> loaded=next;
            a.handler.post(()->{if(!alive||request!=generation)return;items=loaded;a.heroItems=new ArrayList<>(loaded);if(items.isEmpty()){neutral();if(full)collapse();}else{display(request);indicator(true);}});
        });
    }
    void neutral(){
        indicator(false);wordmark.setImageDrawable(null);albumCover.setImageDrawable(null);albumTitle.setText("");albumArtist.setText("");front.animate().cancel();back.animate().cancel();
        String wallpaper=a.prefs.getString("wallpaper","landscape-0");neutralWallpaper=wallpaper;int request=++generation;
        Bitmap fallback=MainActivity.makeWallpaperBase(wallpaper);front.setImageBitmap(fallback);((FocalImageView)front).focal(.5f,.5f);front.setAlpha(1f);back.setImageDrawable(null);blurred=null;ClassicMaterial.changed();title.setText("");
        if(wallpaper.startsWith("landscape-")||wallpaper.endsWith(".jpg"))worker.execute(()->{Bitmap image=ShelfArtwork.image(a,wallpaper,a.screenW);if(image==null)image=fallback;int width=Ui.blurWidth(a);Bitmap diffuse=Ui.blur(image,width,Math.round(width*9f/16f),Math.max(8,width/64),3);Bitmap finalImage=image,finalBlur=diffuse;a.handler.post(()->{if(!alive||request!=generation)return;front.setImageBitmap(finalImage);blurred=finalBlur;ClassicMaterial.changed();if(a.home!=null)a.home.onBackdropChanged();});});
    }
    void display(int request){
        if(items.isEmpty())return;Suggestions.Item item=items.get(index);MainActivity.AppEntry selected=owner;
        worker.execute(()->{
            if(request!=generation||!alive)return;
            boolean appBrand=item.layout.equals("app-brand");Bitmap raw;
            if(appBrand){android.graphics.drawable.Drawable art=IconPack.artwork(a,item.backdrop.substring("icon:".length()),a.dp(420));raw=art instanceof android.graphics.drawable.BitmapDrawable?((android.graphics.drawable.BitmapDrawable)art).getBitmap():null;}else raw=Suggestions.image(a,item.backdrop,"original",ImageBudget.artworkWidth(a.screenW));
            Bitmap frame=raw;
            if(appBrand){String wallpaper=a.prefs.getString("wallpaper","landscape-0");Bitmap scene=wallpaper.startsWith("landscape-")||wallpaper.endsWith(".jpg")?ShelfArtwork.image(a,wallpaper,a.screenW):null;frame=scene==null?MainActivity.makeWallpaperBase(wallpaper):scene;}
            if(raw!=null&&(item.layout.equals("album")||item.layout.equals("brand")))frame=Ui.blur(raw,320,180,6,3);
            Bitmap logo=item.logo==null||item.logo.isEmpty()?null:Suggestions.image(a,item.logo,"",a.dp(620));
            int blurWidth=Ui.blurWidth(a);Bitmap blur=frame==null?null:Ui.blur((raw!=null&&(item.layout.equals("album")||item.layout.equals("brand")))?raw:frame,blurWidth,Math.round(blurWidth*9f/16f),Math.max(8,blurWidth/68),3);final Bitmap result=frame;final Bitmap sharpCover=raw;
            a.handler.post(()->{
                if(!alive||request!=generation)return;
                if(result==null){if(full)collapse();items=Collections.emptyList();a.heroItems.clear();neutral();return;}
                blurred=blur;
                ImageView previous=front;front=back;back=previous;
                front.animate().cancel();back.animate().cancel();front.setImageBitmap(result);((FocalImageView)front).focal(item.focalX,item.focalY);front.bringToFront();
                ClassicMaterial.changed();if(a.home!=null)a.home.onBackdropChanged();
                // Keep text/scrims above the crossfade buffers.
                front.setAlpha(0f);front.animate().alpha(1).setDuration(Motion.d(ShellMotion.SHELF_CROSSFADE_MS)).setInterpolator(Motion.SETTLE).withEndAction(()->{if(request==generation)back.setImageDrawable(null);}).start();
                shade.bringToFront();wordmark.setImageBitmap(logo);wordmark.bringToFront();boolean appTile=item.layout.equals("app-brand"),musical=item.layout.equals("album")||item.layout.equals("brand");albumCover.setVisibility(musical||appTile?View.VISIBLE:View.GONE);albumCover.setImageBitmap(musical||appTile?sharpCover:null);albumCover.setBackground(TvStyle.rounded(a,0xFF202124,appTile?18:12));albumCover.setClipToOutline(true);albumCover.setScaleType(appTile?ImageView.ScaleType.FIT_XY:ImageView.ScaleType.FIT_CENTER);FrameLayout.LayoutParams cover=(FrameLayout.LayoutParams)albumCover.getLayoutParams();if(appTile){cover.width=a.dp(420);cover.height=a.dp(252);cover.gravity=Gravity.TOP|Gravity.LEFT;cover.leftMargin=a.dp(48);cover.topMargin=a.dp(160);}else{cover.width=a.dp(280);cover.height=a.dp(280);cover.gravity=Gravity.TOP|Gravity.LEFT;cover.leftMargin=a.dp(615);cover.topMargin=a.dp(75);}albumCover.setLayoutParams(cover);albumTitle.setVisibility(musical?View.VISIBLE:View.GONE);albumArtist.setVisibility(musical?View.VISIBLE:View.GONE);albumTitle.setText(musical?item.title:"");albumArtist.setText(musical?item.overview:"");albumCover.bringToFront();albumTitle.bringToFront();albumArtist.bringToFront();expandIndicator.bringToFront();details.bringToFront();
                provider.setText(selected.label);title.setText(item.title);open.setText(Texts.get(a,"Open")+" "+selected.label);
                // A title marked as branded can still lack a usable logo (offline or missing art).
                // Keep its name visible in the expanded shelf instead of leaving a blank panel.
                title.setVisibility(logo!=null?View.GONE:View.VISIBLE);
                a.handler.removeCallbacks(rotate);if(items.size()>1&&a.isActive()&&!full&&a.prefs.getBoolean("shelf_rotate",true))a.handler.postDelayed(rotate,ShellMotion.SHELF_ROTATE_MS);
            });
        });
    }
    void step(int direction,boolean user){if(items.isEmpty())return;index=(index+direction+items.size())%items.size();display(++generation);}
    void indicator(boolean show){boolean top=a.home!=null&&a.home.folder==null&&a.home.focused<a.home.columns;expandIndicator.setVisibility(show&&top&&!full&&!items.isEmpty()?View.VISIBLE:View.GONE);}
    void expand(){
        if(items.isEmpty())return;
        full=true;
        indicator(false);
        a.handler.removeCallbacks(rotate);
        a.home.fullShelf(true);
        // A GONE ancestor cannot accept focus before the spring's first frame.
        details.setVisibility(View.VISIBLE);
        details.setDescendantFocusability(ViewGroup.FOCUS_AFTER_DESCENDANTS);
        open.requestFocus();
        expansion.to(1);
    }
    void collapse(){
        full=false;
        details.setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
        a.home.fullShelf(false);
        expansion.to(0);
        indicator(true);
        a.home.restoreFocus();
    }
    void open(){if(owner==null||items.isEmpty())return;Suggestions.Item it=items.get(index);
        if(it.link!=null&&!it.link.isEmpty()&&!owner.pkg.isEmpty()){
            android.content.Intent i=new android.content.Intent(android.content.Intent.ACTION_VIEW,android.net.Uri.parse(it.link)).setPackage(owner.pkg).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
            if(i.resolveActivity(a.getPackageManager())!=null){a.noteLaunched(owner.pkg);a.noteRecent(owner.key);a.startSafe(i);return;}}
        a.launchAnimated(open,owner);
    }
    void pause(){a.handler.removeCallbacks(rotate);}
    void destroy(){alive=false;generation++;expansion.stop();pause();worker.shutdownNow();front.setImageDrawable(null);back.setImageDrawable(null);blurred=null;}
}
