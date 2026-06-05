package rapha.dev.java_app.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rapha.dev.java_app.domain.entity.UserOtp;
import rapha.dev.java_app.domain.enums.OtpPurpose;

import java.time.Instant;
import java.util.List;

public interface UserOtpRepository extends JpaRepository<UserOtp, Long> {

    @Query("""
            SELECT o FROM UserOtp o
            WHERE o.user.id = :userId
              AND o.purpose = :purpose
              AND o.used = false
              AND o.expiresAt > :now
            ORDER BY o.createdAt DESC
            """)
    List<UserOtp> findActiveByUserIdAndPurpose(
            @Param("userId") Long userId,
            @Param("purpose") OtpPurpose purpose,
            @Param("now") Instant now
    );

    @Modifying
    @Query("""
            UPDATE UserOtp o SET o.used = true
            WHERE o.user.id = :userId AND o.purpose = :purpose AND o.used = false
            """)
    void invalidateAllByUserIdAndPurpose(@Param("userId") Long userId, @Param("purpose") OtpPurpose purpose);
}
