import http.ClientHandler;
import http.HandlerInvoker;
import http.Router;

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

    public HttpServer(int port) {
        this.port = port;
        this.router = new Router();
        this.invoker = new HandlerInvoker();
    }

    public void registerController(Class<?> controller) {
        this.router.registerController(controller);
    }

    public void start() {
        this.threadPool = Executors.newFixedThreadPool(10);

            try {
                serverSocket = new ServerSocket(this.port);
            logger.info("Server started on port " + this.port);

            while (true) {
                Socket clientSocket = serverSocket.accept();

                ClientHandler clientHandler = new ClientHandler(clientSocket, this.router, this.invoker);
                this.threadPool.submit(clientHandler);
            }

        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            stop();
        }

    }

    public void stop() {
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            this.threadPool.shutdown();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
