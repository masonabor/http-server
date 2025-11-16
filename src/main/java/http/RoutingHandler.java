package http;

import http.request.HttpRequest;
import http.response.HttpResponse;
import routing.Router;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;

public class RoutingHandler extends BaseHandler {

    private final Router router;
    private final HandlerInvoker handlerInvoker;

    public RoutingHandler(Router router, HandlerInvoker handlerInvoker) {
        this.router = router;
        this.handlerInvoker = handlerInvoker;
    }

    @Override
    public void handleRequest(HttpRequest request, HttpResponse response, Socket socket) throws IOException {

        Map<String, String> pathParams = new HashMap<>();

        Object[] mapping = router.getRouteMapping(request.getMethod(), request.getPath(),  pathParams);

        if (mapping != null) {
            Object controller = mapping[0];
            Method method = (Method) mapping[1];

            request.setPathParams(pathParams);
            try {
                response = handlerInvoker.invoke(request, controller, method);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            response = HttpResponse.notFound("", null);
        }

        passToNext(request, response, socket);
    }
}
