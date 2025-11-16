package http.service;


import http.database.RecentRequest;
import http.database.StatRow;

import java.sql.SQLException;
import java.util.List;

public record StatisticService(DatabaseService databaseService) {

    public String generateHtmlReport() {
        StringBuilder html = new StringBuilder();

        double avgTime;
        List<StatRow> statusCounts;
        List<StatRow> topPages;
        List<RecentRequest> recentRequests;

        try {
            avgTime = databaseService.getAverageResponseTime();
            statusCounts = databaseService.getStatusCodeCounts();
            topPages = databaseService.getTopPages();
            recentRequests = databaseService.getRecentRequests();

        } catch (SQLException e) {
            System.err.println("Помилка отримання статистики з БД: " + e.getMessage());
            return "<html><head><title>Error</title></head><body><h1>Server Error</h1><p>Could not load statistics: " + e.getMessage() + "</p></body></html>";
        }


        html.append("<!DOCTYPE html>\n<html lang='en'>\n<head>\n")
                .append("<meta charset='UTF-8'>\n<title>Server Statistics</title>\n")
                .append("<style>\n")
                .append("body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; background-color: #f6f8fa; margin: 0; padding: 20px; }\n")
                .append("h1, h2 { color: #24292e; border-bottom: 2px solid #e1e4e8; padding-bottom: 10px; }\n")
                .append("table { border-collapse: collapse; width: 100%; margin-bottom: 30px; background-color: #fff; border: 1px solid #d1d5da; border-radius: 6px; overflow: hidden; box-shadow: 0 2px 4px rgba(0,0,0,0.05); }\n")
                .append("th, td { border: 1px solid #d1d5da; padding: 12px 15px; text-align: left; }\n")
                .append("th { background-color: #f6f8fa; font-weight: 600; }\n")
                .append("tr:nth-child(even) { background-color: #fcfcfc; }\n")
                .append(".container { max-width: 1200px; margin: 0 auto; }\n")
                .append(".stat-box { background-color: #fff; border: 1px solid #d1d5da; border-radius: 6px; padding: 20px; margin-bottom: 20px; }\n")
                .append(".stat-box h2 { margin-top: 0; }")
                .append(".stat-box p { font-size: 2.5em; font-weight: 600; color: #007bff; margin: 0; }")
                .append("</style>\n</head>\n<body>\n")
                .append("<div class='container'>\n")
                .append("<h1>Server Statistics Dashboard</h1>\n");

        html.append("<div class='stat-box'>\n")
                .append("<h2>Average Response Time</h2>\n")
                .append(String.format("<p>%.2f ms</p>\n", avgTime))
                .append("</div>\n");

        html.append("<h2>Responses by Status Code</h2>\n<table>\n")
                .append("<tr><th>Status Code</th><th>Count</th></tr>\n");
        for (StatRow row : statusCounts) {
            html.append("<tr><td>").append(escapeHtml(row.key())).append("</td><td>").append(row.value()).append("</td></tr>\n");
        }
        html.append("</table>\n");

        html.append("<h2>Most Popular Requests</h2>\n<table>\n")
                .append("<tr><th>Path</th><th>Hits</th></tr>\n");
        for (StatRow row : topPages) {
            html.append("<tr><td>").append(escapeHtml(row.key())).append("</td><td>").append(row.value()).append("</td></tr>\n");
        }
        html.append("</table>\n");

        html.append("<h2>Last 10 Requests</h2>\n<table>\n")
                .append("<tr><th>Time</th><th>IP</th><th>Method</th><th>Path</th><th>Status</th><th>Duration (ms)</th></tr>\n");
        for (RecentRequest req : recentRequests) {
            html.append("<tr>")
                    .append("<td>").append(escapeHtml(req.timestamp())).append("</td>")
                    .append("<td>").append(escapeHtml(req.ip())).append("</td>")
                    .append("<td>").append(escapeHtml(req.method())).append("</td>")
                    .append("<td>").append(escapeHtml(req.path())).append("</td>")
                    .append("<td>").append(req.status()).append("</td>")
                    .append("<td>").append(req.duration()).append("</td>")
                    .append("</tr>\n");
        }
        html.append("</table>\n");

        html.append("</div>\n</body>\n</html>");

        return html.toString();
    }

    private String escapeHtml(String data) {
        if (data == null) return "";
        return data.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}