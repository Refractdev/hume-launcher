package com.petrobot.hume;

public class ScreenSaverActivity extends android.app.Activity {
    ScreenSaverScene scene;
    protected void onCreate(android.os.Bundle state){super.onCreate(state);scene=new ScreenSaverScene(this);setContentView(scene);}
    public boolean dispatchKeyEvent(android.view.KeyEvent event){if(event.getAction()==android.view.KeyEvent.ACTION_DOWN){finish();return true;}return true;}
    public boolean onTouchEvent(android.view.MotionEvent event){finish();return true;}
    protected void onPause(){super.onPause();finish();}
    protected void onDestroy(){if(scene!=null)scene.release();super.onDestroy();}
}
