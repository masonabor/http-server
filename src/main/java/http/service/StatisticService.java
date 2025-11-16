package http.statistic;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class StatisticService {

    public String generateHtmlReport(Connection conn) {
        StringBuilder html = new StringBuilder();

        // --- 1. Отримуємо всі дані (в одному місці) ---
        double avgTime = 0;
        List<StatRow> statusCounts = new ArrayList<>();
        List<StatRow> topPages = new ArrayList<>();
        List<RecentRequest> recentRequests = new ArrayList<>();

        try {
            // Викликаємо наші приватні методи
            avgTime = getAverageResponseTime(conn);
            statusCounts = getStatusCodeCounts(conn);
            topPages = getTopPages(conn);
            recentRequests = getRecentRequests(conn);
        } catch (SQLException e) {
            System.err.println("Помилка отримання статистики з БД: " + e.getMessage());
            return "<html><body><h1>Помилка сервера</h1><p>Не вдалося завантажити статистику.</p></body></html>";
        }

        // --- 2. Будуємо HTML (логіка представлення) ---

        // Заголовок та стилі
        html.append("<!DOCTYPE html>\n<html lang='uk'>\n<head>\n")
                .append("<meta charset='UTF-8'>\n<title>Статистика Сервера</title>\n")
                .append("<style>\n")
                .append("body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; background-color: #f6f8fa; margin: 0; padding: 20px; }\n")
                .append("h1, h2 { color: #24292e; border-bottom: 2px solid #e1e4e8; padding-bottom: 10px; }\n")
                .append("table { border-collapse: collapse; width: 100%; margin-bottom: 30px; background-color: #fff; border: 1px solid #d1d5da; border-radius: 6px; overflow: hidden; }\n")
                .append("th, td { border: 1px solid #d1d5da; padding: 12px 15px; text-align: left; }\n")
                .append("th { background-color: #f6f8fa; font-weight: 600; }\n")
                .append("tr:nth-child(even) { background-color: #f6f8fa; }\n")
                .append(".container { max-width: 1200px; margin: 0 auto; }\n")
                .append(".stat-box { background-color: #fff; border: 1px solid #d1d5da; border-radius: 6px; padding: 20px; margin-bottom: 20px; }\n")
                .append(".stat-box h2 { margin-top: 0; }")
                .append(".stat-box p { font-size: 2.5em; font-weight: 600; color: #007bff; margin: 0; }")
                .append("</style>\n</head>\n<body>\n")
                .append("<div class='container'>\n")
                .append("<h1>Панель Статистики Сервера</h1>\n");

        // Блок: Середній час
        html.append("<div class='stat-box'>\n")
                .append("<h2>Середній час відповіді</h2>\n")
                .append(String.format("<p>%.2f мс</p>\n", avgTime))
                .append("</div>\n");

        // Блок: Статус-коди
        html.append("<h2>Відповіді за Статус-кодом</h2>\n<table>\n")
                .append("<tr><th>Статус-код</th><th>Кількість</th></tr>\n");
        for (StatRow row : statusCounts) {
            html.append("<tr><td>").append(row.key()).append("</td><td>").append(row.value()).append("</td></tr>\n");
        }
        html.append("</table>\n");

        // Блок: Топ сторінок
        html.append("<h2>Найпопулярніші Запити</h2>\n<table>\n")
                .append("<tr><th>Шлях</th><th>Кількість хітів</th></tr>\n");
        for (StatRow row : topPages) {
            html.append("<tr><td>").append(row.key()).append("</td><td>").V(row.value()).append("</td></tr>\n");
        }
        html.append("</table>\n");

        // Блок: Останні запити
        html.append("<h2>Останні 10 Запитів</h2>\n<table>\n")
                .append("<tr><th>Час</th><th>IP</th><th>Метод</th><th>Шлях</th><th>Статус</th><th>Час (мс)</th></tr>\n");
        for (RecentRequest req : recentRequests) {
            html.append("<tr>")
                    .append("<td>").append(req.timestamp()).append("</td>")
                    .append("<td>").append(req.ip()).append("</td>")
                    .append("<td>").append(req.method()).append("</td>")
                    .append("<td>").append(req.path()).append("</td>")
                    .append("<td>").append(req.status()).append("</td>")
                    .append("<td>").append(req.duration()).append("</td>")
                    .append("</tr>\n");
        }
        html.append("</table>\n");

        // Кінець
        html.append("</div>\n</body>\n</html>");

        return html.toString();
    }
}
