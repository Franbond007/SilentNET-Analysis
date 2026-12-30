// NOT part of the malware. This class replaces every dangerous call,
// so the readable code cannot send, write or start anything.
package silentnet.readable;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;

final class Defanged {

    static Process startProcess(ProcessBuilder pb) throws IOException {
        throw new IOException("Defanged: process start blocked");
    }

    static Http.Response send(String method, String url) throws IOException {
        throw new IOException("Defanged: network access blocked");
    }

    static void createDirectories(Path dir) throws IOException {
        throw new IOException("Defanged: directory creation blocked");
    }

    static void writeFile(Path target, InputStream data) throws IOException {
        throw new IOException("Defanged: file write blocked");
    }
}
