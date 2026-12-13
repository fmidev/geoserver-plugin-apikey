package fi.fmi.geoserver.apikey;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.HashMap;
import java.util.Map;
import org.geoserver.ows.URLMangler.URLType;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.springframework.context.support.ClassPathXmlApplicationContext;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

public class ApiKeyManglerTest {
    private MockHttpServletRequest request;
    private final ApiKeyMangler mangler = new ApiKeyMangler();

    @Before
    public void bindRequest() {
        request = new MockHttpServletRequest();
        request.addHeader("fmi-apikey", "abc");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    @After
    public void unbindRequest() {
        RequestContextHolder.resetRequestAttributes();
    }

    private String mangle(String base, URLType type) {
        StringBuilder url = new StringBuilder(base);
        StringBuilder path = new StringBuilder("wms");
        Map<String, String> kvp = new HashMap<>(Map.of("SERVICE", "WMS"));
        mangler.mangleURL(url, path, kvp, type);
        assertEquals("wms", path.toString());
        assertEquals(Map.of("SERVICE", "WMS"), kvp);
        return url.toString();
    }

    @Test
    public void addsKeyToContextRootAndEmptyPaths() {
        for (String path : new String[] {"/geoserver", "/", ""}) {
            String expected = "https://example.com/fmi-apikey/abc" + (path.isEmpty() ? "/" : path);
            assertEquals(expected, mangle("https://example.com" + path, URLType.SERVICE));
        }
        assertEquals("/fmi-apikey/abc/", mangle("", URLType.SERVICE));
    }

    @Test
    public void preservesAuthorityEscapedPathQueryAndFragment() {
        assertEquals(
                "https://user@[::1]:8443/fmi-apikey/abc/a%20b?x=%2F#part",
                mangle("https://user@[::1]:8443/a%20b?x=%2F#part", URLType.SERVICE));
        assertEquals(
                "https://example.com/fmi-apikey/abc/?x=1#part",
                mangle("https://example.com?x=1#part", URLType.SERVICE));
    }

    @Test
    public void repeatedManglingDoesNotDuplicateKey() {
        for (String suffix : new String[] {"", "/", "/geoserver"}) {
            String base = "https://example.com/fmi-apikey/abc" + suffix;
            assertEquals(base, mangle(mangle(base, URLType.SERVICE), URLType.SERVICE));
        }
        assertEquals(
                "https://example.com/fmi-apikey/abc/fmi-apikey/abcd/geoserver",
                mangle("https://example.com/fmi-apikey/abcd/geoserver", URLType.SERVICE));
    }

    @Test
    public void honorsOmitHeader() {
        for (String omit : new String[] {"true", "1", ""}) {
            request.removeHeader("omit-fmi-apikey");
            request.addHeader("omit-fmi-apikey", omit);
            assertEquals("https://example.com/", mangle("https://example.com/", URLType.SERVICE));
        }
        for (String omit : new String[] {"false", "0"}) {
            request.removeHeader("omit-fmi-apikey");
            request.addHeader("omit-fmi-apikey", omit);
            assertEquals("https://example.com/fmi-apikey/abc/", mangle("https://example.com/", URLType.SERVICE));
        }
    }

    @Test
    public void externalLinksAndMissingKeysAreUnchanged() {
        assertEquals("https://example.com/", mangle("https://example.com/", URLType.EXTERNAL));
        request.removeHeader("fmi-apikey");
        assertEquals("https://example.com/", mangle("https://example.com/", URLType.SERVICE));
        request.addHeader("fmi-apikey", "");
        assertEquals("https://example.com/", mangle("https://example.com/", URLType.SERVICE));
    }

    @Test
    public void missingRequestAndMalformedUrlsAreUnchanged() {
        assertEquals("relative/path", mangle("relative/path", URLType.SERVICE));
        assertEquals("https://bad host/", mangle("https://bad host/", URLType.SERVICE));
        RequestContextHolder.resetRequestAttributes();
        assertEquals("https://example.com/", mangle("https://example.com/", URLType.SERVICE));
        mangler.mangleURL(null, null, null, URLType.SERVICE);
    }

    @Test
    public void springDiscoversPlugin() {
        try (ClassPathXmlApplicationContext context = new ClassPathXmlApplicationContext("applicationContext.xml")) {
            assertNotNull(context.getBean(ApiKeyMangler.class));
        }
    }
}
