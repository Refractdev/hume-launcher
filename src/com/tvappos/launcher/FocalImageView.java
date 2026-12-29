package com.tvappos.launcher;

import android.content.Context;
import android.graphics.Matrix;
import android.graphics.drawable.Drawable;
import android.widget.ImageView;

/** Cover crop with editorial focal point; no stretched logos or text rasterization. */
final class FocalImageView extends ImageView {
    private float focalX=.5f,focalY=.5f;
    FocalImageView(Context c){super(c);setScaleType(ScaleType.MATRIX);}
    @Override public void setImageDrawable(Drawable drawable){super.setImageDrawable(drawable);fit();}
    void focal(float x,float y){focalX=Math.max(0,Math.min(1,x));focalY=Math.max(0,Math.min(1,y));fit();}
    void fit(){Drawable d=getDrawable();if(d==null||getWidth()==0||d.getIntrinsicWidth()<=0)return;float scale=Math.max(getWidth()/(float)d.getIntrinsicWidth(),getHeight()/(float)d.getIntrinsicHeight());float w=d.getIntrinsicWidth()*scale,h=d.getIntrinsicHeight()*scale;float x=Math.min(0,Math.max(getWidth()-w,getWidth()/2f-w*focalX)),y=Math.min(0,Math.max(getHeight()-h,getHeight()/2f-h*focalY));Matrix m=new Matrix();m.setScale(scale,scale);m.postTranslate(x,y);setImageMatrix(m);}
    protected void onSizeChanged(int w,int h,int oldW,int oldH){super.onSizeChanged(w,h,oldW,oldH);fit();}
}
