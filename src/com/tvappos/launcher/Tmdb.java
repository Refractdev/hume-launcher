package com.tvappos.launcher;

import org.json.JSONArray;
import org.json.JSONObject;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Optional TMDB client. Credentials are supplied at runtime and are never built into the APK. */
final class Tmdb {
    private Tmdb() { }
    static final String ATTRIBUTION="This product uses the TMDB API but is not endorsed or certified by TMDB.";
    static List<Search.Title> search(String apiKey,String query,String language) throws Exception {
        List<Search.Title> result=new ArrayList<>();
        if(apiKey==null||apiKey.trim().isEmpty()||query==null||query.trim().isEmpty())return result;
        String url="https://api.themoviedb.org/3/search/multi?api_key="+URLEncoder.encode(apiKey,"UTF-8")
                +"&query="+URLEncoder.encode(query,"UTF-8")+"&language="+URLEncoder.encode(language,"UTF-8")
                +"&include_adult=false";
        HttpURLConnection connection=(HttpURLConnection)new URL(url).openConnection();
        connection.setConnectTimeout(8000);connection.setReadTimeout(12000);
        try {
            if(connection.getResponseCode()!=200)throw new java.io.IOException("TMDB request failed");
            JSONObject body=new JSONObject(new String(Suggestions.readAll(connection.getInputStream()),StandardCharsets.UTF_8));
            JSONArray items=body.optJSONArray("results");
            for(int i=0;items!=null&&i<items.length()&&result.size()<Search.MAX_TITLES;i++){
                JSONObject item=items.optJSONObject(i);if(item==null)continue;
                String type=item.optString("media_type");if(!type.equals("movie")&&!type.equals("tv"))continue;
                Search.Title title=new Search.Title();title.type=type;
                title.title=item.optString(type.equals("movie")?"title":"name","");
                title.overview=item.optString("overview","");title.rating=item.optDouble("vote_average",0);
                String date=item.optString(type.equals("movie")?"release_date":"first_air_date","");
                title.year=date.length()>=4?date.substring(0,4):"";
                String poster=item.optString("poster_path",""),backdrop=item.optString("backdrop_path","");
                if(!poster.isEmpty()&&!poster.equals("null"))title.poster="https://image.tmdb.org/t/p/original"+poster;
                if(!backdrop.isEmpty()&&!backdrop.equals("null"))title.backdrop="https://image.tmdb.org/t/p/original"+backdrop;
                if(!title.title.isEmpty())result.add(title);
            }
            return result;
        } finally {connection.disconnect();}
    }
}
