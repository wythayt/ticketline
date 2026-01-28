package integrationtest.merch_and_rewards;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import ticketline.BackendApplication;
import ticketline.application.CheckoutService;
import ticketline.application.email.PurchaseEmailServiceImpl;
import ticketline.domain.model.CartItem;
import ticketline.domain.model.CheckoutSession;
import ticketline.domain.model.Merch;
import ticketline.domain.model.User;
import ticketline.domain.repository.CartItemRepository;
import ticketline.domain.repository.CartRepository;
import ticketline.domain.repository.CheckoutSessionRepository;
import ticketline.domain.repository.MerchRepository;
import ticketline.domain.repository.UserRepository;
import ticketline.infrastructure.Types.CheckoutType;
import ticketline.infrastructure.Types.PriceType;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = BackendApplication.class)
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.show-sql=false",
    "fake-data.enabled=false"
})
class MerchIntegrationTest {

    private static final String TEST_EMAIL = "merch@example.com";

    @Autowired
    MockMvc mvc;

    @Autowired
    UserRepository userRepository;

    @Autowired
    MerchRepository merchRepository;

    @Autowired
    CartRepository cartRepository;

    @Autowired
    CartItemRepository cartItemRepository;

    @Autowired
    CheckoutService checkoutService;

    @Autowired
    CheckoutSessionRepository checkoutSessionRepository;

    @MockBean
    private PurchaseEmailServiceImpl purchaseEmailService;

    @BeforeEach
    void seed() {
        userRepository.deleteAll();
        cartItemRepository.deleteAll();
        cartRepository.deleteAll();
        merchRepository.deleteAll();

        User user = new User();
        user.setFirstName("Merch");
        user.setLastName("Tester");
        user.setEmail(TEST_EMAIL);
        user.setRole("CUSTOMER");
        user.setPasswordHash("hashhashhash");
        user.setRewordPoints(100);
        userRepository.save(user);

        doNothing().when(purchaseEmailService).sendPurchaseEmail(any(), any(), any());
    }

    private Merch createMerch(String title, double price, PriceType priceType, int quantity) {
        Merch m = new Merch();
        m.setTitle(title);
        m.setDescription("desc");
        m.setPrice(price);
        m.setPriceType(priceType);
        m.setQuantity(quantity);
        return merchRepository.save(m);
    }

    private void setExpiresAt(CheckoutSession session, LocalDateTime expiresAt) {
        try {
            var field = CheckoutSession.class.getDeclaredField("expiresAt");
            field.setAccessible(true);
            field.set(session, expiresAt);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to set expiresAt for test", e);
        }
    }

