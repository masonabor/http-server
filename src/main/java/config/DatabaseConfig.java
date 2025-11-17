package config;

import java.io.*;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Logger;

public class DatabaseConfig {

    private static final Logger logger = Logger.getGlobal();

    private String DB_URL;
    private String DB_USER;
    private String DB_PASSWORD;
    private Driver DRIVER;

    public DatabaseConfig(String propertiesFile) {
        this.loadConfig(propertiesFile);
    }

    private void loadConfig(String fileName) {
        try {
            ClassLoader loader = ClassLoader.getSystemClassLoader();
            InputStream in = loader.getResourceAsStream(fileName);

            Properties properties = new Properties();

            if (in != null) {
                properties.load(new InputStreamReader(in));
            }

            this.DB_URL = properties.getProperty("db.url");
            this.DB_USER = properties.getProperty("db.user");
            this.DB_PASSWORD = properties.getProperty("db.password");
            String DB_DRIVER = properties.getProperty("db.driver");
            Class.forName(DB_DRIVER);
            this.DRIVER = DriverManager.getDriver(this.DB_URL);
        } catch (IOException | SQLException | ClassNotFoundException e) {
            logger.severe("Error loading config file: " + fileName + " | DatabaseConfig");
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
