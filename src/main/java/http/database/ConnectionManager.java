package http.database;

import config.DatabaseConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionManager {

    private static ConnectionManager INSTANCE;

    private final String DB_URL;
    private final String DB_USER;
    private final String DB_PASSWORD;

    public ConnectionManager(DatabaseConfig databaseConfig) {
        this.DB_URL = databaseConfig.getDB_URL();
        this.DB_USER = databaseConfig.getDB_USER();
        this.DB_PASSWORD = databaseConfig.getDB_PASSWORD();
        INSTANCE = this;
    }

    public ConnectionManager getDatabaseManager() {
        return INSTANCE;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }
}
