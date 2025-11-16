package database;

public record RecentRequest(String timestamp,
                            String ip,
                            String method,
                            String path,
                            int status,
                            int duration
) {}