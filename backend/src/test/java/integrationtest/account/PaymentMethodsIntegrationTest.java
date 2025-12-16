package integrationtest.account;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.stripe.model.Customer;
import com.stripe.model.SetupIntent;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import ticketline.BackendApplication;
import ticketline.domain.model.BillingAddress;
import ticketline.domain.model.PaymentMethod;
import ticketline.domain.model.User;
import ticketline.domain.repository.PaymentMethodRepository;
import ticketline.domain.repository.UserRepository;
import ticketline.infrastructure.stripe.StripeService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;

@SpringBootTest(classes = BackendApplication.class)
@AutoConfigureMockMvc
@Transactional
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.hibernate.ddl-auto=create-drop",

    "security.jwt.secret=a-very-very-very-very-long-64byte-secret-for-tests-xxxxxxxxxxxxxxxxxxxxxxxxxxxx",
    "security.jwt.issuer=ticketline",
    "security.jwt.audience=test",
    "security.jwt.expiration-time=900000",

    // fake stripe key for context startup
    "stripe.secret-key=sk_test_dummy"
})
public class PaymentMethodsIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper om;

    @Autowired
    UserRepository users;

    @Autowired
    PaymentMethodRepository paymentMethods;

    @MockBean
    StripeService stripeService;

    private String userToken;
    private User user;

    @BeforeEach
    void setup() {
        paymentMethods.deleteAll();
        users.deleteAll();

        var hash = BCrypt.hashpw(
            "CorrectPass1!",
            BCrypt.gensalt()
        );

        user = new User();
        user.setEmail("john@example.com");
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setRole("CUSTOMER");
        user.setPasswordHash(hash);
        users.save(user);

        this.userToken = buildJwt("john@example.com", List.of("CUSTOMER"));
    }

    private String buildJwt(String email, List<String> roles) {
        byte[] keyBytes =
            "a-very-very-very-very-long-64byte-secret-for-tests-xxxxxxxxxxxxxxxxxxxxxxxxxxxx"
                .getBytes(StandardCharsets.UTF_8);

        SecretKey key = Keys.hmacShaKeyFor(keyBytes);

        return "Bearer " + Jwts.builder()
            .issuer("ticketline")
            .audience().add("test").and()
            .subject(email)
            .claim("rol", roles)
            .expiration(Date.from(Instant.now().plusSeconds(600)))
            .signWith(key, Jwts.SIG.HS512)
            .compact();
    }

    @Test
    @DisplayName("POST /api/account/payments/setup-intent returns clientSecret")
    void createSetupIntent_success() throws Exception {
        Customer customer = new Customer();
        customer.setId("cus_test_123");
        when(stripeService.createCustomer(anyString(),
            anyString(),
            anyString()))
            .thenReturn(customer);

        SetupIntent intent = new SetupIntent();
        intent.setClientSecret("seti_test_secret");

        when(stripeService.createSetupIntent("cus_test_123"))
            .thenReturn(intent);

        mvc.perform(post("/api/account/payments/setup-intent")
                .header("Authorization", userToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.clientSecret").value("seti_test_secret"));
    }

    @Nested
    class AddPaymentMethod {

        @Test
        @DisplayName("POST /api/account/payments adds new payment method")
        void addPaymentMethod_success() throws Exception {
            var customer = new com.stripe.model.Customer();
            customer.setId("cus_test_123");

            when(stripeService.createCustomer(
                anyString(),
                anyString(),
                anyString()
            )).thenReturn(customer);
            // mock Stripe attach
            var stripePm = new com.stripe.model.PaymentMethod();
            stripePm.setId("pm_test_123");

            var card = new com.stripe.model.PaymentMethod.Card();
            card.setBrand("visa");
            card.setLast4("4242");
            card.setExpMonth(12L);
            card.setExpYear(2026L);
            stripePm.setCard(card);

            when(stripeService.attachPaymentMethodToCustomer(
                eq("pm_test_123"),
                any()
            )).thenReturn(stripePm);

            var dto = Map.of(
                "paymentRef", "pm_test_123",
                "billingAddress", Map.of(
                    "line1", "Main Street 12",
                    "city", "Vienna",
                    "postalCode", "1010",
                    "country", "AT"
                )
            );

            mvc.perform(post("/api/account/payments")
                    .header("Authorization", userToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.brand").value("visa"))
                .andExpect(jsonPath("$.last4").value("4242"));

            assertThat(paymentMethods.findAll())
                .hasSize(1);
        }

        @Test
        @DisplayName("POST /api/account/payments fails on duplicate paymentRef")
        void addPaymentMethod_duplicate() throws Exception {
            var address = new BillingAddress();
            address.setLine1("Main Street 1");
            address.setCity("Vienna");
            address.setPostalCode("1010");
            address.setCountry("AT");
            var pm = new PaymentMethod();
            pm.setUser(user);
            pm.setPaymentRef("pm_test_123");
            pm.setBrand("visa");
            pm.setLast4("4242");
            pm.setExpMonth(12);
            pm.setExpYear(2026);
            pm.setCreatedAt(OffsetDateTime.now());
            pm.setUpdatedAt(OffsetDateTime.now());
            pm.setBillingAddress(address);
            paymentMethods.save(pm);
            var customer = new com.stripe.model.Customer();
            customer.setId("cus_test_123");

            when(stripeService.createCustomer(
                anyString(),
                anyString(),
                anyString()
            )).thenReturn(customer);

            var dto = Map.of(
                "paymentRef", "pm_test_123",
                "billingAddress", Map.of(
                    "line1", "Main",
                    "city", "Vienna",
                    "postalCode", "1010",
                    "country", "AT"
                )
            );

            mvc.perform(post("/api/account/payments")
                    .header("Authorization", userToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsString(dto)))
                .andExpect(status().isConflict());
        }

        @Test
        @DisplayName("POST /api/account/payments requires JWT")
        void addRequiresJwt() throws Exception {
            mvc.perform(post("/api/account/payments"))
                .andExpect(status().isForbidden());
        }
    }

    @Test
    @DisplayName("GET /api/account/payments returns list")
    void listPaymentMethods() throws Exception {
        var address = new BillingAddress();
        address.setLine1("Main Street 1");
        address.setCity("Vienna");
        address.setPostalCode("1010");
        address.setCountry("AT");

        var pm = new PaymentMethod();
        pm.setUser(user);
        pm.setPaymentRef("pm_test");
        pm.setBrand("visa");
        pm.setLast4("4242");
        pm.setExpMonth(12);
        pm.setExpYear(2026);
        pm.setCreatedAt(OffsetDateTime.now());
        pm.setUpdatedAt(OffsetDateTime.now());
        pm.setBillingAddress(address);

        paymentMethods.save(pm);

        mvc.perform(get("/api/account/payments")
                .header("Authorization", userToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].brand").value("visa"));
    }

    @Nested
    class DeletePaymentMethod {

        @Test
        @DisplayName("DELETE /api/account/payments/{id} deletes method")
        void delete_success() throws Exception {
            var address = new BillingAddress();
            address.setLine1("Main Street 1");
            address.setCity("Vienna");
            address.setPostalCode("1010");
            address.setCountry("AT");
            var pm = new PaymentMethod();
            pm.setUser(user);
            pm.setPaymentRef("pm_test");
            pm.setBrand("visa");
            pm.setLast4("4242");
            pm.setExpMonth(12);
            pm.setExpYear(2026);
            pm.setCreatedAt(OffsetDateTime.now());
            pm.setUpdatedAt(OffsetDateTime.now());
            pm.setBillingAddress(address);
            pm = paymentMethods.save(pm);

            mvc.perform(delete("/api/account/payments/{id}", pm.getPaymentRef())
                    .header("Authorization", userToken))
                .andExpect(status().isNoContent());

            assertThat(paymentMethods.findAll()).isEmpty();
        }

        @Test
        @DisplayName("DELETE /api/account/payments/{id} returns 404 if not found")
        void delete_notFound() throws Exception {
            mvc.perform(delete("/api/account/payments/pm_missing")
                    .header("Authorization", userToken))
                .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("DELETE /api/account/payments requires JWT")
        void delete_requiresJwt() throws Exception {
            mvc.perform(delete("/api/account/payments/pm_test"))
                .andExpect(status().isForbidden());
        }
    }
}
