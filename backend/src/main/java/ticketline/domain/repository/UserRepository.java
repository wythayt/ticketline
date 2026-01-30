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

/*
 * Repository interface for managing User entities.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Finds a user by their email address, ignoring case.
     *
     * @param email the email address to search for
     * @return an Optional containing the found User, or empty if not found
     */
    Optional<User> findByEmailIgnoreCase(String email);

    /**
     * Checks if a user exists with the given email address, ignoring case.
     *
     * @param email the email address to check
     * @return true if a user exists with the given email, false otherwise
     */
    boolean existsByEmailIgnoreCase(String email);

    /**
     * Finds a user by their unique identifier.
     *
     * @param userId the unique identifier of the user
     * @return the User entity with the given ID
     */
    User findById(long userId);

    /**
     * Bumps the token version for a user identified by their email.
     *
     * @param email the email of the user
     * @return the number of rows affected
     */
    @Modifying
    @Query("update User u set u.tokenVersion = u.tokenVersion + 1 where lower(u.email) = lower(:email)")
    int bumpTokenVersion(@Param("email") String email);

    /**
     * Increments the failed login attempts for a user identified by their email.
     *
     * @param email the email of the user
     * @return the number of rows affected
     */
    @Modifying
    @Query("update User u set u.failedAttempts = u.failedAttempts + 1 where lower(u.email) = lower(:email)")
    int incrementFailedAttempts(@Param("email") String email);

    /**
     * Resets the failed login attempts and updates the last login timestamp for a user identified by their email.
     *
     * @param email the email of the user
     * @param now   the current timestamp to set as last login time
     * @return the number of rows affected
     */
    @Modifying
    @Query("update User u set u.failedAttempts = 0, u.lastLoginAt = :now where lower(u.email) = lower(:email)")
    int resetAttemptsAndTouchLastLogin(@Param("email") String email, @Param("now") java.time.OffsetDateTime now);

    /**
     * Locks the user account identified by their email.
     *
     * @param email the email of the user
     * @return the number of rows affected
     */
    @Modifying
    @Query("update User u set u.locked = true where lower(u.email) = lower(:email)")
    int lockUser(@Param("email") String email);

    /**
     * Finds a user by their email address.
     *
     * @param mail the email address to search for
     * @return the User entity with the given email
     */
    User findByEmail(String mail);

    /**
     * Searches for admin users based on email and role criteria.
     *
     * @param emailLike the email substring to search for (case insensitive)
     * @param role      the role to filter by (case insensitive)
     * @return a list of User entities matching the search criteria
     */
    @Query("""
        select u from User u
        where u.deleted = false
          and (:emailLike is null or :emailLike = '' or lower(u.email) like lower(concat('%', :emailLike, '%')))
          and (:role is null or :role = '' or lower(u.role) = lower(:role))
        """)
    java.util.List<User> searchAdminUsers(@Param("emailLike") String emailLike, @Param("role") String role);

    /**
     * Finds users by their role, ignoring case.
     *
     * @param role the role to search for
     * @return a list of User entities with the specified role
     */
    java.util.List<User> findByRoleIgnoreCase(String role);
}
