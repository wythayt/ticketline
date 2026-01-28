package unittests.email;

import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import ticketline.application.email.EmailAttachment;
import ticketline.infrastructure.email.EmailServiceImpl;
import ticketline.infrastructure.email.MailProperties;
import ticketline.domain.repository.UserRepository;

import java.util.List;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class EmailServiceImplTest {

    private EmailServiceImpl emailService;

    @BeforeEach
    void setUp() {
        MailProperties props = new MailProperties();
        props.setUsername("test@mail.com");

        Session session = Session.getInstance(new Properties());

        emailService = new EmailServiceImpl(session, props, mock(UserRepository.class));
    }

    @Test
    void sendEmail_withoutAttachments_shouldSendMessage() {
        try (MockedStatic<Transport> transportMock = mockStatic(Transport.class)) {

            emailService.sendEmail(
                "to@mail.com",
                "Subject",
                "Body",
                List.of()
            );

            transportMock.verify(() ->
                Transport.send(any(MimeMessage.class))
            );
        }
    }

    @Test
    void sendEmail_withAttachment_shouldSendMessage() {
        EmailAttachment attachment = new EmailAttachment(
            "test.txt",
            "hello".getBytes(),
            "text/plain"
        );

        try (MockedStatic<Transport> transportMock = mockStatic(Transport.class)) {

            emailService.sendEmail(
                "to@mail.com",
                "Subject",
                "Body",
                List.of(attachment)
            );

            transportMock.verify(() ->
                Transport.send(any(MimeMessage.class))
            );
        }
    }

    @Test
    void sendEmail_whenTransportFails_shouldThrowException() {
        try (MockedStatic<Transport> transportMock = mockStatic(Transport.class)) {

            transportMock.when(() ->
                Transport.send(any(MimeMessage.class))
            ).thenThrow(new RuntimeException("SMTP error"));

            assertThrows(RuntimeException.class, () ->
                emailService.sendEmail(
                    "to@mail.com",
                    "Subject",
                    "Body",
                    List.of()
                )
            );
        }
    }
}
