package common;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HttpHeaders {

    private final Map<String, List<String>> headers;

    public HttpHeaders(Map<String, List<String>> headers) {
        this.headers = headers;
    }

    public static HttpHeaders fromHeadersList(List<String> headersList) {
        Map<String, List<String>> headers = new HashMap<>();

        headersList.forEach(line -> {
           int colonIndex = line.indexOf(':');
           if (colonIndex != -1) {
               String name = line.substring(0, colonIndex).trim();
               String value = line.substring(colonIndex + 1).trim();
               headers.computeIfAbsent(name.toLowerCase(), key -> new ArrayList<>()).add(value);
           }
        });

        return new HttpHeaders(headers);
    }

    public Map<String, List<String>> getHeaders() {
        return headers;
    }
}
