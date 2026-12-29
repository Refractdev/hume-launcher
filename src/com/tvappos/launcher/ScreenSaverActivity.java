package com.tvappos.launcher;

public class ScreenSaverActivity extends android.app.Activity {
    ScreenSaverScene scene;
    protected void onCreate(android.os.Bundle state){super.onCreate(state);Clicks.init(this);Motion.init(this);showScene();}
    void showScene(){if(scene!=null)scene.release();scene=new ScreenSaverScene(this);setContentView(scene);}
    void categories(){TvDialog.choose(this,"Screen Saver",new String[]{"Landscapes","Earth from Space","Your Photos"},which->{if(which==1&&!ScreenSaverMedia.available(this)){TvDialog.confirm(this,"Download Required","Choose Earth from Space in Screen Saver settings to download this video.","Done",()->{});return;}getSharedPreferences("screensaver",0).edit().putBoolean("photos",which==2).putBoolean("video",which==1).apply();showScene();});}
    public boolean dispatchKeyEvent(android.view.KeyEvent event){if(event.getAction()==android.view.KeyEvent.ACTION_DOWN){int key=event.getKeyCode();if(key==21||key==22){scene.step(key==22?1:-1);return true;}if(key==19){categories();return true;}finish();return true;}return true;}
    public boolean onTouchEvent(android.view.MotionEvent event){if(event.getAction()==android.view.MotionEvent.ACTION_UP)finish();return true;}
    protected void onPause(){super.onPause();finish();}
    protected void onDestroy(){if(scene!=null)scene.release();super.onDestroy();}
}
