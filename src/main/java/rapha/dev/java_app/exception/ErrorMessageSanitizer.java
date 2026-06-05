package rapha.dev.java_app.exception;

import java.util.regex.Pattern;

/**
 * Strips sensitive or implementation-specific details before errors are returned to clients.
 */
public final class ErrorMessageSanitizer {

    private static final Pattern JDBC_URL = Pattern.compile("jdbc:[^\\s]+", Pattern.CASE_INSENSITIVE);
    private static final Pattern HOSTNAME = Pattern.compile(
            "\\b(?:localhost|127\\.0\\.0\\.\\d+|0\\.0\\.0\\.0|\\d{1,3}(?:\\.\\d{1,3}){3}|[a-z0-9.-]+\\.(?:internal|local|corp|lan))\\b",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern SECRET_VALUE = Pattern.compile(
            "(password|secret|token|api[_-]?key|authorization)\\s*[=:]\\s*\\S+",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern STACK_TRACE_LINE = Pattern.compile("\\bat\\s+[\\w.$]+\\(", Pattern.CASE_INSENSITIVE);
    private static final Pattern SQL_LEAKAGE = Pattern.compile(
            "(?:SQL(?:State|Exception)?|org\\.postgresql|org\\.hibernate|PSQLException|constraint|relation|column|duplicate key|syntax error|prepared statement)",
            Pattern.CASE_INSENSITIVE
    );

    private ErrorMessageSanitizer() {
    }

    public static String forClient(String message) {
        if (message == null || message.isBlank()) {
            return SafeErrorMessages.BAD_REQUEST;
        }

        String sanitized = message.strip();
        sanitized = JDBC_URL.matcher(sanitized).replaceAll("[database]");
        sanitized = SECRET_VALUE.matcher(sanitized).replaceAll("$1=[redacted]");
        sanitized = HOSTNAME.matcher(sanitized).replaceAll("[host]");
        sanitized = STACK_TRACE_LINE.matcher(sanitized).replaceAll("");

        if (SQL_LEAKAGE.matcher(sanitized).find()) {
            return SafeErrorMessages.BAD_REQUEST;
        }

        if (sanitized.length() > 250) {
            sanitized = sanitized.substring(0, 250);
        }

        return sanitized.isBlank() ? SafeErrorMessages.BAD_REQUEST : sanitized;
    }

    public static boolean isSafeBusinessMessage(String message) {
        if (message == null || message.isBlank()) {
            return false;
        }
        return !SQL_LEAKAGE.matcher(message).find()
                && !JDBC_URL.matcher(message).find()
                && !STACK_TRACE_LINE.matcher(message).find()
                && !SECRET_VALUE.matcher(message).find()
                && !HOSTNAME.matcher(message).find();
    }
}
