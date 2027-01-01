package cz.anikoto.tv;

import java.net.URI;
import java.util.*;

/** Exact HTTPS origins. A trusted origin remains able to run its own JavaScript. */
final class SecurityPolicy {
    static final Set<String> CATALOG_HOSTS=Collections.singleton("anikoto.cz");
    static final Set<String> PLAYER_HOSTS=Collections.singleton("megaplay.buzz");
    static final Set<String> IMAGE_HOSTS=Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
        "cdn.anipixcdn.co","image.tmdb.org","media.themoviedb.org","s4.anilist.co")));
    static boolean allows(String value,Set<String> hosts){
        if(value==null||value.length()>8192||value.indexOf('\\')>=0)return false;
        try{
            URI uri=new URI(value);
            return "https".equalsIgnoreCase(uri.getScheme())&&uri.getRawUserInfo()==null&&
                (uri.getPort()==-1||uri.getPort()==443)&&uri.getHost()!=null&&
                hosts.contains(uri.getHost().toLowerCase(Locale.ROOT));
        }catch(Exception e){return false;}
    }
    static boolean catalog(String url){return allows(url,CATALOG_HOSTS);}
    static boolean image(String url){return allows(url,IMAGE_HOSTS);}
    static boolean player(String url){return allows(url,PLAYER_HOSTS);}
    static Set<String> origins(Set<String> hosts){Set<String> result=new HashSet<>();for(String host:hosts)result.add("https://"+host);return Collections.unmodifiableSet(result);}
    static Set<String> scriptOrigins(){Set<String> result=new HashSet<>(origins(CATALOG_HOSTS));result.addAll(origins(PLAYER_HOSTS));return Collections.unmodifiableSet(result);}
}
