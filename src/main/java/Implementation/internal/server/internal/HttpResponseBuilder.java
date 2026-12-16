package implementation.internal.server.internal;

import java.nio.charset.StandardCharsets;

public class HttpResponseBuilder {

    public static String buildSuccessResponse(String content) {
        String type = "application/json";

        if (content.equals("OK")) {
            type = "text/plain";
        }

        int length = content.getBytes(StandardCharsets.UTF_8).length;

        return "HTTP/1.1 200 OK\r\n"
                + "Access-Control-Allow-Origin: *\r\n"
                + "Cache-Control: no-store\r\n"
                + "Content-Type: " + type + "\r\n"
                + "Content-Length: " + length + "\r\n\r\n"
                + content;
    }

    public static String buildOptionsResponse() {
        return "HTTP/1.1 204 No Content\r\n"
                + "Access-Control-Allow-Origin: *\r\n"
                + "Access-Control-Allow-Methods: GET, POST, OPTIONS\r\n"
                + "Access-Control-Allow-Headers: Content-Type, x-session-id\r\n\r\n";
    }

    public static String buildBadRequestErrorResponse(String message) {
        int length = message.getBytes(StandardCharsets.UTF_8).length;

        return "HTTP/1.1 400 Bad Request\r\n"
                + "Access-Control-Allow-Origin: *\r\n"
                + "Access-Control-Allow-Headers: x-session-id\r\n"
                + "Content-Length: " + length + "\r\n"
                + "Content-Type: text/plain; charset=utf-8\r\n\r\n"
                + message;
    }

    public static String buildNotFoundErrorResponse(String message) {
        int length = message.getBytes(StandardCharsets.UTF_8).length;

        return "HTTP/1.1 404 Not Found\r\n"
                + "Access-Control-Allow-Origin: *\r\n"
                + "Access-Control-Allow-Headers: x-session-id\r\n"
                + "Content-Length: " + length + "\r\n"
                + "Content-Type: text/plain; charset=utf-8\r\n\r\n"
                + message;
    }
}