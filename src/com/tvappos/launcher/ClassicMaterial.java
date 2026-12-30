package com.tvappos.launcher;

import android.graphics.*;
import android.view.View;
import java.util.*;

/** Samples one pre-blurred wallpaper, aligned to the shell. Classic blur only. */
final class ClassicMaterial extends View {
    private static final Set<ClassicMaterial> instances=Collections.newSetFromMap(new WeakHashMap<ClassicMaterial,Boolean>());
    final MainActivity host;
    final Paint paint=new Paint(Paint.FILTER_BITMAP_FLAG|Paint.DITHER_FLAG);
    final Paint edge=new Paint(Paint.ANTI_ALIAS_FLAG);
    final RectF full=new RectF(),edgeRect=new RectF();
    final Path clipPath=new Path();
    final int[] here=new int[2],origin=new int[2];
    final int[] imageLocation=new int[2];
    final int tint;final float corner;
    ClassicMaterial(MainActivity host,int tint,float radius){
        super(host);this.host=host;this.tint=tint;this.corner=Ui.px(host,radius);setBackground(TvStyle.rounded(host,0xFF242528,radius));setClipToOutline(true);synchronized(instances){instances.add(this);}
    }
    protected void onDraw(Canvas canvas){super.onDraw(canvas);Bitmap blur=host.shelf.blurred;
        if(blur!=null&&!host.prefs.getBoolean("reduce_transparency",false)){
            getLocationInWindow(here);host.root.getLocationInWindow(origin);
            // Follow the same cover crop and focal point as the sharp image below the panel.
            // The blur is precomputed off the UI thread; only its destination changes here.
            android.widget.ImageView image=host.shelf.front;
            android.graphics.drawable.Drawable drawable=image.getDrawable();
            if(drawable!=null&&drawable.getIntrinsicWidth()>0&&drawable.getIntrinsicHeight()>0){
                image.getLocationInWindow(imageLocation);
                full.set(0,0,drawable.getIntrinsicWidth(),drawable.getIntrinsicHeight());
                image.getImageMatrix().mapRect(full);
                full.offset(imageLocation[0]-here[0],imageLocation[1]-here[1]);
            }else full.set(origin[0]-here[0],origin[1]-here[1],origin[0]-here[0]+host.screenW,origin[1]-here[1]+host.screenH);
            RectF bounds=edgeBounds();int save=canvas.save();canvas.clipPath(clipPath);
            canvas.drawBitmap(blur,null,full,paint);canvas.drawColor(tint);
            canvas.restoreToCount(save);
            edge.setStyle(Paint.Style.STROKE);edge.setStrokeWidth(Math.max(1,Ui.px(host,.6f)));edge.setColor(0x24FFFFFF);canvas.drawRoundRect(bounds,corner,corner,edge);
        }else canvas.drawColor(host.prefs.getBoolean("reduce_transparency",false)?0xFF202124:0xD926282B);
    }
    private RectF edgeBounds(){float inset=Ui.px(host,.5f);edgeRect.set(inset,inset,getWidth()-inset,getHeight()-inset);clipPath.reset();clipPath.addRoundRect(edgeRect,corner,corner,Path.Direction.CW);return edgeRect;}
    /** Match a full-screen, pre-blurred layer to the sharp image's cover crop. */
    static void alignBackdrop(MainActivity host,android.widget.ImageView target){
        Bitmap blur=host.prefs.getBoolean("reduce_transparency",false)?null:host.shelf.blurred;
        target.setImageBitmap(blur);
        android.widget.ImageView reference=host.shelf.front;
        android.graphics.drawable.Drawable original=reference.getDrawable();
        if(blur==null||original==null||original.getIntrinsicWidth()<=0||original.getIntrinsicHeight()<=0){
            target.setScaleType(android.widget.ImageView.ScaleType.FIT_XY);
            return;
        }
        Matrix transform=new Matrix(reference.getImageMatrix());
        transform.preScale(original.getIntrinsicWidth()/(float)blur.getWidth(),original.getIntrinsicHeight()/(float)blur.getHeight());
        target.setScaleType(android.widget.ImageView.ScaleType.MATRIX);
        target.setImageMatrix(transform);
    }
    static void changed(){synchronized(instances){for(ClassicMaterial material:instances)material.invalidate();}}
}
