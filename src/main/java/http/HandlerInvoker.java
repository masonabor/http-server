package http;

import http.request.HttpRequest;

import java.lang.reflect.Method;
import java.util.logging.Logger;

public class HandlerInvoker {
    private static Logger logger = Logger.getGlobal();

    HttpResponse invoke(HttpRequest request, RouteMapping mapping) throws Exception{
        Object controller = mapping.controllerInstance();
        Method method = mapping.method();

        Object result = method.invoke(controller);

        logger.info("Method " + method.getName() + " has been invoked");

        if (result instanceof HttpResponse) {
            return (HttpResponse) result;
        } else {
            throw new RuntimeException("Method " + method.getName() + " not return HttpResponse");
        }
    }
}
