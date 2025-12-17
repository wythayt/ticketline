package ticketline.infrastructure.email;

import jakarta.mail.Session;
import jakarta.mail.PasswordAuthentication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Properties;

/**
 * Email configuration for SMTP.
 *
 * Creates a reusable Jakarta Mail Session based on application properties.
 * The session is used by EmailService to send emails with or without attachments.
 */
@Configuration
public class EmailConfig {

    @Bean
    public Session mailSession(MailProperties props) {
        Properties p = new Properties();
        // In test profile or when mail properties are not configured, fall back to
        // a no-op Session so that the application context can start without NPEs.
        if (props.getHost() == null || props.getUsername() == null) {
            return Session.getInstance(p);
        }

        p.put("mail.smtp.auth", "true");
        p.put("mail.smtp.starttls.enable", String.valueOf(props.isTls()));
        p.put("mail.smtp.host", props.getHost());
        p.put("mail.smtp.port", String.valueOf(props.getPort()));

        return Session.getInstance(p, new jakarta.mail.Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(props.getUsername(), props.getPassword());
            }
        });
    }
}
