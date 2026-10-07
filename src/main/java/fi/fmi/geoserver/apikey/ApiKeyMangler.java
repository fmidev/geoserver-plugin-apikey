package fi.fmi.geoserver.apikey;

import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.geoserver.ows.URLMangler;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/** Re-injects the request API key at the beginning of GeoServer backlink paths. */
public class ApiKeyMangler implements URLMangler {
    private static final Logger LOGGER = Logger.getLogger(ApiKeyMangler.class.getName());
    private static final String API_KEY_HEADER = "fmi-apikey";
    private static final String OMIT_API_KEY_HEADER = "omit-fmi-apikey";
    private static final String API_KEY_URL_PATH = "/fmi-apikey/";

    @Override
    public void mangleURL(StringBuilder baseURL, StringBuilder path, Map<String, String> kvp, URLType type) {
        if (baseURL == null || type == URLType.EXTERNAL) {
            return;
        }
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (!(attributes instanceof ServletRequestAttributes servletAttributes)) {
            return;
        }
        HttpServletRequest request = servletAttributes.getRequest();
        String omit = request.getHeader(OMIT_API_KEY_HEADER);
        if (omit != null && !omit.equals("0") && !omit.equals("false")) {
            return;
        }
        String apiKey = request.getHeader(API_KEY_HEADER);
        if (apiKey == null || apiKey.isEmpty()) {
            return;
        }
        String apiKeyPath = API_KEY_URL_PATH + apiKey;
        if (baseURL.length() == 0) {
            baseURL.append(apiKeyPath).append('/');
            return;
        }
        try {
            URI uri = new URI(baseURL.toString());
            if (uri.getRawAuthority() == null || uri.getScheme() == null) {
                return;
            }
            String basePath = uri.getRawPath();
            if (basePath.equals(apiKeyPath) || basePath.startsWith(apiKeyPath + "/")) {
                return;
            }
            // Insert after the authority, before the path, query and fragment. Searching for
            // the path itself would match a root slash in the protocol or a path in the host.
            int pathIndex = uri.getScheme().length() + 3 + uri.getRawAuthority().length();
            baseURL.insert(pathIndex, apiKeyPath + (basePath.isEmpty() ? "/" : ""));
        } catch (URISyntaxException e) {
            LOGGER.log(Level.FINE, "Cannot add API key to a malformed backlink");
        }
    }
}
