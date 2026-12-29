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
    final RectF full=new RectF();
    final int[] here=new int[2],origin=new int[2];
    final int[] imageLocation=new int[2];
    final float[] matrixValues=new float[9];
    final int tint;final float corner;
    ClassicMaterial(MainActivity host,int tint,float radius){
        super(host);this.host=host;this.tint=tint;this.corner=Ui.px(host,radius);setBackground(TvStyle.rounded(host,0xFF242528,radius));setClipToOutline(true);instances.add(this);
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
                image.getImageMatrix().getValues(matrixValues);
                float left=imageLocation[0]-here[0]+matrixValues[Matrix.MTRANS_X];
                float top=imageLocation[1]-here[1]+matrixValues[Matrix.MTRANS_Y];
                full.set(left,top,left+drawable.getIntrinsicWidth()*matrixValues[Matrix.MSCALE_X],
                        top+drawable.getIntrinsicHeight()*matrixValues[Matrix.MSCALE_Y]);
            }else full.set(origin[0]-here[0],origin[1]-here[1],origin[0]-here[0]+host.screenW,origin[1]-here[1]+host.screenH);
            canvas.drawBitmap(blur,null,full,paint);canvas.drawColor(tint);
            edge.setStyle(Paint.Style.STROKE);edge.setStrokeWidth(Math.max(1,Ui.px(host,.6f)));edge.setColor(0x24FFFFFF);canvas.drawRoundRect(edgeBounds(),corner,corner,edge);
        }else canvas.drawColor(host.prefs.getBoolean("reduce_transparency",false)?0xFF202124:0xD926282B);
    }
    private RectF edgeBounds(){return new RectF(Ui.px(host,.5f),Ui.px(host,.5f),getWidth()-Ui.px(host,.5f),getHeight()-Ui.px(host,.5f));}
    static void changed(){for(ClassicMaterial material:instances)material.invalidate();}
}