    @Test
    @WithMockUser(username = TEST_EMAIL)
    void merchEndpoint_getAllMerch_returnsSeededMerch() throws Exception {
        createMerch("Sticker", 2.5, PriceType.MONEY, 50);
        createMerch("VIP Badge", 30.0, PriceType.POINTS, 20);

        mvc.perform(get("/api/merch"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].id").exists())
            .andExpect(jsonPath("$[1].id").exists())
            .andExpect(jsonPath("$[0].title").value("Sticker"))
            .andExpect(jsonPath("$[1].title").value("VIP Badge"))
            .andExpect(jsonPath("$[0].priceType").value("MONEY"))
            .andExpect(jsonPath("$[1].priceType").value("POINTS"));
    }

    @Test
    @WithMockUser(username = TEST_EMAIL)
    void merchEndpoint_points_returnsUserRewardPoints() throws Exception {
        mvc.perform(get("/api/merch/points"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.points").value(100));
    }

    @Test
    @WithMockUser(username = TEST_EMAIL)
    void cart_addMerch_then_changeMerchQuantity_updatesCartItemQuantity() throws Exception {
        Merch merch = createMerch("Hoodie", 25.0, PriceType.MONEY, 100);

        mvc.perform(
            post("/api/cart/addMerch")
                .param("merchId", String.valueOf(merch.getMerchId()))
                .param("quantity", "2")
        ).andExpect(status().isOk());

        User user = userRepository.findByEmail(TEST_EMAIL);
        var cart = cartRepository.findCartByUser(user);
        assertThat(cart).isNotNull();

        CartItem item = cartItemRepository.findByCartAndMerchMerchId(cart, merch.getMerchId());
        assertThat(item).isNotNull();
        assertThat(item.getQuantity()).isEqualTo(2);

        mvc.perform(
            post("/api/cart/changeMerch")
                .param("merchId", String.valueOf(merch.getMerchId()))
                .param("quantity", "5")
        ).andExpect(status().isOk());

        CartItem updated = cartItemRepository.findByCartAndMerchMerchId(cart, merch.getMerchId());
        assertThat(updated.getQuantity()).isEqualTo(5);
    }

    @Test
    @WithMockUser(username = TEST_EMAIL)
    void cart_changeMerchQuantity_whenZero_deletesCartItem() throws Exception {
        Merch merch = createMerch("Cap", 10.0, PriceType.MONEY, 100);

        mvc.perform(
            post("/api/cart/addMerch")
                .param("merchId", String.valueOf(merch.getMerchId()))
                .param("quantity", "1")
        ).andExpect(status().isOk());

        User user = userRepository.findByEmail(TEST_EMAIL);
        var cart = cartRepository.findCartByUser(user);
        CartItem item = cartItemRepository.findByCartAndMerchMerchId(cart, merch.getMerchId());
        assertThat(item).isNotNull();

        mvc.perform(
            post("/api/cart/changeMerch")
                .param("merchId", String.valueOf(merch.getMerchId()))
                .param("quantity", "0")
        ).andExpect(status().isOk());

        CartItem after = cartItemRepository.findByCartAndMerchMerchId(cart, merch.getMerchId());
        assertThat(after).isNull();
    }

    @Test
    @WithMockUser(username = TEST_EMAIL)
    void cart_rewardPointsTotal_countsOnlyMerchPricedInPoints_timesQuantity() throws Exception {
        Merch pointsMerch = createMerch("VIP Upgrade", 15.0, PriceType.POINTS, 100);
        Merch moneyMerch = createMerch("Poster", 12.0, PriceType.MONEY, 100);

        mvc.perform(
            post("/api/cart/addMerch")
                .param("merchId", String.valueOf(pointsMerch.getMerchId()))
                .param("quantity", "3")
        ).andExpect(status().isOk());

        mvc.perform(
            post("/api/cart/addMerch")
                .param("merchId", String.valueOf(moneyMerch.getMerchId()))
                .param("quantity", "10")
        ).andExpect(status().isOk());

        mvc.perform(get("/api/cart/rewardPointsTotal"))
            .andExpect(status().isOk())
            .andExpect(content().string("45"));
    }

    @Test
    @WithMockUser(username = TEST_EMAIL)
    void checkout_cancel_restoresMerchStock() throws Exception {
        Merch merch = createMerch("Mug", 15.0, PriceType.MONEY, 5);

        mvc.perform(
            post("/api/cart/addMerch")
                .param("merchId", String.valueOf(merch.getMerchId()))
                .param("quantity", "2")
        ).andExpect(status().isOk());

        int qtyBefore = merchRepository.findMerchByMerchId(merch.getMerchId()).getQuantity();

        MvcResult checkoutResult = mvc.perform(post("/api/checkout"))
            .andExpect(status().isOk())
            .andReturn();

        long checkoutId = Long.parseLong(checkoutResult.getResponse().getContentAsString());

        int qtyAfterStart = merchRepository.findMerchByMerchId(merch.getMerchId()).getQuantity();
        assertThat(qtyAfterStart).isEqualTo(qtyBefore - 2);

        mvc.perform(post("/api/checkout/{checkoutId}/cancel", checkoutId))
            .andExpect(status().isOk());

        int qtyAfterCancel = merchRepository.findMerchByMerchId(merch.getMerchId()).getQuantity();
        assertThat(qtyAfterCancel).isEqualTo(qtyBefore);
    }

    @Test
    @WithMockUser(username = TEST_EMAIL)
    void checkout_expireExpiredCheckouts_restoresMerchStock_and_setsExpired() throws Exception {
        Merch merch = createMerch("Keychain", 5.0, PriceType.MONEY, 3);

        mvc.perform(
            post("/api/cart/addMerch")
                .param("merchId", String.valueOf(merch.getMerchId()))
                .param("quantity", "2")
        ).andExpect(status().isOk());

        int qtyBefore = merchRepository.findMerchByMerchId(merch.getMerchId()).getQuantity();

        MvcResult checkoutResult = mvc.perform(post("/api/checkout"))
            .andExpect(status().isOk())
            .andReturn();

        long checkoutId = Long.parseLong(checkoutResult.getResponse().getContentAsString());

        int qtyAfterStart = merchRepository.findMerchByMerchId(merch.getMerchId()).getQuantity();
        assertThat(qtyAfterStart).isEqualTo(qtyBefore - 2);

        CheckoutSession session = checkoutSessionRepository.findById(checkoutId).orElseThrow();
        setExpiresAt(session, LocalDateTime.now().minusMinutes(15));
        checkoutSessionRepository.save(session);

        checkoutService.expireExpiredCheckouts();

        CheckoutSession expired = checkoutSessionRepository.findById(checkoutId).orElseThrow();
        assertThat(expired.getStatus().name()).isEqualTo("EXPIRED");

        int qtyRestored = merchRepository.findMerchByMerchId(merch.getMerchId()).getQuantity();
        assertThat(qtyRestored).isEqualTo(qtyBefore);
    }
}

