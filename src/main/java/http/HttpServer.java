package http;

import config.DatabaseConfig;
import database.ConnectionManager;
import service.DatabaseService;
import routing.Router;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Logger;

public class HttpServer {
    private static final Logger logger = Logger.getGlobal();

    private final int port;
    private final Router router;
    private ServerSocket serverSocket;
    private ExecutorService threadPool;
    private final HandlerInvoker invoker;
    private final DatabaseService databaseService;

    private volatile boolean running;

    public HttpServer(int port, DatabaseConfig databaseConfig) {
        this.port = port;
        this.router = new Router();
        this.invoker = new HandlerInvoker();
        ConnectionManager connectionManager = new ConnectionManager(databaseConfig);
        this.databaseService = new DatabaseService(connectionManager);
    }

    public HttpServer(int port) {
        this.port = port;
        this.router = new Router();
        this.invoker = new HandlerInvoker();
        DatabaseConfig databaseConfig = new DatabaseConfig("src\\main\\resources\\database.properties");
        ConnectionManager connectionManager = new ConnectionManager(databaseConfig);
        this.databaseService = new DatabaseService(connectionManager);
    }

    public void registerController(Class<?> controller) {
        this.router.registerController(controller);
    }

    public void start() {
        this.threadPool = Executors.newFixedThreadPool(10);
        this.running = true;

        try {
            serverSocket = new ServerSocket(this.port);
            logger.info("Server started on port " + this.port);

            while (running) {
                Socket clientSocket = serverSocket.accept();

                ClientHandler clientHandler = new ClientHandler(clientSocket,
                        this.router,
                        this.invoker,
                        this.databaseService);

                this.threadPool.submit(clientHandler);
            }

        } catch (IOException e) {
            logger.warning("Could not start server on port " + this.port);
        } finally {
            stop();
        }

    }

    public void stop() {
        this.running = false;

        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            this.threadPool.shutdown();
        } catch (IOException e) {
            logger.warning("Could not stop server on port " + this.port);
        }
    }
}
