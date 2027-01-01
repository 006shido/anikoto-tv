package cz.anikoto.tv;

import org.json.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class PlaybackStatusTest {
    private String status(){return "{\"time\":10,\"duration\":100,\"paused\":true,\"captions\":{\"list\":[\"Off\",\"English\"],\"selected\":1},\"skips\":{\"intro\":true}}";}
    private void rejects(String value){try{PlaybackStatus.parse(value);fail("Unsafe status accepted");}catch(JSONException expected){}}
    @Test public void readsBoundedPlaybackTelemetry()throws Exception{PlaybackStatus p=PlaybackStatus.parse(status());assertEquals(10,p.time,0);assertEquals(100,p.duration,0);assertTrue(p.paused);assertTrue(p.intro);assertFalse(p.outro);assertEquals(1,p.selected);}
    @Test public void rejectsInvalidNumbersAndTypes(){rejects(status().replace("\"time\":10","\"time\":-1"));rejects(status().replace("\"duration\":100","\"duration\":604801"));rejects(status().replace("\"time\":10","\"time\":\"NaN\""));rejects(status().replace("\"paused\":true","\"paused\":\"true\""));rejects("{}");rejects(null);}
    @Test public void clampsPositionAndSelection()throws Exception{PlaybackStatus p=PlaybackStatus.parse(status().replace("\"time\":10","\"time\":101").replace("\"selected\":1","\"selected\":9999"));assertEquals(100,p.time,0);assertEquals(0,p.selected);}
    @Test public void boundsMessageAndCaptionSizes()throws Exception{
        rejects(new String(new char[16385]).replace('\0',' '));
        JSONObject object=new JSONObject(status());JSONArray tracks=new JSONArray();for(int i=0;i<33;i++)tracks.put("Track");object.getJSONObject("captions").put("list",tracks);rejects(object.toString());
        tracks=new JSONArray().put(new String(new char[129]).replace('\0','x'));object.getJSONObject("captions").put("list",tracks);rejects(object.toString());
    }
}
