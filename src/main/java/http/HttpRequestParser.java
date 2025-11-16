package http.request;

import common.HttpHeaders;
import common.HttpMethod;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.*;
import java.util.stream.Collectors;

public class HttpRequestParser {

    public static HttpRequest parse(InputStream inputStream) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
        String requestLine = reader.readLine();
        System.out.println("request line: " + requestLine + " porno");
        if (requestLine == null || requestLine.isEmpty()) {
            throw new IOException("request line is empty");
        }

        String[] requestLineParts = requestLine.split(" ");
        if (requestLineParts.length != 3) {
            throw new IOException("request line is incorrect");
        }

        HttpMethod httpMethod = HttpMethod.valueOf(requestLineParts[0].toUpperCase());
        String fullPath = requestLineParts[1];

        String httpVersion = requestLineParts[2];

        String path;
        Map<String, String> queryParams = new HashMap<>();
        int queryIndex = fullPath.indexOf("?");

        if (queryIndex != -1) {
            path = fullPath.substring(0, queryIndex);
            String queryString = fullPath.substring(queryIndex + 1);
            queryParams = parseQueryString(queryString);
        } else {
            path = fullPath;
        }

        Map<String, List<String>> headers = new HashMap<>();

        String headerLine;
        while ((headerLine = reader.readLine()) != null && !headerLine.isEmpty()) {
            int colonIndex = headerLine.indexOf(":");
            if (colonIndex != -1) {
                String key = headerLine.substring(0, colonIndex);
                String value = headerLine.substring(colonIndex + 1);
                if (headers.containsKey(key)) {
                    headers.get(key).add(value);
                } else {
                    List<String> values = List.of(value);
                    headers.put(key, values);
                }
            }
        }

        HttpHeaders httpHeaders = new HttpHeaders(headers);

        List<String> contentTypeValues = headers.get("Content-Type");
        String contentLength = null;

        if (contentTypeValues != null && !contentTypeValues.isEmpty()) {
            contentLength = headers.get("Content-Length").getFirst();
        }

        System.out.println("content length: " + contentLength);

        HttpRequest request = new HttpRequest(httpMethod, path, queryParams, httpHeaders);

        if (contentLength != null && !contentLength.isEmpty()) {
            try {
                int contentLengthInt = Integer.parseInt(contentLength.trim());
                if (contentLengthInt > 0) {
                    char[] bodyChars = new char[contentLengthInt];
                    int bytesRead = reader.read(bodyChars, 0, contentLengthInt);
                    if (bytesRead == contentLengthInt) {
                        request.setBody(new String(bodyChars));
                    } else {
                        throw new IOException("request content length is incorrect");
                    }
                }
            } catch (NumberFormatException e) {
                throw new IOException("request content is incorrect");
            }
        }

        return request;
    }

    private static Map<String, String> parseQueryString(String queryString) {
        if (queryString == null || queryString.isEmpty()) {
            return new HashMap<>();
        }

        String[] values = queryString.split("&");
        return Arrays.stream(values)
                .map(param -> param.split("="))
                .collect(Collectors.toMap(
                        arr -> arr[0],
                        arr -> arr[1]
                ));
    }
}
