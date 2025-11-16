package http;

import http.request.HttpRequest;
import http.response.HttpResponse;
import http.service.DatabaseService;
import http.service.StatisticService;

import java.io.IOException;
import java.net.Socket;

public class StatsHandler extends BaseHandler {

    private final StatisticService statisticService;
    private final DatabaseService databaseService;

    public StatsHandler(DatabaseService databaseService) {
        this.statisticService = new StatisticService(databaseService);
        this.databaseService = databaseService;
    }

    @Override
    public void handleRequest(HttpRequest request, HttpResponse response, Socket socket) throws IOException {
        if (request.getPath().equals("/stats")) {
            String report = statisticService.generateHtmlReport();
            response = HttpResponse.ok(report.getBytes(), "text/html");
            passToNext(request, response, socket);
        } else {
            String clientIp = socket.getInetAddress().getHostAddress();
            databaseService.logTransaction(clientIp,
                    request.getMethod().getType(),
                    request.getPath(), request.getBody(),
                    response.getStatus().getCode(),
                    0);
        }
    }
}
