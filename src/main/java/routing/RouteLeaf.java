package routing;

import common.HttpMethod;

import java.util.HashMap;
import java.util.Map;

class RouteLeaf implements RouteNode {

    private final Map<HttpMethod, RouteMapping<?>> routes = new HashMap<>();

    void addHandler(HttpMethod httpMethod, RouteMapping<?> routeMapping) {
        this.routes.put(httpMethod, routeMapping);
    }

    @Override
    public RouteMapping<?> findHandler(HttpMethod method, String[] pathSegments, int depth, Map<String, String> pathParams) {

        if (pathSegments.length == depth) {
            return routes.get(method);
        }
        return null;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("RouteLeaf[");

        if (routes.isEmpty()) {
            sb.append(" (empty) ");
        } else {
            for (Map.Entry<HttpMethod, RouteMapping<?>> entry : routes.entrySet()) {
                sb.append("\n\t\t")
                        .append(entry.getKey())
                        .append(" -> ")
                        .append(entry.getValue().toString());
            }
            sb.append("\n\t");
        }
        sb.append("]");
        return sb.toString();
    }
}
