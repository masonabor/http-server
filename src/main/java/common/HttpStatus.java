package common;

public enum HttpStatus {
    OK(200, Series.SUCCESSFUL, "OK"),
    CREATED(201, Series.SUCCESSFUL, "Created"),
    NOT_FOUND(404, Series.CLIENT_ERROR, "Not found");

    private final int code;
    private final Series series;
    private final String message;

    HttpStatus(int code, Series series, String message) {
        this.code = code;
        this.series = series;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public Series getSeries() {
        return series;
    }

    public String getMessage() {
        return message;
    }

    public enum Series {
        INFORMATIONAL(1),
        SUCCESSFUL(2),
        REDIRECTION(3),
        CLIENT_ERROR(4),
        SERVER_ERROR(5);

        private final int value;

        Series(int value) {
            this.value = value;
        }

        public int getValue() {
            return value;
        }
    }
}
