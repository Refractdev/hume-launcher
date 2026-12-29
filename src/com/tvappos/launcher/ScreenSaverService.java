package com.tvappos.launcher;

/** Appears in Android's real system screensaver selector. */
public class ScreenSaverService extends android.service.dreams.DreamService {
    ScreenSaverScene scene;
    public void onAttachedToWindow(){super.onAttachedToWindow();setInteractive(true);setFullscreen(true);setScreenBright(false);scene=new ScreenSaverScene(this);setContentView(scene);}
    public boolean dispatchKeyEvent(android.view.KeyEvent event){if(event.getAction()==android.view.KeyEvent.ACTION_DOWN){int key=event.getKeyCode();if(key==21||key==22){if(scene!=null)scene.step(key==22?1:-1);return true;}finish();return true;}return true;}
    public void onDetachedFromWindow(){if(scene!=null){scene.release();scene=null;}super.onDetachedFromWindow();}
}
