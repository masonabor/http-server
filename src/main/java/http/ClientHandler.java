package http;

import http.request.HttpRequest;
import http.service.DatabaseService;
import routing.Router;

import java.io.*;
import java.net.Socket;
import java.util.logging.Logger;

record ClientHandler(Socket socket, Router router, HandlerInvoker handlerInvoker,
                     DatabaseService databaseService) implements Runnable {

    private static final Logger logger = Logger.getGlobal();

    @Override
    public void run() {
        HttpRequest request;

        try (Socket s = this.socket;
             InputStream in = s.getInputStream()) {

            request = HttpRequestParser.parse(in);

            HttpHandler routingHandler = new RoutingHandler(router, handlerInvoker);
            HttpHandler statsHandler = new StatsHandler(databaseService);
            HttpHandler responseHandler = new ResponseHandler();

            if (!request.getPath().equals("/stats")) {
                routingHandler.setHandler(responseHandler)
                        .setHandler(statsHandler);

                routingHandler.handleRequest(request, null, this.socket);
            } else {
                statsHandler.setHandler(responseHandler);
                statsHandler.handleRequest(request, null, this.socket);
            }

        } catch (IOException e) {
            logger.info("Error while handling request: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
