package http;

import common.HttpMethod;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

class RouteComposite implements RouteNode {

    private static final Logger logger = Logger.getGlobal();

    private final Map<String, RouteNode> routes = new HashMap<>();
    private String placeholderName = null;
    private RouteNode placeholderNode = null;

    void addRoute(String segment, RouteNode route) {
        if (segment.startsWith("{") &&  segment.endsWith("}")) {
            this.placeholderName = segment.substring(1, segment.length() - 1);
            this.placeholderNode = route;
        } else {
            this.routes.put(segment, route);
        }
        this.routes.put(segment, route);
    }

    RouteNode getRoute(String segment) {
        return this.routes.get(segment);
    }

    @Override
    public RouteMapping findHandler(HttpMethod method, String[] pathSegments, int depth, Map<String, String> pathParams) {

        if (pathSegments.length == depth) {
            return null;
        }

        String nextSegment = pathSegments[depth];
        logger.info("Path segment:" + nextSegment);
        
        RouteNode route = routes.get(nextSegment);

        if (route != null) {
            return route.findHandler(method, pathSegments, depth + 1, pathParams);
        }

        if (this.placeholderName != null) {
            logger.info("Placeholder Name:" + this.placeholderName);
            pathParams.put(this.placeholderName, nextSegment);
            return this.placeholderNode.findHandler(method, pathSegments, depth + 1, pathParams);
        }

        return null;
    }

    @Override
    public String toString() {
        return "RouteComposite{" +
                "\troutes=\n" + routes +
                "\n}";
    }
}
