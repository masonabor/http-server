package http;

import http.request.HttpRequest;
import http.request.HttpRequestParser;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public class ClientHandler implements Runnable {

    private static Logger logger = Logger.getGlobal();

    private final Socket socket;
    private final Router router;
    private final HandlerInvoker handlerInvoker;

    public ClientHandler(Socket socket, Router router,  HandlerInvoker handlerInvoker) {
        this.socket = socket;
        this.router = router;
        this.handlerInvoker = handlerInvoker;
    }

    @Override
    public void run() {
        HttpResponse response;
        HttpRequest request;

        try (Socket s = this.socket;
            InputStream in = s.getInputStream();
            OutputStream out = s.getOutputStream()) {

            try {
                request = HttpRequestParser.parse(in);
                RouteMapping mapping = router.getRouteMapping(request.getMethod(), request.getPath());

                logger.info("RouteMapping" + mapping.toString());

                if (mapping != null) {
                    response = handlerInvoker.invoke(request, mapping);
                } else {
                    response = HttpResponse.notFound("", null); // default handler
                }
            } catch (Exception e) {
                e.printStackTrace();
                response = HttpResponse.notFound("", null);
            }

            logger.info(response.toString());

            sendResponse(out, response);

        } catch (IOException e) {
            e.printStackTrace();
        }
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
