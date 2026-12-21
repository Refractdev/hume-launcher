package com.petrobot.hume;

import android.graphics.*;
import android.view.View;
import java.util.*;

/** Samples one pre-blurred wallpaper, aligned to the shell. No live blur or refraction shader. */
final class ClassicMaterial extends View {
    private static final Set<ClassicMaterial> instances=Collections.newSetFromMap(new WeakHashMap<ClassicMaterial,Boolean>());
    final MainActivity host;
    final Paint paint=new Paint(Paint.FILTER_BITMAP_FLAG|Paint.DITHER_FLAG);
    final RectF full=new RectF();
    final int[] here=new int[2],origin=new int[2];
    final int tint;
    ClassicMaterial(MainActivity host,int tint,float radius){
        super(host);this.host=host;this.tint=tint;setBackground(TvStyle.rounded(host,0xFF263346,radius));setClipToOutline(true);instances.add(this);
    }
    protected void onDraw(Canvas canvas){super.onDraw(canvas);Bitmap blur=host.shelf.blurred;
        if(blur!=null&&!host.prefs.getBoolean("reduce_transparency",false)){
            getLocationInWindow(here);host.root.getLocationInWindow(origin);full.set(origin[0]-here[0],origin[1]-here[1],origin[0]-here[0]+host.screenW,origin[1]-here[1]+host.screenH);canvas.drawBitmap(blur,null,full,paint);canvas.drawColor(tint);
        }else canvas.drawColor(0xFF293747);
    }
    static void changed(){for(ClassicMaterial material:instances)material.invalidate();}
}
