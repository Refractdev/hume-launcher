package com.tvappos.launcher;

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
    final TextView status,folderTitle,editHint;
    final ArrayList<View> tiles=new ArrayList<>();
    final ArrayList<MainActivity.AppEntry> shown=new ArrayList<>();
    final ImageView gridBlur;
    final ClassicMaterial folderSurface;
    String folder,folderReturn;
    int focused,columns,tileW,tileH,pitch;
    boolean moving;
    String moveKey;
    final List<String> moveOrder=new ArrayList<>();
    final Map<String,List<String>> moveMembers=new HashMap<>();
    MotionValue scrolling;int renderGeneration,visibleRow=-1;
    final Map<FocusCard,TileArt> bindings=new IdentityHashMap<>();
    static final class TileArt {MainActivity.AppEntry app;ImageView image,foreground;boolean requested;int token;}
    HomeScreen(MainActivity a){
        this.a=a;view=TvStyle.frame(a);
        gridBlur=new ImageView(a);gridBlur.setScaleType(ImageView.ScaleType.CENTER_CROP);gridBlur.setAlpha(0f);gridBlur.setColorFilter(0x3A111316,android.graphics.PorterDuff.Mode.SRC_ATOP);view.addView(gridBlur,a.match());
        folderSurface=new ClassicMaterial(a,0x2823262A,25);FrameLayout.LayoutParams fs=new FrameLayout.LayoutParams(a.dp(700),a.dp(405),Gravity.TOP|Gravity.CENTER_HORIZONTAL);fs.topMargin=a.dp(102);view.addView(folderSurface,fs);folderSurface.setVisibility(View.GONE);
        scroll=new ShelfScroll(a);scroll.setFillViewport(false);scroll.setVerticalScrollBarEnabled(false);scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);scroll.setClipChildren(false);scroll.setClipToPadding(false);view.addView(scroll,a.match());
        grid=new LinearLayout(a);grid.setOrientation(1);grid.setClipChildren(false);grid.setClipToPadding(false);scroll.addView(grid,new ScrollView.LayoutParams(-1,-2));
        folderTitle=TvStyle.text(a,"",36,"semibold");FrameLayout.LayoutParams title=new FrameLayout.LayoutParams(-2,-2);title.gravity=Gravity.TOP|Gravity.CENTER_HORIZONTAL;title.topMargin=a.dp(70);view.addView(folderTitle,title);folderTitle.setVisibility(View.GONE);
        status=ShellStyle.button(a,"",()->a.showControlCenter());status.setPadding(a.dp(12),0,a.dp(8),0);
        editHint=TvStyle.text(a,"",14,"medium");editHint.setGravity(Gravity.CENTER);editHint.setBackground(TvStyle.rounded(a,0xE0253041,18));FrameLayout.LayoutParams eh=new FrameLayout.LayoutParams(a.dp(420),a.dp(38),Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);eh.bottomMargin=a.dp(20);view.addView(editHint,eh);editHint.setVisibility(View.GONE);
        FrameLayout.LayoutParams st=new FrameLayout.LayoutParams(-2,a.dp(32),Gravity.TOP|Gravity.RIGHT);st.rightMargin=a.dp(30);st.topMargin=a.dp(22);view.addView(status,st);updateStatus();
        status.setBackground(TvStyle.rounded(a,Color.TRANSPARENT,14));TvStyle.Focus statusFocus=new TvStyle.Focus(status,1.04f);status.setOnFocusChangeListener((v,on)->{status.setBackground(TvStyle.rounded(a,on?0xFFF7F7F8:Color.TRANSPARENT,14));status.setTextColor(on?0xFF191A1D:Color.WHITE);statusFocus.set(on);});
        status.setOnLongClickListener(v->{a.showProfilePicker(false);return true;});
    }
    void updateStatus(){String clock=android.text.format.DateFormat.getTimeFormat(a).format(new java.util.Date());status.setText(clock);android.graphics.drawable.BitmapDrawable avatar=new android.graphics.drawable.BitmapDrawable(a.getResources(),Profiles.avatar(a,Profiles.current(a),a.dp(26)));avatar.setBounds(0,0,a.dp(24),a.dp(24));status.setCompoundDrawables(null,null,avatar,null);status.setCompoundDrawablePadding(a.dp(9));status.setContentDescription(clock+", "+Profiles.current(a).name+", Control Center");}
    void render(String selected){
        a.shelf.view.setVisibility(folder==null?View.VISIBLE:View.INVISIBLE);renderGeneration++;visibleRow=-1;bindings.clear();columns=folder!=null?3:a.prefs.getBoolean("large_icons",false)?5:6;
        tileW=a.dp(folder!=null?180:(870f-(columns-1)*25)/columns);tileH=Math.round(tileW*.6f);pitch=tileH+a.dp(42);
        shown.clear();shown.addAll(a.layout.visible(a.all,folder));tiles.clear();grid.removeAllViews();
        grid.setPadding(0,folder==null?a.dp(386):a.dp(162),0,a.dp(100));
        folderTitle.setVisibility(folder==null?View.GONE:View.VISIBLE);folderSurface.setVisibility(folder==null?View.GONE:View.VISIBLE);if(folder!=null&&a.layout.folders.containsKey(folder))folderTitle.setText(a.layout.folders.get(folder).name);
        if(shown.isEmpty()){
            TextView empty=ShellStyle.button(a,"Choose Home Apps",()->a.startActivity(new android.content.Intent(a,AppVisibilityActivity.class)));
            LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(a.dp(260),a.dp(48));ep.gravity=Gravity.CENTER;grid.addView(empty,ep);empty.requestFocus();a.shelf.neutral();return;
        }
        for(int start=0;start<shown.size();start+=columns){
            boolean dock=folder==null&&start==0;FrameLayout row=TvStyle.frame(a);
            if(dock){View material=new ClassicMaterial(a,0x40303339,27);FrameLayout.LayoutParams bg=new FrameLayout.LayoutParams(-1,tileH+a.dp(28));bg.setMargins(a.dp(24),0,a.dp(24),0);row.addView(material,bg);}
            int left=folder!=null?(a.screenW-(columns*tileW+(columns-1)*a.dp(35)))/2:a.dp(45);int horizontalGap=a.dp(folder!=null?35:25);
            for(int i=start;i<Math.min(start+columns,shown.size());i++){
                final int index=i;MainActivity.AppEntry app=shown.get(i);
                FrameLayout lockup=TvStyle.frame(a);FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(tileW,tileH+a.dp(33));lp.leftMargin=left+(i-start)*(tileW+horizontalGap);lp.topMargin=a.dp(14);row.addView(lockup,lp);
                FocusCard card=card(app);lockup.addView(card,new FrameLayout.LayoutParams(tileW,tileH));tiles.add(card);
                TextView label=TvStyle.text(a,app.label,14,"medium");label.setGravity(Gravity.CENTER);label.setSingleLine(true);label.setEllipsize(android.text.TextUtils.TruncateAt.END);label.setAlpha(0f);FrameLayout.LayoutParams labelLp=new FrameLayout.LayoutParams(tileW+a.dp(30),a.dp(23));labelLp.leftMargin=-a.dp(15);labelLp.topMargin=tileH+a.dp(9);lockup.addView(label,labelLp);
                card.setOnFocusChangeListener((v,on)->{card.focused(on);label.animate().cancel();label.animate().alpha(on?1:0).setDuration(Motion.d(ShellMotion.HOME_LABEL_MS)).start();if(on){focused=index;onFocus(index);}});
                card.setOnClickListener(v->{if(moving){finishMove(true);return;}if(app.key.startsWith("folder:")){enterFolder(app.key);return;}a.launchAnimated(v,app);});
                card.setOnLongClickListener(v->{if(!moving)a.overlays.appMenu(app);return true;});
            }
            grid.addView(row,new LinearLayout.LayoutParams(-1,pitch));
        }
        Clicks.quiet(view);int index=0;if(selected!=null)for(int i=0;i<shown.size();i++)if(shown.get(i).key.equals(selected))index=i;
        focused=Math.min(index,tiles.size()-1);loadVisible();final int target=focused;view.post(()->{if(a.search==null&&!a.overlays.opened()&&target<tiles.size())tiles.get(target).requestFocus();});
    }
    FocusCard card(MainActivity.AppEntry app){
        FocusCard card=new FocusCard(a);card.focusScale=ShellMotion.HOME_FOCUS_SCALE;card.setFocusable(true);card.setClickable(true);card.setId(View.generateViewId());card.setContentDescription(app.label);card.setBackground(TvStyle.rounded(a,0xFF202124,IconPack.cornerRadius(a,tileW)/a.unit));card.setClipToOutline(true);card.setElevation(a.dp(3));
        if(app.key.startsWith("folder:")){
            LinearLayout mini=new LinearLayout(a);mini.setOrientation(1);mini.setGravity(Gravity.TOP|Gravity.CENTER_HORIZONTAL);mini.setPadding(a.dp(10),a.dp(8),a.dp(10),a.dp(8));HomeLayout.Folder f=a.layout.folders.get(app.key);int count=0;LinearLayout row=null;int token=renderGeneration;
            if(f!=null)for(String k:f.members){MainActivity.AppEntry child=a.all.get(k);if(child==null||HomeCatalog.hidden(a).contains(k))continue;if(count%3==0){row=new LinearLayout(a);row.setGravity(Gravity.CENTER);mini.addView(row,new LinearLayout.LayoutParams(-1,Math.max(1,(tileH-a.dp(16))/3)));}int cellW=Math.max(1,Math.min((tileW-a.dp(32))/3,(int)(((tileH-a.dp(28))/3)/.6f))),cellH=Math.max(1,Math.round(cellW*.6f));FrameLayout cell=TvStyle.iconTile(a,child.banner!=null?child.banner:child.icon,cellW/a.unit,cellH/a.unit);ImageView icon=(ImageView)cell.getChildAt(0);icon.setScaleType(child.banner==null?ImageView.ScaleType.FIT_CENTER:ImageView.ScaleType.FIT_XY);LinearLayout.LayoutParams m=new LinearLayout.LayoutParams(cellW,cellH);m.setMargins(a.dp(2),a.dp(2),a.dp(2),a.dp(2));row.addView(cell,m);a.worker.execute(()->{Drawable artwork=child.key.startsWith("native:")?IconPack.artwork(a,child.key.substring(7),a.dp(80)):IconPack.load(a,child.pkg,child.label,a.dp(80));a.handler.post(()->{if(token==renderGeneration&&artwork!=null){icon.setImageDrawable(artwork);icon.setScaleType(ImageView.ScaleType.FIT_XY);}});});if(++count==9)break;}
            card.addView(mini,new FrameLayout.LayoutParams(-1,-1));
        }else{
            ImageView art=new ImageView(a);art.setScaleType(ImageView.ScaleType.FIT_CENTER);art.setImageDrawable(app.icon);FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(-1,-1);card.addView(art,p);
            ImageView foreground=new ImageView(a);foreground.setScaleType(ImageView.ScaleType.FIT_XY);card.addView(foreground,new FrameLayout.LayoutParams(-1,-1));card.foreground=foreground;TileArt binding=new TileArt();binding.app=app;binding.image=art;binding.foreground=foreground;bindings.put(card,binding);
        }
        View light=new View(a);light.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0x70FFFFFF,0,0}));light.setAlpha(0f);card.addView(light,new FrameLayout.LayoutParams(-1,-1));card.illumination=light;return card;
    }
    void loadVisible(){
        int row=focused/Math.max(1,columns);if(row==visibleRow)return;visibleRow=row;int current=renderGeneration;
        for(int i=0;i<tiles.size();i++){FocusCard card=(FocusCard)tiles.get(i);TileArt binding=bindings.get(card);if(binding==null)continue;boolean nearby=Math.abs(i/columns-row)<=1;
            if(!nearby){if(binding.requested){binding.requested=false;binding.token++;binding.image.setImageDrawable(binding.app.icon);binding.foreground.setImageDrawable(null);}continue;}
            if(binding.requested)continue;binding.requested=true;int request=++binding.token;int width=Math.round(tileW*1.22f);a.worker.execute(()->{if(current!=renderGeneration)return;MainActivity.AppEntry app=binding.app;String id=IconPack.idFor(a,app.pkg,app.key);Drawable bg=IconPack.layer(a,id,false,width),fg=IconPack.layer(a,id,true,width);Drawable flat=app.key.startsWith("native:")?IconPack.artwork(a,app.key.substring(7),width):app.key.equals(MainActivity.SETTINGS_KEY)?IconPack.artwork(a,"settings",width):IconPack.load(a,app.pkg,app.label,width);if(flat==null&&!app.pkg.isEmpty())try{android.content.ComponentName component=android.content.ComponentName.unflattenFromString(app.key);if(component!=null)flat=a.getPackageManager().getActivityInfo(component,0).loadBanner(a.getPackageManager());}catch(Exception ignored){}final Drawable image=bg!=null&&fg!=null?bg:flat!=null?flat:app.icon,foreground=bg!=null?fg:null;a.handler.post(()->{if(current!=renderGeneration||request!=binding.token||!binding.requested)return;binding.image.setScaleType(image==app.icon?ImageView.ScaleType.FIT_CENTER:ImageView.ScaleType.FIT_XY);binding.image.setImageDrawable(image);binding.foreground.setImageDrawable(foreground);});});
        }
    }
    void onFocus(int index){
        loadVisible();int row=index/columns;int target=folder!=null?Math.max(0,row*pitch-a.dp(80)):row==0?0:Math.max(0,a.dp(386)+row*pitch-a.dp(180));
        if(scrolling==null)scrolling=new MotionValue(scroll.getScrollY(),v->scroll.scrollTo(0,Math.round(v)));scrolling.to(target);
        if(folder==null&&row==0){a.shelf.select(shown.get(index));a.shelf.indicator(true);gridBlur.animate().alpha(0).setDuration(Motion.d(ShellMotion.HOME_BLUR_MS)).start();}
        else{a.shelf.indicator(false);setGridBackdrop();gridBlur.animate().alpha(1).setDuration(Motion.d(ShellMotion.HOME_BLUR_MS)).start();}
    }
    void setGridBackdrop(){ClassicMaterial.alignBackdrop(a,gridBlur);gridBlur.setBackgroundColor(a.prefs.getBoolean("reduce_transparency",false)?0xFF202124:0x2617191C);}
    void onBackdropChanged(){if(gridBlur.getAlpha()>0f||folder!=null)setGridBackdrop();}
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
        if(next!=focused){if(moving){String target=shown.get(next).key;a.layout.swap(moveKey,target,folder);swapVisible(focused,next);}else{focused=next;tiles.get(next).requestFocus();}}return true;
    }
    void swapVisible(int from,int to){
        View first=(View)tiles.get(from).getParent(),second=(View)tiles.get(to).getParent();
        ViewGroup firstRow=(ViewGroup)first.getParent(),secondRow=(ViewGroup)second.getParent();
        FrameLayout.LayoutParams one=(FrameLayout.LayoutParams)first.getLayoutParams(),two=(FrameLayout.LayoutParams)second.getLayoutParams();
        int[] oldFirst=new int[2],oldSecond=new int[2];first.getLocationInWindow(oldFirst);second.getLocationInWindow(oldSecond);
        firstRow.removeView(first);secondRow.removeView(second);firstRow.addView(second,one);secondRow.addView(first,two);
        Collections.swap(shown,from,to);Collections.swap(tiles,from,to);focused=to;
        for(int index:new int[]{from,to}){final int position=index;FocusCard card=(FocusCard)tiles.get(index);FrameLayout lockup=(FrameLayout)card.getParent();TextView label=(TextView)lockup.getChildAt(1);card.setOnFocusChangeListener((v,on)->{card.focused(on);label.setAlpha(on?1:0);if(on){focused=position;onFocus(position);}});}
        first.post(()->{int[] now=new int[2];first.getLocationInWindow(now);first.setTranslationX(oldFirst[0]-now[0]);first.setTranslationY(oldFirst[1]-now[1]);first.animate().translationX(0).translationY(0).setDuration(Motion.d(ShellMotion.HOME_MOVE_MS)).setInterpolator(Motion.SETTLE).start();second.getLocationInWindow(now);second.setTranslationX(oldSecond[0]-now[0]);second.setTranslationY(oldSecond[1]-now[1]);second.animate().translationX(0).translationY(0).setDuration(Motion.d(ShellMotion.HOME_MOVE_MS)).setInterpolator(Motion.SETTLE).start();tiles.get(to).requestFocus();});
    }
    void enterFolder(String key){a.shelf.view.setVisibility(View.INVISIBLE);folderReturn=key;folder=key;scroll.scrollTo(0,0);render(null);setGridBackdrop();gridBlur.setAlpha(1);TvStyle.enter(grid,true);}
    void closeFolder(){a.shelf.view.setVisibility(View.VISIBLE);folder=null;folderSurface.setVisibility(View.GONE);scroll.scrollTo(0,0);render(folderReturn);TvStyle.enter(grid,false);}
    void fullShelf(boolean on){scroll.setVisibility(View.VISIBLE);scroll.setDescendantFocusability(on?ViewGroup.FOCUS_BLOCK_DESCENDANTS:ViewGroup.FOCUS_AFTER_DESCENDANTS);}
    void fullProgress(float value){scroll.setAlpha(1-value);scroll.setTranslationY(Motion.dist(a.dp(ShellMotion.SHELF_TRAVEL))*value);}
    String current(){return focused<shown.size()?shown.get(focused).key:null;}
    void restoreFocus(){if(!tiles.isEmpty())tiles.get(Math.min(focused,tiles.size()-1)).requestFocus();else status.requestFocus();}
    void startMove(String key){moving=true;moveKey=key;moveOrder.clear();moveOrder.addAll(a.layout.order);moveMembers.clear();for(HomeLayout.Folder f:a.layout.folders.values())moveMembers.put(f.key,new ArrayList<>(f.members));editHint.setVisibility(View.GONE);render(key);for(View tile:tiles)((FocusCard)tile).editing(true);}
    void finishMove(boolean save){if(!moving)return;moving=false;editHint.setVisibility(View.GONE);if(!save){a.layout.order.clear();a.layout.order.addAll(moveOrder);for(HomeLayout.Folder f:a.layout.folders.values())if(moveMembers.containsKey(f.key)){f.members.clear();f.members.addAll(moveMembers.get(f.key));}}a.layout.save();render(moveKey);}
    void destroy(){renderGeneration++;bindings.clear();if(scrolling!=null)scrolling.stop();}
    static final class ShelfScroll extends ScrollView {
        ShelfScroll(Context c){super(c);}
        protected int computeScrollDeltaToGetChildRectOnScreen(Rect rect){return 0;}
        public boolean executeKeyEvent(KeyEvent e){return false;}
    }
}
