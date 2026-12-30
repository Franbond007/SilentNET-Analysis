// Original: net.fabric.znsdmltWsfofvsVnqjcniXweif and its three inner classes
// Described only, not rebuilt: nothing is sent here.
package silentnet.readable;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Hand-written HTTP/1.1 client on raw sockets.
 *
 * What the original does:
 *   1. Resolves the hostname with DNS over HTTPS: its own DNS packet, Base64-encoded as
 *      GET /dns-query?dns=... sent directly to 1.1.1.1:443 (SNI cloudflare-dns.com).
 *      This bypasses Windows DNS, the hosts file and local DNS filters.
 *      The result is cached for 5 minutes.
 *   2. Opens a socket to the IP: 10 s connect timeout, 30 s read timeout.
 *   3. Uses TLS with a TrustManager that accepts any certificate chain.
 *   4. Builds the request by hand ("Connection: close", browser user agent).
 *   5. Reads the response: Content-Length, chunked, or until the connection closes.
 */
final class Http {

    record Response(int status, byte[] body) {
        String text() {
            return new String(body, StandardCharsets.UTF_8);
        }
    }

    static Response get(String url, Map<String, String> headers) throws IOException {
        return Defanged.send("GET", url);
    }

    static Response post(String url, String body, String contentType, Map<String, String> headers)
            throws IOException {
        return Defanged.send("POST", url);
    }
}
