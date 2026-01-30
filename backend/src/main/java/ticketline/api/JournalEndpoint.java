package ticketline.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ticketline.api.dto.JournalTicketDto;
import ticketline.application.JournalService;
import ticketline.application.ReservationService;
import ticketline.domain.model.User;
import ticketline.domain.repository.UserRepository;

import java.util.List;

/**
 * REST endpoint for user journal operations (purchased, canceled, reserved tickets).
 */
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
     * @param pageable paging information
     * @return page of purchased journal tickets
     */
    @GetMapping
    public Page<JournalTicketDto> getAllPurchasedTickets(Authentication authentication,
                                                         @PageableDefault(size = 10) Pageable pageable) {
        Long userId = resolveUserId(authentication);
        LOG.info("Journal purchased tickets request userId={} page={} size={}",
            userId, pageable.getPageNumber(), pageable.getPageSize());
        Page<JournalTicketDto> tickets = journalService.getAllPurchasedTickets(userId, pageable);
        LOG.info("Journal purchased tickets response elements={} totalElements={}",
            tickets.getNumberOfElements(), tickets.getTotalElements());
        return tickets;
    }

    /**
     * Retrieve all canceled tickets for the authenticated user.
     *
     * @param authentication current authentication
     * @param pageable paging information
     * @return page of canceled journal tickets
     */
    @GetMapping("/canceled")
    public Page<JournalTicketDto> getAllCanceledTickets(Authentication authentication,
                                                        @PageableDefault(size = 10) Pageable pageable) {
        Long userId = resolveUserId(authentication);
        LOG.info("Journal canceled tickets request userId={} page={} size={}",
            userId, pageable.getPageNumber(), pageable.getPageSize());
        Page<JournalTicketDto> tickets = journalService.getAllCanceledTickets(userId, pageable);
        LOG.info("Journal canceled tickets response elements={} totalElements={}",
            tickets.getNumberOfElements(), tickets.getTotalElements());
        return tickets;
    }

    /**
     * Retrieve all past tickets for the authenticated user.
     *
     * @param authentication current authentication
     * @param pageable paging information
     * @return page of past journal tickets
     */
    @GetMapping("/past")
    public Page<JournalTicketDto> getAllPastTickets(Authentication authentication,
                                                    @PageableDefault(size = 10) Pageable pageable) {
        Long userId = resolveUserId(authentication);
        LOG.info("Journal past tickets request userId={} page={} size={}",
            userId, pageable.getPageNumber(), pageable.getPageSize());
        Page<JournalTicketDto> tickets = journalService.getAllPastTickets(userId, pageable);
        LOG.info("Journal past tickets response elements={} totalElements={}",
            tickets.getNumberOfElements(), tickets.getTotalElements());
        return tickets;
    }

    /**
     * Retrieve all reserved tickets for the authenticated user.
     *
     * @param authentication current authentication
     * @param pageable paging information
     * @return page of reserved journal tickets
     */
    @GetMapping("/reservations")
    public Page<JournalTicketDto> getAllReservedTickets(Authentication authentication,
                                                        @PageableDefault(size = 10) Pageable pageable) {
        Long userId = resolveUserId(authentication);
        LOG.info("Journal reservations request userId={} page={} size={}",
            userId, pageable.getPageNumber(), pageable.getPageSize());
        Page<JournalTicketDto> tickets = journalService.getAllReservedTickets(userId, pageable);
        LOG.info("Journal reservations response elements={} totalElements={}",
            tickets.getNumberOfElements(), tickets.getTotalElements());
        return tickets;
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

    /**
     * Cancels a purchased ticket for the authenticated user.
     *
     * @param authentication current authentication
     * @param ticketId id of the ticket to cancel
     */
    @PostMapping("/cancel")
    public void cancelTicket(Authentication authentication, @RequestParam("ticketId") long ticketId) {
        Long userId = resolveUserId(authentication);
        LOG.info("Journal cancel ticket request userId={} ticketId={}", userId, ticketId);
        journalService.cancelTicket(userId, ticketId);
        LOG.info("Journal cancel ticket completed userId={} ticketId={}", userId, ticketId);
    }

    /**
     * Releases a reserved ticket for the authenticated user.
     *
     * @param authentication current authentication
     * @param ticketId id of the ticket to release
     */
    @PostMapping("/release")
    public void releaseTicket(Authentication authentication, @RequestParam("ticketId") long ticketId) {
        Long userId = resolveUserId(authentication);
        LOG.info("Journal release ticket request userId={} ticketId={}", userId, ticketId);
        reservationService.releaseTicket(userId, ticketId);
        LOG.info("Journal release ticket completed userId={} ticketId={}", userId, ticketId);
    }

    /**
     * Purchases a reserved ticket for the authenticated user.
     *
     * @param authentication current authentication
     * @param ticketId id of the reserved ticket to buy
     * @return id of the resulting purchase or receipt
     */
    @PostMapping("/buyReserved")
    public long buyReservedTicket(Authentication authentication, @RequestParam("ticketId") long ticketId) {
        Long userId = resolveUserId(authentication);
        LOG.info("Journal buy reserved ticket request userId={} ticketId={}", userId, ticketId);
        long id = reservationService.buyTicket(userId, ticketId);
        LOG.info("Journal buy reserved ticket completed userId={} ticketId={}", userId, ticketId);
        return id;
    }

    /**
     * Returns the reservation expiration timestamp for a ticket.
     *
     * @param authentication current authentication
     * @param ticketId id of the reserved ticket
     * @return reservation expiration or null if user cannot be resolved
     */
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
            LOG.warn("No authenticated user available on request to /api/journal");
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
}
