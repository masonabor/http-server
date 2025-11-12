package common;

public enum HttpMethod {
    GET("GET"),
    POST("POST"),
    PUT("PUT"),
    DELETE("DELETE");

    private final String type;

    HttpMethod(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }
}
