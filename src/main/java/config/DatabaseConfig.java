package config;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DatabaseConfig {

    private static final Logger logger = Logger.getLogger(DatabaseConfig.class.getName());

    private String DB_URL;
    private String DB_USER;
    private String DB_PASSWORD;
    private Driver DRIVER;

    public DatabaseConfig(String filePath) {
        this.loadConfig(filePath);
    }

    private void loadConfig(String filePath) {
        try (InputStream input = new FileInputStream(filePath)) {

            Properties properties = new Properties();
            properties.load(input);

            this.DB_URL = properties.getProperty("db.url");
            this.DB_USER = properties.getProperty("db.user");
            this.DB_PASSWORD = properties.getProperty("db.password");

            String dbDriverClass = properties.getProperty("db.driver");

            if (dbDriverClass != null && !dbDriverClass.isEmpty()) {
                Class.forName(dbDriverClass);
            }

            this.DRIVER = DriverManager.getDriver(this.DB_URL);

            logger.info("Database configuration loaded successfully from: " + filePath);

        } catch (IOException e) {
            logger.log(Level.SEVERE, "File not found or cannot be read: " + filePath, e);
            throw new RuntimeException("Failed to load database configuration file", e);
        } catch (ClassNotFoundException e) {
            logger.log(Level.SEVERE, "Database Driver class not found", e);
            throw new RuntimeException("Database driver missing", e);
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "No suitable driver found for URL: " + this.DB_URL, e);
            throw new RuntimeException("Invalid database URL or driver", e);
        }
    }

    public Driver getDRIVER() {
        return DRIVER;
    }

    public String getDB_PASSWORD() {
        return DB_PASSWORD;
    }

    public String getDB_USER() {
        return DB_USER;
    }

    public String getDB_URL() {
        return DB_URL;
    }
}