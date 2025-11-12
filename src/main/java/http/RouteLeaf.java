package http;

import common.HttpMethod;

import java.util.HashMap;
import java.util.Map;

public class RouteLeaf implements RouteNode {

    private final Map<HttpMethod, RouteMapping> routes = new HashMap<>();

    void addHandler(HttpMethod httpMethod, RouteMapping routeMapping) {
        this.routes.put(httpMethod, routeMapping);
    }

    @Override
    public RouteMapping findHandler(HttpMethod method, String[] pathSegments, int depth) {

        if (pathSegments.length == depth) {
            return routes.get(method);
        }
        return null;
    }

    @Override
    public String toString() {
        return "RouteLeaf{" +
                "routes=" + routes +
                '}';
    }
}
