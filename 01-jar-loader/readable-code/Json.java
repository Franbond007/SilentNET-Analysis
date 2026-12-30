// Private helper methods in the original, copied into several classes. Merged here.
package silentnet.readable;

/** Minimal JSON handling through text search, so no library is needed. */
final class Json {

    static String escape(String s) {
        if (s == null) return "";
        StringBuilder out = new StringBuilder();
        for (char c : s.toCharArray()) {
            switch (c) {
                case '\t' -> out.append("\\t");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                default -> out.append(c < ' ' ? String.format("\\u%04x", (int) c) : String.valueOf(c));
            }
        }
        return out.toString();
    }

    /** Looks for "key":"value". The text "null" counts as missing. */
    static String readString(String json, String key) {
        String pattern = "\"" + key + "\":\"";
        int start = json.indexOf(pattern);
        if (start == -1) return null;
        StringBuilder out = new StringBuilder();
        boolean escaped = false;
        for (int i = start + pattern.length(); i < json.length(); i++) {
            char c = json.charAt(i);
            if (escaped) {
                out.append(switch (c) {
                    case 'n' -> '\n';
                    case 'r' -> '\r';
                    case 't' -> '\t';
                    default -> c;
                });
                escaped = false;
            } else if (c == '\\') {
                escaped = true;
            } else if (c == '"') {
                break;
            } else {
                out.append(c);
            }
        }
        return out.toString().equals("null") ? null : out.toString();
    }

    /** Reads the "result" field from the Polygon node's response. */
    static String readHexResult(String json) {
        int field = json.indexOf("\"result\"");
        if (field == -1) return null;
        int start = json.indexOf("\"", json.indexOf(":", field));
        int end = json.indexOf("\"", start + 1);
        return start == -1 || end == -1 ? null : json.substring(start + 1, end);
    }
}
