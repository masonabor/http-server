package http;

import http.request.HttpRequest;
import http.response.HttpResponse;

import java.io.IOException;
import java.net.Socket;

abstract class BaseHandler implements HttpHandler {

    private HttpHandler nextHandler;

    @Override
    public HttpHandler setHandler(HttpHandler handler) {
        if (handler != null) {
            this.nextHandler = handler;
        }

        return handler;
    }

    protected void passToNext(HttpRequest request, HttpResponse response, Socket socket) throws IOException {
        if (nextHandler != null && request != null) {
            this.nextHandler.handleRequest(request, response, socket);
        }
    }
}
