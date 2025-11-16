package http.database;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;


public class DatabaseService {

    private final ConnectionManager connectionManager;

    public DatabaseService(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    public void logTransaction(String clientIp, String method, String path,
                               String body, int statusCode, long durationMs) {

        try (Connection conn = connectionManager.getConnection()) {

            conn.setAutoCommit(false);

            Long bodyId = null;
            Long requestId = null;

            try {
                if (body != null && !body.isEmpty()) {
                    String sqlBody = "INSERT INTO request_bodies (content) VALUES (?)";
                    try (PreparedStatement stmt = conn.prepareStatement(sqlBody, Statement.RETURN_GENERATED_KEYS)) {
                        stmt.setString(1, body);
                        stmt.executeUpdate();
                        try (ResultSet rs = stmt.getGeneratedKeys()) {
                            if (rs.next()) {
                                bodyId = rs.getLong(1);
                            }
                        }
                    }
                }

                String sqlReq = "INSERT INTO requests (client_ip, http_method, request_path, body_id) VALUES (?, ?, ?, ?)";
                try (PreparedStatement stmt = conn.prepareStatement(sqlReq, Statement.RETURN_GENERATED_KEYS)) {
                    stmt.setString(1, clientIp);
                    stmt.setString(2, method);
                    stmt.setString(3, path);

                    if (bodyId != null) {
                        stmt.setLong(4, bodyId);
                    } else {
                        stmt.setNull(4, java.sql.Types.BIGINT);
                    }

                    stmt.executeUpdate();
                    try (ResultSet rs = stmt.getGeneratedKeys()) {
                        if (rs.next()) {
                            requestId = rs.getLong(1);
                        }
                    }
                }

                if (requestId == null) {
                    throw new SQLException("Не вдалося створити запис про запит, відкат.");
                }

                String sqlRes = "INSERT INTO responses (request_id, status_code, duration_ms) VALUES (?, ?, ?)";
                try (PreparedStatement stmt = conn.prepareStatement(sqlRes)) {
                    stmt.setLong(1, requestId);
                    stmt.setInt(2, statusCode);
                    stmt.setInt(3, (int) durationMs);
                    stmt.executeUpdate();
                }

                conn.commit();

            } catch (SQLException e) {
                System.err.println("Помилка під час логування транзакції, виконується відкат: " + e.getMessage());
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("Помилка під час відкату: " + ex.getMessage());
                }
            } finally {
                try {
                    conn.setAutoCommit(true); 
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }

        } catch (SQLException e) {
            System.err.println("Помилка при отриманні з'єднання з менеджера: " + e.getMessage());
            e.printStackTrace(); // Додаємо, щоб бачити помилку
        }
    }

    public double getAverageResponseTime() throws SQLException {
        String sql = "SELECT AVG(duration_ms) AS avg_response_time FROM responses;";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble("avg_response_time");
            }
        }
        return 0.0;
    }

    public List<StatRow> getStatusCodeCounts() throws SQLException {
        List<StatRow> stats = new ArrayList<>();
        String sql = "SELECT status_code, COUNT(*) AS total FROM responses GROUP BY status_code ORDER BY status_code;";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                stats.add(new StatRow(String.valueOf(rs.getInt("status_code")), rs.getInt("total")));
            }
        }
        return stats;
    }

    public List<StatRow> getTopPages() throws SQLException {
        List<StatRow> stats = new ArrayList<>();
        String sql = "SELECT request_path, COUNT(*) AS hits FROM requests GROUP BY request_path ORDER BY hits DESC LIMIT 5;";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                stats.add(new StatRow(rs.getString("request_path"), rs.getInt("hits")));
            }
        }
        return stats;
    }

    public List<RecentRequest> getRecentRequests() throws SQLException {
        List<RecentRequest> requests = new ArrayList<>();
        String sql = "SELECT r.timestamp, r.client_ip, r.http_method, r.request_path, res.status_code, res.duration_ms " +
                "FROM requests r JOIN responses res ON r.request_id = res.request_id " +
                "ORDER BY r.timestamp DESC LIMIT 10;";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                requests.add(new RecentRequest(
                        rs.getTimestamp("timestamp").toString(),
                        rs.getString("client_ip"),
                        rs.getString("http_method"),
                        rs.getString("request_path"),
                        rs.getInt("status_code"),
                        rs.getInt("duration_ms")
                ));
            }
        }
        return requests;
    }
}