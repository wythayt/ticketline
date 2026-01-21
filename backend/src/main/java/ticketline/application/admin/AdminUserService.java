package ticketline.application.admin;

import ticketline.api.dto.admin.UserSearchResultDto;

import java.util.List;

public interface AdminUserService {
    List<UserSearchResultDto> search(String emailLike, String role, String status, boolean showAll);

    void lockUser(Long id, String actorEmail);

    void unlockUser(Long id, String actorEmail);

    void requestPasswordReset(Long id, String actorEmail);
}
