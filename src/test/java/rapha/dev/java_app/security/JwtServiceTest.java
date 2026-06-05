package rapha.dev.java_app.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import rapha.dev.java_app.config.JwtProperties;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private JwtService jwtService;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        JwtProperties properties = new JwtProperties();
        properties.setSecret("test-jwt-secret-key-for-unit-tests-minimum-256-bits-long");
        properties.setExpirationMs(3_600_000);
        properties.setRefreshExpirationMs(604_800_000);
        jwtService = new JwtService(properties);

        userDetails = User.builder()
                .username("user@test.wasac.rw")
                .password("secret")
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .build();
    }

    @Test
    void generateAndValidateAccessToken() {
        String token = jwtService.generateAccessToken(userDetails);

        assertThat(jwtService.extractUsername(token)).isEqualTo("user@test.wasac.rw");
        assertThat(jwtService.extractTokenType(token)).isEqualTo(JwtService.TOKEN_TYPE_ACCESS);
        assertThat(jwtService.isAccessTokenValid(token, userDetails)).isTrue();
        assertThat(jwtService.isRefreshTokenValid(token)).isFalse();
    }

    @Test
    void generateAndValidateRefreshToken() {
        String token = jwtService.generateRefreshToken(userDetails);

        assertThat(jwtService.extractUsername(token)).isEqualTo("user@test.wasac.rw");
        assertThat(jwtService.extractTokenType(token)).isEqualTo(JwtService.TOKEN_TYPE_REFRESH);
        assertThat(jwtService.isRefreshTokenValid(token)).isTrue();
        assertThat(jwtService.isAccessTokenValid(token, userDetails)).isFalse();
    }

    @Test
    void accessTokenInvalidForDifferentUser() {
        String token = jwtService.generateAccessToken(userDetails);
        UserDetails otherUser = User.builder()
                .username("other@test.wasac.rw")
                .password("secret")
                .authorities(userDetails.getAuthorities())
                .build();

        assertThat(jwtService.isAccessTokenValid(token, otherUser)).isFalse();
    }
}
