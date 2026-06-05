package rapha.dev.java_app.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rapha.dev.java_app.domain.entity.Role;
import rapha.dev.java_app.domain.enums.RoleName;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(RoleName name);
}
