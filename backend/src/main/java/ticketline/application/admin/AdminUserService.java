package ticketline.application.admin;

import ticketline.api.dto.admin.UserSearchResultDto;

import java.util.List;

/**
 * Service for administrative user management operations.
 */
public interface AdminUserService {
    /**
     * Searches for users using optional filters.
     *
     * @param emailLike case-insensitive partial match on email (optional)
     * @param role      exact role filter (optional)
     * @param status    status filter such as ACTIVE, INACTIVE, or LOCKED (optional)
     * @param showAll   when true, returns results even without filters
     * @return list of matching users
     */
    List<UserSearchResultDto> search(String emailLike, String role, String status, boolean showAll);

    /**
     * Locks a user account by id.
     *
     * @param id         user identifier
     * @param actorEmail email of the admin performing the action
     */
    void lockUser(Long id, String actorEmail);

    /**
     * Unlocks a user account by id.
     *
     * @param id         user identifier
     * @param actorEmail email of the admin performing the action
     */
    void unlockUser(Long id, String actorEmail);

    /**
     * Requests a password reset for a user by id.
     *
     * @param id         user identifier
     * @param actorEmail email of the admin performing the action
     */
    void requestPasswordReset(Long id, String actorEmail);
}
