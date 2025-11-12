package http;

import bind.PathParam;
import bind.RequestBody;
import bind.RequestParam;
import http.request.HttpRequest;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.logging.Logger;

public class HandlerInvoker {
    private static final Logger logger = Logger.getGlobal();

    HttpResponse invoke(HttpRequest request, RouteMapping mapping) throws Exception{
        Class<?> controller = mapping.controllerInstance();
        System.out.println(controller.getName());
        Method method = mapping.method();

        Object parameters = prepareParameters(request, method);

        Object result = method.invoke(controller.getDeclaredConstructor().newInstance(), parameters);

        logger.info("Method " + method.getName() + " has been invoked");

        if (result instanceof HttpResponse) {
            return (HttpResponse) result;
        } else {
            throw new RuntimeException("Method " + method.getName() + " not return HttpResponse");
        }
    }

    private Object[] prepareParameters(HttpRequest request, Method method) {
        Parameter[] parameters = method.getParameters();
        Object[] parameterValues = new Object[parameters.length];

        for (int i =0; i < parameters.length; i++) {
            Parameter parameter = parameters[i];

            if (parameter.isAnnotationPresent(PathParam.class)) {
                PathParam pathParam = parameter.getAnnotation(PathParam.class);
                parameterValues[i] = request.getPathParams().get(pathParam.value());
            } else if (parameter.isAnnotationPresent(RequestParam.class)) {
                RequestParam requestParam = parameter.getAnnotation(RequestParam.class);
                parameterValues[i] = request.getQueryParams().get(requestParam.value());
            } else if (parameter.isAnnotationPresent(RequestBody.class)) {
                parameterValues[i] = request.getBody();
            } else if (parameter.getType().isAssignableFrom(HttpRequest.class)) {
                parameterValues[i] = request;
            } else {
                parameterValues[i] = null;
            }
        }

        return parameterValues;
    }
}
