package routing;

import common.HttpMethod;

import java.util.Map;

interface RouteNode {
    RouteMapping<?> findHandler(HttpMethod method, String[] pathSegments, int depth, Map<String, String> pathParams);
}
