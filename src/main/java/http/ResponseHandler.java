package http;

import http.request.HttpRequest;
import http.response.HttpResponse;

import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public class ResponseHandler extends BaseHandler {

    private static final Logger logger = Logger.getGlobal();

    @Override
    public void handleRequest(HttpRequest request, HttpResponse response, Socket socket) throws IOException {
        OutputStream out = socket.getOutputStream();
        sendResponse(out, response);
        passToNext(request, response, socket);
    }

    private void sendResponse(OutputStream out, HttpResponse response) throws IOException {

        logger.info("Sending response to client: " + response.toString());

        PrintWriter headerWriter = new PrintWriter(new OutputStreamWriter(out, StandardCharsets.UTF_8));
        headerWriter.println("HTTP/1.1 " + response.getStatus().getCode() + " " + response.getStatus().getMessage());

        for  (Map.Entry<String, List<String>> header : response.getHeaders().entrySet()) {
            for (String h : header.getValue()) {
                headerWriter.println(header.getKey() + ": " + h);
            }
        }

        headerWriter.println();
        headerWriter.flush();

        if (response.getResponseBody() != null && response.getResponseBody().length > 0) {
            out.write(response.getResponseBody());
            out.flush();
        }
    }
}
