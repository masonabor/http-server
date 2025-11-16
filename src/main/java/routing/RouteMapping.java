package routing;

import java.lang.reflect.Method;

record RouteMapping<T>(
        T controllerInstance,
        Method method
) {

    @Override
    public String toString() {
        return "Handler[" +
                controllerInstance.getClass().getSimpleName() +
                "." + method.getName() + "()" +
                ']';
    }
}
