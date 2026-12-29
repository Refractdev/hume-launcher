package com.tvappos.launcher;

import android.view.*;
import android.widget.*;
import org.json.*;

/** Stable focus description plus scroll offsets, independent of generated view IDs. */
final class NavigationState {
    static String identity(View view){CharSequence description=view.getContentDescription();if(description!=null)return description.toString();return view instanceof TextView?((TextView)view).getText().toString():"";}
    static JSONObject capture(View root){JSONObject state=new JSONObject();try{View focus=root.findFocus();state.put("focus",focus==null?"":identity(focus));JSONArray scrolls=new JSONArray();walk(root,"",(v,path)->{if(v instanceof ScrollView||v instanceof HorizontalScrollView)try{scrolls.put(new JSONObject().put("path",path).put("x",v.getScrollX()).put("y",v.getScrollY()));}catch(Exception ignored){}});state.put("scrolls",scrolls);}catch(Exception ignored){}return state;}
    interface Visitor{void accept(View view,String path);}
    static void walk(View view,String path,Visitor visitor){visitor.accept(view,path);if(view instanceof ViewGroup){ViewGroup group=(ViewGroup)view;for(int i=0;i<group.getChildCount();i++)walk(group.getChildAt(i),path+"/"+i,visitor);}}
    static void restore(View root,JSONObject state,boolean focus){if(state==null)return;root.post(()->{if(!root.isAttachedToWindow())return;JSONArray scrolls=state.optJSONArray("scrolls");String wanted=state.optString("focus");walk(root,"",(v,path)->{if(scrolls!=null)for(int i=0;i<scrolls.length();i++){JSONObject item=scrolls.optJSONObject(i);if(item!=null&&item.optString("path").equals(path))v.scrollTo(item.optInt("x"),item.optInt("y"));}if(focus&&!wanted.isEmpty()&&v.isFocusable()&&identity(v).equals(wanted))v.requestFocus();});});}
}
