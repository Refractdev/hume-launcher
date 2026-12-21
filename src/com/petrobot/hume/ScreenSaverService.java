package com.petrobot.hume;

/** Appears in Android's real system screensaver selector. */
public class ScreenSaverService extends android.service.dreams.DreamService {
    ScreenSaverScene scene;
    public void onAttachedToWindow(){super.onAttachedToWindow();setInteractive(false);setFullscreen(true);setScreenBright(false);scene=new ScreenSaverScene(this);setContentView(scene);}
    public void onDetachedFromWindow(){if(scene!=null){scene.release();scene=null;}super.onDetachedFromWindow();}
}
