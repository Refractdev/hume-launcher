package com.petrobot.hume;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import java.util.*;

/** Focus-driven Home composition. No inherited weather, feed selector or dashboard widgets. */
final class HomeScreen {
    final MainActivity a;
    final FrameLayout view;
    final ShelfScroll scroll;
    final LinearLayout grid;
    final TextView status,folderTitle;
    final ArrayList<View> tiles=new ArrayList<>();
    final ArrayList<MainActivity.AppEntry> shown=new ArrayList<>();
    final ImageView gridBlur;
    String folder,folderReturn;
    int focused,columns,tileW,tileH,pitch;
    boolean moving;
    String moveKey;
    final List<String> moveOrder=new ArrayList<>();
    final Map<String,List<String>> moveMembers=new HashMap<>();
    android.animation.ValueAnimator scrolling;
    HomeScreen(MainActivity a){
        this.a=a;view=TvStyle.frame(a);
        gridBlur=new ImageView(a);gridBlur.setScaleType(ImageView.ScaleType.CENTER_CROP);gridBlur.setAlpha(0f);view.addView(gridBlur,a.match());
        scroll=new ShelfScroll(a);scroll.setFillViewport(false);scroll.setVerticalScrollBarEnabled(false);scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);scroll.setClipChildren(false);scroll.setClipToPadding(false);view.addView(scroll,a.match());
        grid=new LinearLayout(a);grid.setOrientation(1);grid.setClipChildren(false);grid.setClipToPadding(false);scroll.addView(grid,new ScrollView.LayoutParams(-1,-2));
        folderTitle=TvStyle.text(a,"",34,"display");FrameLayout.LayoutParams title=new FrameLayout.LayoutParams(-2,-2);title.leftMargin=a.dp(48);title.topMargin=a.dp(65);view.addView(folderTitle,title);folderTitle.setVisibility(View.GONE);
        status=TvStyle.button(a,"",()->a.showControlCenter());status.setPadding(a.dp(12),0,a.dp(8),0);
        FrameLayout.LayoutParams st=new FrameLayout.LayoutParams(-2,a.dp(32),Gravity.TOP|Gravity.RIGHT);st.rightMargin=a.dp(30);st.topMargin=a.dp(22);view.addView(status,st);updateStatus();
        status.setOnLongClickListener(v->{a.showProfilePicker(false);return true;});
    }
    void updateStatus(){String clock=android.text.format.DateFormat.getTimeFormat(a).format(new java.util.Date());status.setText(clock+"  "+Profiles.current(a).emoji);status.setContentDescription(clock+", "+Profiles.current(a).name+", Control Center");}
    void render(String selected){
        columns=folder!=null?3:a.prefs.getBoolean("large_icons",false)?5:6;
        tileW=a.dp(folder!=null?180:(870f-(columns-1)*25)/columns);tileH=Math.round(tileW*.6f);pitch=tileH+a.dp(51);
        shown.clear();shown.addAll(a.layout.visible(a.all,folder));tiles.clear();grid.removeAllViews();
        grid.setPadding(0,folder==null?a.dp(397):a.dp(162),0,a.dp(100));
        folderTitle.setVisibility(folder==null?View.GONE:View.VISIBLE);if(folder!=null&&a.layout.folders.containsKey(folder))folderTitle.setText(a.layout.folders.get(folder).name);
        if(shown.isEmpty()){
            TextView empty=TvStyle.button(a,"Choose Home Apps",()->a.startActivity(new android.content.Intent(a,AppVisibilityActivity.class)));
            LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(a.dp(260),a.dp(48));ep.gravity=Gravity.CENTER;grid.addView(empty,ep);empty.requestFocus();a.shelf.neutral();return;
        }
        for(int start=0;start<shown.size();start+=columns){
            boolean dock=folder==null&&start==0;FrameLayout row=TvStyle.frame(a);
            if(dock){View material=new ClassicMaterial(a,0xB52A3341,27);FrameLayout.LayoutParams bg=new FrameLayout.LayoutParams(-1,tileH+a.dp(28));bg.setMargins(a.dp(24),0,a.dp(24),0);row.addView(material,bg);}
            int left=folder!=null?(a.screenW-(columns*tileW+(columns-1)*a.dp(35)))/2:a.dp(45);int horizontalGap=a.dp(folder!=null?35:25);
            for(int i=start;i<Math.min(start+columns,shown.size());i++){
                final int index=i;MainActivity.AppEntry app=shown.get(i);
                FrameLayout lockup=TvStyle.frame(a);FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(tileW,tileH+a.dp(33));lp.leftMargin=left+(i-start)*(tileW+horizontalGap);lp.topMargin=a.dp(14);row.addView(lockup,lp);
                FocusCard card=card(app);lockup.addView(card,new FrameLayout.LayoutParams(tileW,tileH));tiles.add(card);
                TextView label=TvStyle.text(a,app.label,14,"medium");label.setGravity(Gravity.CENTER);label.setSingleLine(true);label.setEllipsize(android.text.TextUtils.TruncateAt.END);label.setAlpha(0f);FrameLayout.LayoutParams labelLp=new FrameLayout.LayoutParams(tileW+a.dp(30),a.dp(23));labelLp.leftMargin=-a.dp(15);labelLp.topMargin=tileH+a.dp(9);lockup.addView(label,labelLp);
                card.setOnFocusChangeListener((v,on)->{card.focused(on);label.animate().cancel();label.animate().alpha(on?1:0).setDuration(Motion.d(160)).start();if(on){focused=index;onFocus(index);}});
                card.setOnClickListener(v->{if(moving){finishMove(true);return;}if(app.key.startsWith("folder:")){enterFolder(app.key);return;}a.launchAnimated(v,app);});
                card.setOnLongClickListener(v->{a.overlays.appMenu(app);return true;});
            }
            grid.addView(row,new LinearLayout.LayoutParams(-1,pitch));
        }
        Clicks.quiet(view);int index=0;if(selected!=null)for(int i=0;i<shown.size();i++)if(shown.get(i).key.equals(selected))index=i;
        focused=Math.min(index,tiles.size()-1);final int target=focused;view.post(()->{if(a.search==null&&!a.overlays.opened()&&target<tiles.size())tiles.get(target).requestFocus();});
    }
    FocusCard card(MainActivity.AppEntry app){
        FocusCard card=new FocusCard(a);card.setFocusable(true);card.setClickable(true);card.setId(View.generateViewId());card.setContentDescription(app.label);card.setBackground(TvStyle.rounded(a,0xFF273344,tileW/a.unit*.1f));card.setClipToOutline(true);card.setElevation(a.dp(3));
        if(app.key.startsWith("folder:")){
            LinearLayout mini=new LinearLayout(a);mini.setGravity(Gravity.CENTER);HomeLayout.Folder f=a.layout.folders.get(app.key);int count=0;
            if(f!=null)for(String k:f.members){MainActivity.AppEntry child=a.all.get(k);if(child==null||HomeCatalog.hidden(a).contains(k))continue;ImageView icon=new ImageView(a);icon.setScaleType(ImageView.ScaleType.FIT_CENTER);icon.setImageDrawable(child.banner!=null?child.banner:child.icon);LinearLayout.LayoutParams m=new LinearLayout.LayoutParams(tileW/4,tileH/2);m.setMargins(a.dp(3),0,a.dp(3),0);mini.addView(icon,m);if(++count==3)break;}
            card.addView(mini,new FrameLayout.LayoutParams(-1,-1));
        }else{
            Drawable bg=app.background,fg=app.foreground;
            ImageView art=new ImageView(a);art.setScaleType(app.banner!=null?ImageView.ScaleType.FIT_XY:ImageView.ScaleType.FIT_CENTER);art.setImageDrawable(bg!=null&&fg!=null?bg:app.banner!=null?app.banner:app.icon);
            FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(-1,-1);if(app.banner==null){p.setMargins(a.dp(18),a.dp(10),a.dp(18),a.dp(10));}card.addView(art,p);
            if(bg!=null&&fg!=null){ImageView foreground=new ImageView(a);foreground.setScaleType(ImageView.ScaleType.FIT_XY);foreground.setImageDrawable(fg);card.addView(foreground,new FrameLayout.LayoutParams(-1,-1));card.foreground=foreground;}
        }
        View light=new View(a);light.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0x70FFFFFF,0,0}));light.setAlpha(0f);card.addView(light,new FrameLayout.LayoutParams(-1,-1));card.illumination=light;return card;
    }
    void onFocus(int index){
        int row=index/columns;int target=folder!=null?Math.max(0,row*pitch-a.dp(80)):row==0?0:Math.max(0,a.dp(397)+row*pitch-a.dp(180));
        if(scrolling!=null)scrolling.cancel();scrolling=android.animation.ValueAnimator.ofInt(scroll.getScrollY(),target);scrolling.setDuration(Motion.d(300));scrolling.setInterpolator(Motion.SETTLE);scrolling.addUpdateListener(v->scroll.scrollTo(0,(int)v.getAnimatedValue()));scrolling.start();
        if(folder==null&&row==0){a.shelf.select(shown.get(index));gridBlur.animate().alpha(0).setDuration(Motion.d(300)).start();}
        else{gridBlur.setImageBitmap(a.shelf.blurred);gridBlur.setBackgroundColor(0xF0172436);gridBlur.animate().alpha(1).setDuration(Motion.d(300)).start();}
    }
    boolean keys(KeyEvent event){
        if(event.getAction()!=KeyEvent.ACTION_DOWN)return false;int key=event.getKeyCode();
        if(a.shelf.full){if(key==21||key==22){a.shelf.step(key==22?1:-1,true);return true;}if(key==20){a.shelf.collapse();return true;}return false;}
        if(status.hasFocus()){if(key==20){restoreFocus();return true;}return false;}
        if(shown.isEmpty()||focused>=tiles.size()||!tiles.get(focused).hasFocus())return false;
        int next=focused;
        if(key==19){if(focused<columns){if(moving)return true;if(folder==null&&!a.shelf.items.isEmpty())a.shelf.expand();else status.requestFocus();return true;}next-=columns;}
        else if(key==20)next=Math.min(shown.size()-1,next+columns);
        else if(key==21){if(next%columns==0)return true;next--;}
        else if(key==22){if(next%columns==columns-1||next==shown.size()-1)return true;next++;}
        else return false;
        if(next!=focused){if(moving){String target=shown.get(next).key;a.layout.swap(moveKey,target,folder);render(moveKey);}else{focused=next;tiles.get(next).requestFocus();}}return true;
    }
    void enterFolder(String key){folderReturn=key;folder=key;scroll.scrollTo(0,0);render(null);}
    void closeFolder(){folder=null;scroll.scrollTo(0,0);render(folderReturn);}
    void fullShelf(boolean on){scroll.animate().cancel();scroll.animate().alpha(on?0:1).translationY(on?Motion.dist(a.dp(100)):0).setDuration(Motion.d(300)).setInterpolator(Motion.SETTLE).start();scroll.setVisibility(View.VISIBLE);scroll.setDescendantFocusability(on?ViewGroup.FOCUS_BLOCK_DESCENDANTS:ViewGroup.FOCUS_AFTER_DESCENDANTS);}
    String current(){return focused<shown.size()?shown.get(focused).key:null;}
    void restoreFocus(){if(!tiles.isEmpty())tiles.get(Math.min(focused,tiles.size()-1)).requestFocus();else status.requestFocus();}
    void startMove(String key){moving=true;moveKey=key;moveOrder.clear();moveOrder.addAll(a.layout.order);moveMembers.clear();for(HomeLayout.Folder f:a.layout.folders.values())moveMembers.put(f.key,new ArrayList<>(f.members));a.toast("Move with arrows · Select to save · Back to cancel");render(key);}
    void finishMove(boolean save){if(!moving)return;moving=false;if(!save){a.layout.order.clear();a.layout.order.addAll(moveOrder);for(HomeLayout.Folder f:a.layout.folders.values())if(moveMembers.containsKey(f.key)){f.members.clear();f.members.addAll(moveMembers.get(f.key));}}a.layout.save();render(moveKey);}
    void destroy(){if(scrolling!=null)scrolling.cancel();}
    static final class ShelfScroll extends ScrollView {
        ShelfScroll(Context c){super(c);}
        protected int computeScrollDeltaToGetChildRectOnScreen(Rect rect){return 0;}
        public boolean executeKeyEvent(KeyEvent e){return false;}
    }
}
