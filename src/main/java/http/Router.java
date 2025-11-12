package http;

import bind.Controller;
import bind.RequestMapping;
import common.HttpMethod;

import java.lang.reflect.Method;
import java.util.logging.Logger;

public class Router {
    private static Logger logger = Logger.getGlobal();
    private RouteComposite root = new RouteComposite();

    public void registerController(Class<?> controller) {

        Controller controllerAnnotation = controller.getAnnotation(Controller.class);

        if (controllerAnnotation == null) {
            System.out.println(controller.getName() + " is not annotated with @Controller");
            return;
        }

        logger.info("Class " + controller.getName() + " has been registered");

        String groupPrefix = controllerAnnotation.value();

        for (Method method : controller.getMethods()) {
            if (method.isAnnotationPresent(RequestMapping.class)) {
                RequestMapping requestMapping = method.getAnnotation(RequestMapping.class);
                String fullPath = groupPrefix + requestMapping.path();
                addPathToTree(fullPath, requestMapping.method(), new RouteMapping(controller, method));
            }
        }
    }

    private void addPathToTree(String fullPath, HttpMethod method, RouteMapping routeMapping) {
        if (!fullPath.startsWith("/")) {
            throw new RuntimeException("fullPath must start with '/'");
        }

        String[] segments = fullPath.split("/");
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
                currentNode =  composite;
            }
        }
    }

    public RouteMapping getRouteMapping(HttpMethod httpMethod, String path) {
        logger.info(root.toString());
        String[] segments = path.substring(1)
                .split("/");
        System.out.println("path:" + path);
        logger.info("path segments:" + segments[0] + ":" + segments[1]);
        return root.findHandler(httpMethod, segments, 0);
    }
}
