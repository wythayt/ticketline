package ticketline.domain.repository;
import ticketline.domain.model.ApplicationUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Repository;

//TODO: replace this class with a correct ApplicationUser JPARepository implementation
@Repository
public class UserRepositoryTemplate {

    private final ApplicationUser user;
    private final ApplicationUser admin;

    @Autowired
    public UserRepositoryTemplate(PasswordEncoder passwordEncoder) {
        user = new ApplicationUser("user@email.com", passwordEncoder.encode("password"), false);
        admin = new ApplicationUser("admin@email.com", passwordEncoder.encode("password"), true);
    }

    public ApplicationUser findUserByEmail(String email) {
        if (email.equals(user.getEmail())) {
            return user;
        }
        if (email.equals(admin.getEmail())) {
            return admin;
        }
        return null; // In this case null is returned to fake Repository behavior
    }


}
