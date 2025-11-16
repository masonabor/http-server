package http;

import java.lang.reflect.Method;

record RouteMapping(
        Class<?> controllerInstance,
        Method method
) {

    @Override
    public String toString() {
        return "\nRouteMapping{\n" +
                "\tcontrollerInstance=" + controllerInstance +
                "\n\tmethod=" + method +
                "\n}";
    }
}
