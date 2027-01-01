package cz.anikoto.tv;

import android.graphics.*;
import java.net.*;
import java.io.*;

final class ImageFetcher {
    static Bitmap fetch(String url)throws Exception{
        for(int redirects=0;redirects<=4;redirects++){
            if(!SecurityPolicy.image(url))throw new SecurityException("Image origin is not allowed");
            HttpURLConnection connection=(HttpURLConnection)new URL(url).openConnection();connection.setInstanceFollowRedirects(false);connection.setConnectTimeout(12000);connection.setReadTimeout(12000);
            try{
                int status=connection.getResponseCode();
                if(status==301||status==302||status==303||status==307||status==308){String location=connection.getHeaderField("Location");if(location==null)throw new IOException("Invalid image redirect");url=new URI(url).resolve(location).toString();continue;}
                String type=connection.getContentType();
                if(status!=200||type==null||!type.toLowerCase(java.util.Locale.ROOT).startsWith("image/")||connection.getContentLength()>8*1024*1024)throw new IOException("Invalid image response");
                ByteArrayOutputStream bytes=new ByteArrayOutputStream();try(InputStream in=connection.getInputStream()){byte[] buffer=new byte[8192];int count;while((count=in.read(buffer))!=-1){if(bytes.size()+count>8*1024*1024)throw new IOException("Image is too large");bytes.write(buffer,0,count);}}
                byte[] encoded=bytes.toByteArray();BitmapFactory.Options options=new BitmapFactory.Options();options.inJustDecodeBounds=true;BitmapFactory.decodeByteArray(encoded,0,encoded.length,options);
                if(options.outWidth<=0||options.outHeight<=0||options.outWidth>32768||options.outHeight>32768)throw new IOException("Invalid image size");
                options.inJustDecodeBounds=false;options.inSampleSize=1;while(options.outWidth/options.inSampleSize>1024||options.outHeight/options.inSampleSize>1024)options.inSampleSize*=2;
                return BitmapFactory.decodeByteArray(encoded,0,encoded.length,options);
            }finally{connection.disconnect();}
        }
        throw new IOException("Too many image redirects");
    }
}
