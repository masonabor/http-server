package common;

public enum ContentType {
    PLAIN("text/plain"),
    JSON("application/json"),
    XML("application/xml"),
    HTML("text/html"),
    JPEG("image/jpeg"),
    PNG("image/png"),
    SVG("image/svg+xml"),
    ICO("image/x-icon"),
    GIF("image/gif"),
    CSS("text/css"),
    JAVASCRIPT("application/javascript"),
    FORM_URLENCODED("application/x-www-form-urlencoded"),
    PDF("application/pdf"),
    OCTET_STREAM("application/octet-stream");

    private final String contentType;

    ContentType(String contentType) {
        this.contentType = contentType;
    }

    public String getContentType() {
        return this.contentType;
    }
}
