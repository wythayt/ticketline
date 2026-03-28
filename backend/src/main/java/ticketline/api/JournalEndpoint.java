package ticketline.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ticketline.api.dto.JournalTicketDto;
import ticketline.application.JournalService;
import ticketline.application.ReservationService;
import ticketline.domain.model.User;
import ticketline.domain.repository.UserRepository;

import java.util.List;

@RestController
@RequestMapping("/api/journal")
public class JournalEndpoint {

    private final JournalService journalService;
    private final UserRepository userRepository;
    private final ReservationService reservationService;
    private static final Logger LOG = LoggerFactory.getLogger(CartEndpoint.class);

    public JournalEndpoint(JournalService journalService, UserRepository userRepository, ReservationService reservationService) {
        this.journalService = journalService;
        this.reservationService = reservationService;
        this.userRepository = userRepository;
    }

    /**
     * Retrieve all purchased tickets for the authenticated user.
     *
     * @param authentication current authentication
     * @return list of purchased journal tickets
     */
    @GetMapping
    public Page<JournalTicketDto> getAllPurchasedTickets(
        Authentication authentication,
        @RequestParam(name = "page", defaultValue = "0") int page,
        @RequestParam(name = "size", defaultValue = "10") int size
    ) {
        Long userId = resolveUserId(authentication);
        LOG.info("Journal purchased tickets request userId={}", userId);
        List<JournalTicketDto> tickets = journalService.getAllPurchasedTickets(userId);
        LOG.info("Journal purchased tickets response count={}", tickets != null ? tickets.size() : 0);
        return toPage(tickets, page, size);
    }

    /**
     * Retrieve all canceled tickets for the authenticated user.
     *
     * @param authentication current authentication
     * @return list of canceled journal tickets
     */
    @GetMapping("/canceled")
    public Page<JournalTicketDto> getAllCanceledTickets(
        Authentication authentication,
        @RequestParam(name = "page", defaultValue = "0") int page,
        @RequestParam(name = "size", defaultValue = "10") int size
    ) {
        Long userId = resolveUserId(authentication);
        LOG.info("Journal canceled tickets request userId={}", userId);
        List<JournalTicketDto> tickets = journalService.getAllCanceledTickets(userId);
        LOG.info("Journal canceled tickets response count={}", tickets != null ? tickets.size() : 0);
        return toPage(tickets, page, size);
    }

    /**
     * Retrieve all past tickets for the authenticated user.
     *
     * @param authentication current authentication
     * @return list of past journal tickets
     */
    @GetMapping("/past")
    public Page<JournalTicketDto> getAllPastTickets(
        Authentication authentication,
        @RequestParam(name = "page", defaultValue = "0") int page,
        @RequestParam(name = "size", defaultValue = "10") int size
    ) {
        Long userId = resolveUserId(authentication);
        LOG.info("Journal past tickets request userId={}", userId);
        List<JournalTicketDto> tickets = journalService.getAllPastTickets(userId);
        LOG.info("Journal past tickets response count={}", tickets != null ? tickets.size() : 0);
        return toPage(tickets, page, size);
    }

    /**
     * Retrieve all reserved tickets for the authenticated user.
     *
     * @param authentication current authentication
     * @return list of reserved journal tickets
     */
    @GetMapping("/reservations")
    public Page<JournalTicketDto> getAllReservedTickets(
        Authentication authentication,
        @RequestParam(name = "page", defaultValue = "0") int page,
        @RequestParam(name = "size", defaultValue = "10") int size
    ) {
        Long userId = resolveUserId(authentication);
        LOG.info("Journal reservations request userId={}", userId);
        List<JournalTicketDto> tickets = journalService.getAllReservedTickets(userId);
        LOG.info("Journal reservations response count={}", tickets != null ? tickets.size() : 0);
        return toPage(tickets, page, size);
    }

