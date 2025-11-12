package http;

import java.lang.reflect.Method;

record RouteMapping(
        Class<?> controllerInstance,
        Method method
) {

    @Override
    public String toString() {
        return "RouteMapping{" +
                "controllerInstance=" + controllerInstance +
                ", method=" + method +
                '}';
    }
}
