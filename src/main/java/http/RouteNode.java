package http;

import common.HttpMethod;

public interface RouteNode {
    RouteMapping findHandler(HttpMethod method, String[] pathSegments, int depth);
}
