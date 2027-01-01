package cz.anikoto.tv;

import org.json.*;

/** Untrusted playback telemetry is bounded before it reaches views or seek controls. */
final class PlaybackStatus {
    static final double MAX_SECONDS=7*24*60*60;
    final double time,duration;
    final boolean paused,intro,outro;
    final JSONArray tracks;
    final int selected;
    private PlaybackStatus(JSONObject data)throws JSONException {
        duration=number(data,"duration");time=Math.min(number(data,"time"),duration);
        if(!(data.get("paused") instanceof Boolean))throw new JSONException("Invalid pause state");
        paused=data.getBoolean("paused");
        JSONObject captions=data.optJSONObject("captions"),skips=data.optJSONObject("skips");
        tracks=new JSONArray();JSONArray list=captions==null?null:captions.optJSONArray("list");
        if(list!=null){if(list.length()>32)throw new JSONException("Too many caption tracks");for(int i=0;i<list.length();i++){Object label=list.get(i);if(!(label instanceof String)||((String)label).length()>128)throw new JSONException("Invalid caption label");tracks.put(((String)label).replaceAll("[\\p{Cntrl}]"," "));}}
        int index=captions==null?0:captions.optInt("selected",0);selected=index>=0&&index<tracks.length()?index:0;
        intro=skips!=null&&Boolean.TRUE.equals(skips.opt("intro"));outro=skips!=null&&Boolean.TRUE.equals(skips.opt("outro"));
    }
    private static double number(JSONObject data,String key)throws JSONException{
        Object value=data.get(key);if(!(value instanceof Number))throw new JSONException("Invalid time");double n=((Number)value).doubleValue();
        if(Double.isNaN(n)||Double.isInfinite(n)||n<0||n>MAX_SECONDS)throw new JSONException("Time out of range");return n;
    }
    static PlaybackStatus parse(String json)throws JSONException {if(json==null||json.length()>16384)throw new JSONException("Invalid status length");return new PlaybackStatus(new JSONObject(json));}
}
