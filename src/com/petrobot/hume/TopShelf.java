package com.petrobot.hume;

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
    final TextView hint,title,provider,open;
    final View shade;
    final ExecutorService worker=Executors.newFixedThreadPool(2);
    volatile int generation;
    Bitmap blurred;
    MainActivity.AppEntry owner;
    List<Suggestions.Item> items=Collections.emptyList();
    int index;
    boolean full,alive=true;
    private final Runnable rotate=()->step(1,false);
    TopShelf(MainActivity a){
        this.a=a;view=new FrameLayout(a);front=image();back=image();view.addView(back,a.match());view.addView(front,a.match());
        shade=new View(a);shade.setBackground(new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0x13000000,0,0xB309101C}));view.addView(shade,a.match());
        details=new FrameLayout(a);view.addView(details,a.match());
        provider=TvStyle.text(a,"",14,"semibold");FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(-2,-2);p.leftMargin=a.dp(48);p.topMargin=a.dp(75);details.addView(provider,p);
        title=TvStyle.text(a,"",35,"display");title.setMaxWidth(a.dp(450));FrameLayout.LayoutParams t=new FrameLayout.LayoutParams(-2,-2);t.leftMargin=a.dp(48);t.topMargin=a.dp(110);details.addView(title,t);
        open=TvStyle.button(a,"Open",this::open);FrameLayout.LayoutParams b=new FrameLayout.LayoutParams(a.dp(190),a.dp(46));b.leftMargin=a.dp(48);b.topMargin=a.dp(222);details.addView(open,b);details.setVisibility(View.GONE);
        hint=TvStyle.text(a,"↑  Full screen",11,"medium");hint.setTextColor(0xBFFFFFFF);hint.setGravity(Gravity.CENTER);FrameLayout.LayoutParams h=new FrameLayout.LayoutParams(-1,a.dp(25));h.topMargin=a.dp(365);view.addView(hint,h);hint.setVisibility(View.GONE);
    }
    ImageView image(){ImageView v=new ImageView(a);v.setScaleType(ImageView.ScaleType.CENTER_CROP);return v;}
    void select(MainActivity.AppEntry app){
        if(owner!=null&&owner.key.equals(app.key)){if(items.size()>1&&a.isActive()&&!full&&a.prefs.getBoolean("shelf_rotate",true)){a.handler.removeCallbacks(rotate);a.handler.postDelayed(rotate,12000);}return;}
        owner=app;index=0;items=Collections.emptyList();a.heroItems=new ArrayList<>();a.handler.removeCallbacks(rotate);int request=++generation;
        worker.execute(()->{
            if(request!=generation||!alive)return;
            List<Suggestions.Item> next=ShelfArtwork.forApp(a,app.pkg,app.key,app.label);
            if(next.isEmpty()&&!app.pkg.isEmpty()&&AppRows.enabled(a)){
                List<Suggestions.Item> own=AppRows.load(a).byApp.get(app.pkg);if(own!=null)next=new ArrayList<>(own);
            }
            final List<Suggestions.Item> loaded=next;
            a.handler.post(()->{if(!alive||request!=generation)return;items=loaded;a.heroItems=new ArrayList<>(loaded);hint.setVisibility(items.isEmpty()?View.GONE:View.VISIBLE);if(items.isEmpty()){neutral();if(full)collapse();}else display(request);});
        });
    }
    void neutral(){front.animate().cancel();back.animate().cancel();front.setImageBitmap(MainActivity.makeWallpaperBase(a.prefs.getString("wallpaper","dark")));front.setAlpha(1f);back.setImageDrawable(null);blurred=null;ClassicMaterial.changed();title.setText("");}
    void display(int request){
        if(items.isEmpty())return;Suggestions.Item item=items.get(index);MainActivity.AppEntry selected=owner;
        worker.execute(()->{
            if(request!=generation||!alive)return;
            Bitmap raw=Suggestions.image(a,item.backdrop,"w1280",Math.min(1920,a.screenW));Bitmap frame=raw;
            if(raw!=null&&item.layout.equals("album"))frame=albumFrame(raw);
            Bitmap blur=frame==null?null:Ui.blur(frame,192,108,5,3);final Bitmap result=frame;
            a.handler.post(()->{
                if(!alive||request!=generation)return;
                if(result==null){neutral();hint.setVisibility(View.GONE);return;}
                blurred=blur;ClassicMaterial.changed();
                ImageView previous=front;front=back;back=previous;
                front.animate().cancel();back.animate().cancel();front.setImageBitmap(result);front.bringToFront();
                // Keep text/scrims above the crossfade buffers.
                front.setAlpha(0f);front.animate().alpha(1).setDuration(Motion.d(380)).setInterpolator(Motion.SETTLE).withEndAction(()->{if(request==generation)back.setImageDrawable(null);}).start();
                shade.bringToFront();details.bringToFront();hint.bringToFront();
                provider.setText(selected.label);title.setText(item.title);
                boolean branded=item.wordmark;title.setVisibility(branded?View.GONE:View.VISIBLE);
                a.handler.removeCallbacks(rotate);if(items.size()>1&&a.isActive()&&!full&&a.prefs.getBoolean("shelf_rotate",true))a.handler.postDelayed(rotate,12000);
            });
        });
    }
    Bitmap albumFrame(Bitmap cover){
        Bitmap b=Bitmap.createBitmap(1280,720,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(b);Paint p=new Paint(3);
        Bitmap diffuse=Ui.blur(cover,192,108,6,3);c.drawBitmap(diffuse,null,new Rect(0,0,1280,720),p);p.setColor(0x56000000);c.drawRect(0,0,1280,720,p);
        c.drawBitmap(cover,null,new Rect(790,110,1200,520),new Paint(3));
        Paint type=new Paint(3);type.setColor(Color.WHITE);type.setTypeface(Ui.font(a,"display"));type.setTextSize(38);c.drawText("Music",65,160,type);
        return b;
    }
    void step(int direction,boolean user){if(items.isEmpty())return;index=(index+direction+items.size())%items.size();display(++generation);}
    void expand(){if(items.isEmpty())return;full=true;a.handler.removeCallbacks(rotate);details.setVisibility(View.VISIBLE);hint.setVisibility(View.GONE);a.home.fullShelf(true);open.requestFocus();}
    void collapse(){full=false;details.setVisibility(View.GONE);hint.setVisibility(items.isEmpty()?View.GONE:View.VISIBLE);a.home.fullShelf(false);a.home.restoreFocus();}
    void open(){if(owner==null||items.isEmpty())return;Suggestions.Item it=items.get(index);
        if(it.link!=null&&!it.link.isEmpty()&&!owner.pkg.isEmpty()){
            android.content.Intent i=new android.content.Intent(android.content.Intent.ACTION_VIEW,android.net.Uri.parse(it.link)).setPackage(owner.pkg).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
            if(i.resolveActivity(a.getPackageManager())!=null){a.noteLaunched(owner.pkg);a.startSafe(i);return;}}
        a.launchAnimated(open,owner);
    }
    void pause(){a.handler.removeCallbacks(rotate);}
    void destroy(){alive=false;generation++;pause();worker.shutdownNow();front.setImageDrawable(null);back.setImageDrawable(null);blurred=null;}
}
