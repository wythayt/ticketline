package ticketline.application.auth.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ticketline.application.auth.login.LoginClient;
import ticketline.application.email.EmailService;
import ticketline.infrastructure.config.properties.LoginThrottleProperties;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LoginThrottleServiceImpl implements LoginThrottleService {
    private static final Logger LOG = LoggerFactory.getLogger(LoginThrottleServiceImpl.class);

    private final LoginThrottleProperties props;
    private final EmailService emailService;
    private final Map<String, AttemptState> stateByKey = new ConcurrentHashMap<>();

    public LoginThrottleServiceImpl(LoginThrottleProperties props,
                                    EmailService emailService) {
        this.props = props;
        this.emailService = emailService;
    }

    @Override
    public boolean isBlocked(LoginClient client) {
        if (!props.isEnabled()) return false;
        String key = keyFor(client);
        AttemptState state = stateByKey.get(key);
        if (state == null || state.blockedUntil == null) return false;
        if (OffsetDateTime.now().isAfter(state.blockedUntil)) {
            stateByKey.remove(key);
            return false;
        }
        return true;
    }

    @Override
    public boolean onFailure(LoginClient client, String maskedEmail) {
        if (!props.isEnabled() || client == null) return false;
        String key = keyFor(client);
        OffsetDateTime now = OffsetDateTime.now();

        AttemptState state = stateByKey.computeIfAbsent(key, k -> new AttemptState());

        if (state.blockedUntil != null && now.isBefore(state.blockedUntil)) {
            return true;
        }

        if (state.windowStart == null || now.isAfter(state.windowStart.plusSeconds(props.getWindowSeconds()))) {
            state.windowStart = now;
            state.failures = 0;
            state.alerted = false;
        }

        state.failures += 1;

        if (state.failures >= props.getMaxAttempts()) {
            state.blockedUntil = now.plusSeconds(props.getBlockSeconds());
            LOG.warn("Login throttled key={} email={} ip={} device={}",
                key, maskedEmail, safe(client.ip()), summarizeDevice(client.device()));
            if (!state.alerted) {
                maybeAlertAdmins(maskedEmail, client, state.blockedUntil);
                state.alerted = true;
            }
            return true;
        }
        return false;
    }

    @Override
    public void onSuccess(LoginClient client) {
        if (!props.isEnabled() || client == null) return;
        stateByKey.remove(keyFor(client));
    }

    private void maybeAlertAdmins(String maskedEmail, LoginClient client, OffsetDateTime blockedUntil) {
        if (!props.isAlertEnabled()) return;
        String subject = "Security alert: login throttled";
        String body = """
            Login throttling triggered.

            Email: %s
            IP: %s
            Device: %s
            Blocked until: %s
            """.formatted(
            maskedEmail,
            safe(client.ip()),
            summarizeDevice(client.device()),
            blockedUntil
        );
        emailService.sendAdminSecurityAlert(subject, body, props.getAlertRecipients());
    }

    private String keyFor(LoginClient client) {
        String ip = client == null ? "unknown" : safe(client.ip());
        String device = client == null ? "" : safe(client.device());
        return ip + "|" + sha256(device);
    }

    private String summarizeDevice(String device) {
        if (device == null || device.isBlank()) return "unknown";
        return device.length() > 120 ? device.substring(0, 117) + "..." : device;
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }

    private String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] out = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(out);
        } catch (Exception ex) {
            return "na";
        }
    }

    private static class AttemptState {
        int failures;
        OffsetDateTime windowStart;
        OffsetDateTime blockedUntil;
        boolean alerted;
    }
}
