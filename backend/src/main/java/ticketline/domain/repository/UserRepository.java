package ticketline.domain.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ticketline.api.dto.unlock.UnlockRequestStatus;
import ticketline.domain.model.UnlockRequest;
import ticketline.domain.model.User;
import java.util.List;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    User findById(long userId);

    @Modifying
    @Query("update User u set u.tokenVersion = u.tokenVersion + 1 where lower(u.email) = lower(:email)")
    int bumpTokenVersion(@Param("email") String email);

    @Modifying
    @Query("update User u set u.failedAttempts = u.failedAttempts + 1 where lower(u.email) = lower(:email)")
    int incrementFailedAttempts(@Param("email") String email);

    @Modifying
    @Query("update User u set u.failedAttempts = 0, u.lastLoginAt = :now where lower(u.email) = lower(:email)")
    int resetAttemptsAndTouchLastLogin(@Param("email") String email, @Param("now") java.time.OffsetDateTime now);

    @Modifying
    @Query("update User u set u.locked = true where lower(u.email) = lower(:email)")
    int lockUser(@Param("email") String email);

    User findByEmail(String mail);

    @Query("""
        select u from User u
        where u.deleted = false
          and (:emailLike is null or :emailLike = '' or lower(u.email) like lower(concat('%', :emailLike, '%')))
          and (:role is null or :role = '' or lower(u.role) = lower(:role))
        """)
    java.util.List<User> searchAdminUsers(@Param("emailLike") String emailLike, @Param("role") String role);

    java.util.List<User> findByRoleIgnoreCase(String role);
}
