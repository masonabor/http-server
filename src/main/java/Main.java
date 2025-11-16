import http.HttpServer;

public class Main {
    public static void main(String[] args) {
        HttpServer server = new HttpServer(8082);
        server.registerController(UserController.class);
        server.registerController(DefController.class);
        server.start();
    }
}
