package rapha.dev.java_app.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ErrorMessageSanitizerTest {

    @Test
    void forClient_stripsJdbcUrl() {
        String result = ErrorMessageSanitizer.forClient("Connection to jdbc:postgresql://localhost:5432/billing failed");

        assertThat(result).doesNotContain("jdbc:");
        assertThat(result).doesNotContain("localhost");
    }

    @Test
    void forClient_stripsSqlDetails() {
        String result = ErrorMessageSanitizer.forClient("ERROR: duplicate key value violates unique constraint \"users_email_key\"");

        assertThat(result).isEqualTo(SafeErrorMessages.BAD_REQUEST);
    }

    @Test
    void forClient_redactsSecrets() {
        String result = ErrorMessageSanitizer.forClient("Invalid token=abc123-secret-value");

        assertThat(result).contains("[redacted]");
        assertThat(result).doesNotContain("abc123-secret-value");
    }

    @Test
    void isSafeBusinessMessage_rejectsUnsafeContent() {
        assertThat(ErrorMessageSanitizer.isSafeBusinessMessage("Bill already exists for this reading")).isTrue();
        assertThat(ErrorMessageSanitizer.isSafeBusinessMessage("org.postgresql.util.PSQLException")).isFalse();
    }
}
