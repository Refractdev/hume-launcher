package com.tvappos.launcher;

import android.content.Context;
import org.json.JSONObject;

/** UI language follows the TV. App names, titles and user-provided text remain untouched. */
final class Texts {
    private static JSONObject portuguese;
    static String get(Context c,String source){
        if(source==null)return "";if(!c.getResources().getConfiguration().getLocales().get(0).getLanguage().equals("pt"))return source;
        if(portuguese==null)try(java.io.InputStream in=c.getAssets().open("i18n/pt.json")){portuguese=new JSONObject(new String(Suggestions.readAll(in),java.nio.charset.StandardCharsets.UTF_8));}catch(Exception e){portuguese=new JSONObject();}
        if(portuguese.has(source))return portuguese.optString(source,source);
        if(source.contains("\n")){String[] lines=source.split("\n",-1);for(int i=0;i<lines.length;i++)lines[i]=portuguese.optString(lines[i],lines[i]);return android.text.TextUtils.join("\n",lines);}return source;
    }
}
