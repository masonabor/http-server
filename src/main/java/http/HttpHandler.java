package http;

import http.request.HttpRequest;
import http.response.HttpResponse;

import java.io.IOException;
import java.net.Socket;

interface HttpHandler {
    HttpHandler setHandler(HttpHandler handler);
    void handleRequest(HttpRequest request, HttpResponse response, Socket socket) throws IOException;
}
