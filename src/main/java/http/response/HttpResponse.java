package http.response;

import common.HttpHeaders;
import common.HttpStatus;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class HttpResponse {

    private HttpStatus status;
    private HttpHeaders headers;
    private byte[] responseBody;

    private HttpResponse(HttpStatus status, HttpHeaders headers, String responseBody) {
        this.status = status;
        this.headers = headers;
        this.responseBody = responseBody.getBytes();
    }

    private HttpResponse() {}

    //TODO method or factory for response bytes

    public static HttpResponse ok(byte[] body,  HttpHeaders headers, String contentType) {
        HttpResponse response = new HttpResponse();
        response.setStatus(HttpStatus.OK);
        response.setHeaders(headers);
        response.setResponseBody(body);
        return response;
    }

    public static HttpResponse ok(byte[] body, String contentType) {
        Map<String, List<String>> mapHeaders = new HashMap<>();
        mapHeaders.put("Content-Length", List.of(String.valueOf(body.length)));
        mapHeaders.put("Content-Type", List.of(contentType));

        HttpHeaders headers = new HttpHeaders(mapHeaders);
        return ok(body, headers,  contentType);
    }



    public static HttpResponse notFound(String message,  HttpHeaders headers) {
        byte[] body = message.getBytes();
        HttpResponse response = new HttpResponse();
        response.setStatus(HttpStatus.NOT_FOUND);
        response.setHeaders(headers);
        response.setResponseBody(body);
        return response;
    }

    public static HttpResponse status(HttpStatus status) {
        return new HttpResponse(status, null, null);
    }

    public HttpResponse headers(HttpHeaders headers) {
        this.headers = headers;
        return this;
    }

    public HttpResponse body(String body) {
        this.responseBody = body.getBytes();
        return this;
    }

    public HttpResponse body(byte[] body) {
        this.responseBody = body;
        return this;
    }

    public HttpResponse build() {
        return this;
    }

    private void setHeaders(HttpHeaders headers) {
        this.headers = headers;
    }

    public void setStatus(HttpStatus status) {
        this.status = status;
    }

    public void setResponseBody(byte[] responseBody) {
        this.responseBody = responseBody;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public Map<String, List<String>> getHeaders() {
        return headers.getHeaders();
    }

    public byte[] getResponseBody() {
        return responseBody;
    }

    @Override
    public String toString() {
        return "HttpResponse{" +
                "status=" + status +
                ", headers=" + headers +
                ", responseBody=" + Arrays.toString(responseBody) +
                '}';
    }
}
