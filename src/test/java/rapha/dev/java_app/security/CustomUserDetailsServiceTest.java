package rapha.dev.java_app.security;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import rapha.dev.java_app.domain.enums.UserStatus;
import rapha.dev.java_app.domain.repository.UserRepository;
import rapha.dev.java_app.support.TestFixtures;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService userDetailsService;

    @Test
    void loadUserByUsername_success() {
        when(userRepository.findByEmail("admin@test.wasac.rw"))
                .thenReturn(Optional.of(TestFixtures.adminUser()));

        UserDetails details = userDetailsService.loadUserByUsername("admin@test.wasac.rw");

        assertThat(details.getUsername()).isEqualTo("admin@test.wasac.rw");
        assertThat(details.getAuthorities()).extracting("authority").contains("ROLE_ADMIN");
    }

    @Test
    void loadUserByUsername_notFound() {
        when(userRepository.findByEmail("missing@test.wasac.rw")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userDetailsService.loadUserByUsername("missing@test.wasac.rw"))
                .isInstanceOf(UsernameNotFoundException.class);
    }

    @Test
    void loadUserByUsername_inactive() {
        var user = TestFixtures.adminUser();
        user.setStatus(UserStatus.INACTIVE);
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> userDetailsService.loadUserByUsername(user.getEmail()))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessage("Invalid credentials");
    }
}
