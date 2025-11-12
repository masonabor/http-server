package http;

import common.HttpMethod;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

class RouteComposite implements RouteNode {

    private static final Logger logger = Logger.getGlobal();

    private final Map<String, RouteNode> routes = new HashMap<>();

    void addRoute(String segments, RouteNode route) {
        this.routes.put(segments, route);
    }

    RouteNode getRoute(String segment) {
        return this.routes.get(segment);
    }

    @Override
    public RouteMapping findHandler(HttpMethod method, String[] pathSegments, int depth) {

        if (pathSegments.length == depth) {
            return null;
        }

        String nextSegment = pathSegments[depth];
        logger.info("Path segment:" + nextSegment);
        
        RouteNode route = routes.get(nextSegment);

        if (route != null) {
            return route.findHandler(method, pathSegments, depth + 1);
        }

        return null;
    }

    @Override
    public String toString() {
        return "RouteComposite{" +
                "routes=" + routes +
                '}';
    }
}
