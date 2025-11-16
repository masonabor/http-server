package routing;

import java.lang.reflect.Method;

record RouteMapping<T>(
        T controllerInstance,
        Method method
) {}
