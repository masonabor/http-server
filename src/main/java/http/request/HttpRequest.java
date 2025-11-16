package http.request;

import common.HttpHeaders;
import common.HttpMethod;

import java.util.*;

public class HttpRequest {

    private final HttpMethod method;
    private final String path;
    private final Map<String, String> queryParams;
    private Map<String, String> pathParams;
    private final HttpHeaders headers;
    private String body;

    public HttpRequest(HttpMethod method, String path, Map<String, String> queryParams, HttpHeaders headers) {
        this.method = method;
        this.path = path;
        this.queryParams = queryParams;
        this.pathParams = new HashMap<>();
        this.headers = headers;
    }

    public HttpMethod getMethod() {
        return method;
    }

    public String getPath() {
        return path;
    }

    public Map<String, String> getQueryParams() {
        return queryParams;
    }

    public Map<String, String> getPathParams() {
        return pathParams;
    }

    public HttpHeaders getHeaders() {
        return headers;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public void setPathParams(Map<String, String> pathParams) {
        this.pathParams = pathParams;
    }
}
