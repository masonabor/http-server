package http.response;

import com.google.gson.Gson;
import common.ContentType; // Припускаю, що у вас є цей enum
import common.HttpHeaders;
import common.HttpStatus;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class HttpResponse {

    private HttpStatus status;
    private HttpHeaders headers;
    private byte[] responseBody;

    private HttpResponse() {}

    public static HttpResponse ok(byte[] body, String contentType) {
        HttpResponse response = new HttpResponse();
        response.setStatus(HttpStatus.OK);
        response.setResponseBody(body != null ? body : new byte[0]);

        Map<String, List<String>> mapHeaders = new HashMap<>();
        mapHeaders.put("Content-Length", List.of(String.valueOf(response.getResponseBody().length)));
        mapHeaders.put("Content-Type", List.of(contentType));

        response.setHeaders(new HttpHeaders(mapHeaders));
        return response;
    }

    public static HttpResponse okText(String text) {
        byte[] body = (text != null ? text : "").getBytes(StandardCharsets.UTF_8);
        return ok(body, ContentType.PLAIN.getContentType() + "; charset=utf-8");
    }

    public static HttpResponse okJson(Object object) {
        Gson gson = new Gson();
        String json = gson.toJson(object);
        byte[] body = json.getBytes(StandardCharsets.UTF_8);

        return ok(body, ContentType.JSON.getContentType() + "; charset=utf-8");
    }

    public static HttpResponse notFound() {
        return notFound(null);
    }

    public static HttpResponse notFound(String message) {
        String htmlMessage = (message != null && !message.isEmpty())
                ? "<h1>404 Not Found</h1><p>" + message + "</p>"
                : "<h1>404 Not Found</h1>";

        byte[] body = htmlMessage.getBytes(StandardCharsets.UTF_8);

        HttpResponse response = ok(body, ContentType.HTML.getContentType() + "; charset=utf-8");
        response.setStatus(HttpStatus.NOT_FOUND);
        return response;
    }

    public static HttpResponse internalError(String message) {
        String htmlMessage = (message != null && !message.isEmpty())
                ? "<h1>500 Internal Server Error</h1><p>" + message + "</p>"
                : "<h1>500 Internal Server Error</h1>";

        byte[] body = htmlMessage.getBytes(StandardCharsets.UTF_8);

        HttpResponse response = ok(body, ContentType.HTML.getContentType() + "; charset=utf-8");
        response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        return response;
    }

    public static HttpResponse badRequest(String message) {
        String plainMessage = (message != null) ? message : "Bad Request";
        byte[] body = plainMessage.getBytes(StandardCharsets.UTF_8);

        HttpResponse response = ok(body, ContentType.PLAIN.getContentType() + "; charset=utf-8");
        response.setStatus(HttpStatus.BAD_REQUEST);
        return response;
    }

    public static HttpResponse redirect(String url) {
        HttpResponse response = new HttpResponse();
        response.setStatus(HttpStatus.FOUND); // 302
        response.setResponseBody(new byte[0]); // Тіло відсутнє

        Map<String, List<String>> mapHeaders = new HashMap<>();
        mapHeaders.put("Location", List.of(url));
        mapHeaders.put("Content-Length", List.of("0"));

        response.setHeaders(new HttpHeaders(mapHeaders));
        return response;
    }

    public static HttpResponse noContent() {
        HttpResponse response = new HttpResponse();
        response.setStatus(HttpStatus.NO_CONTENT); // 204
        response.setResponseBody(new byte[0]);

        Map<String, List<String>> mapHeaders = new HashMap<>();
        mapHeaders.put("Content-Length", List.of("0"));

        response.setHeaders(new HttpHeaders(mapHeaders));
        return response;
    }

    public void setStatus(HttpStatus status) {
        this.status = status;
    }

    public void setHeaders(HttpHeaders headers) {
        this.headers = headers;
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
        int bodyLength = (responseBody != null) ? responseBody.length : 0;
        return "HttpResponse{" +
                "status=" + status +
                ", headers=" + headers +
                ", responseBodyLength=" + bodyLength + " bytes" +
                '}';
    }
}