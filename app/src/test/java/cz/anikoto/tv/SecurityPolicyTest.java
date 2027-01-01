package cz.anikoto.tv;

import org.junit.Test;
import static org.junit.Assert.*;

public class SecurityPolicyTest {
    @Test public void permitsExactCatalogHttpsOrigins(){
        assertTrue(SecurityPolicy.catalog("https://anikoto.cz/home"));
        assertTrue(SecurityPolicy.catalog("https://ANIKOTO.CZ:443/filter?keyword=One%20Piece"));
    }
    @Test public void rejectsOriginConfusionAndUnsafeTransports(){
        String[] attacks={null,"http://anikoto.cz/home","https://anikoto.cz.evil.test/","https://evil.test/?https://anikoto.cz","https://anikoto.cz@evil.test/","https://evil@anikoto.cz/","https://anikoto.cz:8443/","https://anikoto.cz./","https://anikoto%2ecz/","https://anikoto.cz\\@evil.test/","https://anikoto.cz/\n","file:///etc/passwd","javascript:alert(1)","data:text/html,hello","//anikoto.cz/home","https://127.0.0.1/"};
        for(String attack:attacks)assertFalse(String.valueOf(attack),SecurityPolicy.catalog(attack));
    }
    @Test public void separatesPlayerImagesAndCatalogPrivileges(){
        assertTrue(SecurityPolicy.player("https://megaplay.buzz/stream/example"));
        assertFalse(SecurityPolicy.catalog("https://megaplay.buzz/"));
        assertFalse(SecurityPolicy.player("https://megaplay.buzz.evil.test/"));
        assertTrue(SecurityPolicy.image("https://cdn.anipixcdn.co/poster.jpg"));
        assertFalse(SecurityPolicy.image("https://localhost/poster.jpg"));
        assertFalse(SecurityPolicy.image("https://anikoto.cz/poster.jpg"));
        assertFalse(SecurityPolicy.scriptOrigins().contains("*"));
    }
}
