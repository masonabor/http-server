package routing;

import bind.Controller;
import bind.RequestMapping;
import common.HttpMethod;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.logging.Logger;

public class Router {
    private static final Logger logger = Logger.getGlobal();
    private final RouteComposite root = new RouteComposite();

    public void registerController(Class<?> controller) {

        Controller controllerAnnotation = controller.getAnnotation(Controller.class);

        if (controllerAnnotation == null) {
            logger.warning(String.format("Class %s must annotated with @Controller", controller.getName()));
            return;
        }

        logger.info("Class " + controller.getName() + " has been registered");

        String groupPrefix = controllerAnnotation.value();

        try {
            for (Method method : controller.getMethods()) {
                if (method.isAnnotationPresent(RequestMapping.class)) {
                    RequestMapping requestMapping = method.getAnnotation(RequestMapping.class);

                    String fullPath = groupPrefix + requestMapping.path();

                    addPathToTree(fullPath, requestMapping.method(), new RouteMapping<>(controller.getDeclaredConstructor().newInstance(), method));
                }
            }
        } catch (NoSuchMethodException | IllegalArgumentException | InstantiationException | IllegalAccessException |
                 InvocationTargetException e) {
            logger.warning("Class " + controller.getName() + " has been registered failed");
        }
    }

    private void addPathToTree(String fullPath, HttpMethod method, RouteMapping<?> routeMapping) {
        if (!fullPath.startsWith("/")) {
            throw new RuntimeException("fullPath must start with '/'");
        }

        String[] segments;
        if (fullPath.equals("/")) {
            segments = new String[]{""};
        } else {
            segments = fullPath.substring(1).split("/");
        }

        RouteComposite currentNode = root;

        for (int i = 0; i < segments.length; i++) {
            String segment = segments[i];

            if (segment.isEmpty()) {
                continue;
            }

            RouteNode childNode = currentNode.getRoute(segment);

            if (i == segments.length - 1) {
                RouteLeaf leaf;
                if (childNode == null) {
                    leaf = new RouteLeaf();
                    currentNode.addRoute(segment, leaf);
                } else {
                    leaf = (RouteLeaf) childNode;
                }
                leaf.addHandler(method, routeMapping);
            } else {
                RouteComposite composite;
                if (childNode == null) {
                    composite = new RouteComposite();
                    currentNode.addRoute(segment, composite);
                } else {
                    composite = (RouteComposite) childNode;
                }
                currentNode = composite;
            }
        }
    }

    public Object[] getRouteMapping(HttpMethod httpMethod, String path, Map<String, String> pathParams) {
        String[] segments;

        if (path.equals("/")) {
            segments = new String[]{""};
        } else {
            segments = path.substring(1)
                    .split("/");
        }

        RouteMapping<?> mapping = root.findHandler(httpMethod, segments, 0, pathParams);

        if (mapping == null) {
            return null;
        }

        return new Object[]{mapping.controllerInstance(), mapping.method()};
    }
}