    /**
     * Retrieve the receipt id for a specific journal ticket entry.
     *
     * @param authentication current authentication
     * @param ticketId id of the journal ticket entry
     * @return receipt id linked to the journal entry
     */
    @GetMapping("/receiptId")
    public long getReceiptId(Authentication authentication, @RequestParam("ticketId") long ticketId) {
        Long userId = resolveUserId(authentication);
        LOG.info("Journal receiptId authName={} ticketId={}",
            authentication != null ? authentication.getName() : "null",
            ticketId);
        LOG.info("Journal receiptId request userId={} ticketId={}", userId, ticketId);
        long receiptId = journalService.getReceiptId(ticketId);
        LOG.info("Journal receiptId response ticketId={} receiptId={}", ticketId, receiptId);
        return receiptId;
    }

    @PostMapping("/cancel")
    public void cancelTicket(Authentication authentication, @RequestParam("ticketId") long ticketId) {
        Long userId = resolveUserId(authentication);
        LOG.info("Journal cancel ticket request userId={} ticketId={}", userId, ticketId);
        journalService.cancelTicket(userId, ticketId);
        LOG.info("Journal cancel ticket completed userId={} ticketId={}", userId, ticketId);
    }

    @PostMapping("/release")
    public void releaseTicket(Authentication authentication, @RequestParam("ticketId") long ticketId) {
        Long userId = resolveUserId(authentication);
        LOG.info("Journal release ticket request userId={} ticketId={}", userId, ticketId);
        reservationService.releaseTicket(userId, ticketId);
        LOG.info("Journal release ticket completed userId={} ticketId={}", userId, ticketId);
    }

    @PostMapping("/buyReserved")
    public long buyReservedTicket(Authentication authentication, @RequestParam("ticketId") long ticketId) {
        Long userId = resolveUserId(authentication);
        LOG.info("Journal buy reserved ticket request userId={} ticketId={}", userId, ticketId);
        long id = reservationService.buyTicket(userId, ticketId);
        LOG.info("Journal buy reserved ticket completed userId={} ticketId={}", userId, ticketId);
        return id;
    }

    @GetMapping("/reservationExpiration")
    public java.time.LocalDateTime getReservationExpiration(Authentication authentication,
                                                           @RequestParam("ticketId") long ticketId) {
        Long userId = resolveUserId(authentication);
        LOG.info("Journal reservation expiration request userId={} ticketId={}", userId, ticketId);
        if (userId == null) {
            return null;
        }
        return reservationService.getExpirationDate(ticketId);
    }

    /**
     * Resolves the user ID from the given Authentication.
     * Takes the authenticated user's email from Spring Security
     * and finds the corresponding user in the database.
     * Returns null if the user is not authenticated
     * or if the user does not exist.
     *
     * @param authentication the current authentication
     * @return the user ID or null
     */
    private Long resolveUserId(Authentication authentication) {
        String authName = (authentication == null) ? null : authentication.getName();
        LOG.info("Resolving user id - authenticatedUser={}", authName == null ? "null" : authName);
        if (authName == null) {
            LOG.warn("No authenticated user available on request to /api/cart");
            return null;
        }

        User user = userRepository.findByEmail(authName);
        if (user != null) {
            LOG.debug("Resolved user id={} for email={}", user.getId(), authName);
            return user.getId();
        } else {
            LOG.warn("User not found for email={}", authName);
            return null;
        }
    }

    private Page<JournalTicketDto> toPage(List<JournalTicketDto> tickets, int page, int size) {
        if (page < 0) page = 0;
        if (size <= 0) size = 10;
        if (tickets == null || tickets.isEmpty()) {
            return new PageImpl<>(List.of(), PageRequest.of(page, size), 0);
        }
        int fromIndex = page * size;
        if (fromIndex >= tickets.size()) {
            return new PageImpl<>(List.of(), PageRequest.of(page, size), tickets.size());
        }
        int toIndex = Math.min(fromIndex + size, tickets.size());
        List<JournalTicketDto> slice = tickets.subList(fromIndex, toIndex);
        return new PageImpl<>(slice, PageRequest.of(page, size), tickets.size());
    }
}
