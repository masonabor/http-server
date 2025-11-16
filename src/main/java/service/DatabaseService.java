package service;

import database.ConnectionManager;
import database.RecentRequest;
import database.StatRow;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Level; // Import Level for logging
import java.util.logging.Logger;


public class DatabaseService {

    private static final Logger logger = Logger.getLogger(DatabaseService.class.getName());

    private final ConnectionManager connectionManager;
    private final ExecutorService threadPool;

    public DatabaseService(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
        this.threadPool = Executors.newSingleThreadExecutor();
    }

    public void logTransaction(String clientIp,
                               String method,
                               String path,
                               String body,
                               int statusCode,
                               long durationMs) {

        this.threadPool.execute(() -> {
            logIntoDB(clientIp, method, path, body, statusCode, durationMs);
        });
    }

    void logIntoDB(String clientIp,
                   String method,
                   String path,
                   String body,
                   int statusCode,
                   long durationMs) {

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
                        stmt.setNull(4, Types.BIGINT);
                    }

                    stmt.executeUpdate();
                    try (ResultSet rs = stmt.getGeneratedKeys()) {
                        if (rs.next()) {
                            requestId = rs.getLong(1);
                        }
                    }
                }

                if (requestId == null) {
                    throw new SQLException("Failed to create request record, rolling back.");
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

                logger.warning("Error during transaction logging, rolling back: " + e.getMessage());
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    logger.severe("CRITICAL: Failed to rollback transaction: " + ex.getMessage());
                }
            } finally {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) {
                    logger.log(Level.WARNING, "Failed to reset auto-commit to true", e);
                }
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to get connection or start transaction", e);
        }
    }

    double getAverageResponseTime() throws SQLException {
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

    List<StatRow> getStatusCodeCounts() throws SQLException {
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

    List<StatRow> getTopPages() throws SQLException {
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

    List<RecentRequest> getRecentRequests() throws SQLException {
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