package ticketline.application.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ticketline.api.dto.AddressDto;
import ticketline.api.dto.CheckoutDto;
import ticketline.api.mapper.CheckoutMapper;
import ticketline.api.mapper.JournalMapper;
import ticketline.application.CartService;
import ticketline.application.CheckoutService;
import ticketline.application.event.EventService;
import ticketline.application.JournalService;
import ticketline.application.MerchService;
import ticketline.application.SeatMapService;
import ticketline.application.email.PurchaseEmailService;
import ticketline.application.invoice.InvoiceService;
import ticketline.application.pdf.TicketPdfService;
import ticketline.application.ticket.TicketCreationService;
import ticketline.domain.model.CartItem;
import ticketline.domain.model.CheckoutSession;
import ticketline.domain.model.Event;
import ticketline.domain.model.Performance;
import ticketline.domain.model.TicketInfo;
import ticketline.domain.model.User;
import ticketline.domain.repository.CheckoutSessionRepository;
import ticketline.domain.repository.PerformanceRepository;
import ticketline.domain.repository.ReservationRepository;
import ticketline.domain.repository.UserRepository;
import ticketline.infrastructure.Types.CheckoutStatus;
import ticketline.infrastructure.Types.CheckoutType;
import ticketline.infrastructure.Types.VenueType;
import ticketline.infrastructure.exception.unchecked.NotFoundException;
import ticketline.infrastructure.pdf.PdfMergeService;

import java.time.LocalDateTime;
import java.util.LinkedList;
import java.util.List;

/**
 * Checkout application service handling checkout lifecycle:
 * start, pay, cancel and expiration of checkout sessions.
 *
 * On successful payment it:
 * creates tickets from cart, creates an invoice, generates/merges ticket PDFs
 * and sends a purchase email with invoice and tickets attached, then clears the cart.
 */
@Service
public class CheckoutServiceImpl implements CheckoutService {

    private final CheckoutSessionRepository checkoutSessionRepository;
    private final CartService cartService;
    private final CheckoutMapper checkoutMapper;
    private final SeatMapService seatMapService;
    private final UserRepository userRepository;

    private final TicketCreationService ticketCreationService;
    private final TicketPdfService ticketPdfService;
    private final InvoiceService invoiceService;
    private final PurchaseEmailService purchaseEmailService;
    private final PerformanceRepository performanceRepository;
    private final PdfMergeService pdfMergeService;
    private final JournalService journalService;
    private final JournalMapper journalMapper;
    private final ReservationRepository reservationRepository;
    private final MerchService merchService;
    private final EventService eventService;

    /**
     * Creates a new checkout service instance.
     *
     * @param checkoutSessionRepository repository for persisting checkout sessions
     * @param cartService service for retrieving and clearing cart items
     * @param checkoutMapper mapper for converting sessions to DTOs
     * @param seatMapService service for reserving/buying/releasing seats
     * @param userRepository repository for loading users
     * @param ticketCreationService service for creating tickets from cart items
     * @param ticketPdfService service for generating ticket PDF per performance
     * @param invoiceService service for creating invoices and generating invoice PDFs
     * @param purchaseEmailService service for sending purchase emails with attachments
     * @param performanceRepository repository for loading performances
     * @param pdfMergeService service for merging multiple PDFs into one
     * @param journalService service for handling ticket journal entries
     */
    public CheckoutServiceImpl(
        CheckoutSessionRepository checkoutSessionRepository,
        CartService cartService,
        CheckoutMapper checkoutMapper,
        SeatMapService seatMapService,
        UserRepository userRepository,
        TicketCreationService ticketCreationService,
        TicketPdfService ticketPdfService,
        InvoiceService invoiceService,
        PurchaseEmailService purchaseEmailService,
        PerformanceRepository performanceRepository,
        PdfMergeService pdfMergeService,
        JournalService journalService,
        JournalMapper journalMapper,
        ReservationRepository reservationRepository,
        MerchService merchService,
        EventService eventService) {
        this.checkoutSessionRepository = checkoutSessionRepository;
        this.cartService = cartService;
        this.checkoutMapper = checkoutMapper;
        this.seatMapService = seatMapService;
        this.userRepository = userRepository;
        this.ticketCreationService = ticketCreationService;
        this.ticketPdfService = ticketPdfService;
        this.invoiceService = invoiceService;
        this.purchaseEmailService = purchaseEmailService;
        this.performanceRepository = performanceRepository;
        this.pdfMergeService = pdfMergeService;
        this.journalService = journalService;
        this.journalMapper = journalMapper;
        this.reservationRepository = reservationRepository;
        this.merchService = merchService;
        this.eventService = eventService;
    }

    /**
     * Starts a checkout session for the given user and reserves/buys the seats from the cart.
     *
     * @param userId id of the logged-in user starting the checkout
     * @return created checkout session id
     * @throws NotFoundException if the user does not exist
     */
    @Override
    @Transactional
    public long startCheckout(long userId) {
        User user = userRepository.findById(userId);
        if (user == null) {
            throw new NotFoundException("User not found");
        }

        CheckoutSession checkoutSession = new CheckoutSession(
            user,
            LocalDateTime.now(),
            LocalDateTime.now().plusMinutes(10),
            CheckoutStatus.OPEN,
            cartService.getTotal(userId),
            CheckoutType.CARTCHECKOUT
        );
        boolean needsAddress = cartService.getCartItemsByUserId(userId)
            .stream()
            .anyMatch(item -> item.getMerch() != null);
        checkoutSession.setNeedsAddress(needsAddress);

        CheckoutSession saved = checkoutSessionRepository.save(checkoutSession);
        buyTickets(userId);

        return saved.getId();
    }

    /**
     * Returns the current checkout session status for the given user.
     *
     * @param checkoutId id of the checkout session
     * @param userId id of the requesting user (must own the checkout)
     * @return checkout status DTO
     * @throws IllegalArgumentException if the session does not belong to the user
     * @throws NotFoundException if the checkout session does not exist
     */
    @Override
    public CheckoutDto getStatus(long checkoutId, Long userId) {
        userCheck(checkoutId, userId);

        CheckoutSession checkoutSession =
            checkoutSessionRepository.findById(checkoutId)
                .orElseThrow(() ->
                    new NotFoundException("Checkout not found with id: " + checkoutId)
                );

        int rewardPointsDiscount = 0;
        if (checkoutSession.getCheckoutType() == CheckoutType.CARTCHECKOUT) {
            rewardPointsDiscount = cartService.getRewardPointsDiscount(userId);
        }

        return checkoutMapper.toDto(checkoutSession, rewardPointsDiscount);
    }

    /**
     * Completes the checkout payment and performs post-payment actions:
     * ticket creation, invoice creation, ticket PDF generation/merge and email sending.
     *
     * @param checkoutId id of the checkout session
     * @param userId id of the paying user (must own the checkout)
     * @param receiptEmail email address used as customer contact for receipt delivery
     * @throws IllegalArgumentException if the checkout is not owned by the user
     * @throws NotFoundException if the checkout session does not exist
     * @throws IllegalStateException if checkout is not OPEN or cart is empty
     */
    @Transactional
    @Override
    public void pay(long checkoutId, Long userId, String receiptEmail, AddressDto address, boolean sendReceiptToAddress) {
        userCheck(checkoutId, userId);

        CheckoutSession checkoutSession =
            checkoutSessionRepository.findById(checkoutId)
                .orElseThrow(() -> new NotFoundException("Checkout not found with id: " + checkoutId));

        if (checkoutSession.getStatus() != CheckoutStatus.OPEN) {
            throw new IllegalStateException("Checkout is not open");
        }


        List<CartItem> cartItems = new LinkedList<>();

        if(checkoutSession.getCheckoutType() == CheckoutType.CARTCHECKOUT) {
            cartItems = cartService.getCartItemsByUserId(userId);
            if (cartItems.isEmpty()) {
                throw new IllegalStateException("Cart is empty");
            }
        } else{
            cartItems.add(journalMapper.ticketInfoToCartItem(checkoutSession.getTicketInfo()));
        }

        checkoutSession.setStatus(CheckoutStatus.PAID);
        checkoutSessionRepository.save(checkoutSession);


        long invoiceId = 0;
        User user = checkoutSession.getUser();
        // 1) Create tickets from cart before clearing it.
        List<ticketline.domain.model.Ticket> createdTickets =
            ticketCreationService.createTicketsFromCart(userId, checkoutId, cartItems);

        // 2) Create invoice (customer info includes receipt email).
        user = checkoutSession.getUser();
        String resolvedEmail = (receiptEmail == null || receiptEmail.isBlank())
            ? user.getEmail()
            : receiptEmail;
        String customerInfo =
            user.getFirstName() + " " + user.getLastName() + " (" + resolvedEmail + ")";

        Long orderId = checkoutId; // Temporary mapping until a dedicated orderId exists.
        int pointsDiscount = checkoutSession.getCheckoutType() == CheckoutType.CARTCHECKOUT
            ? cartService.getRewardPointsDiscount(userId)
            : 0;

        var invoiceDto = invoiceService.createInvoice(orderId, customerInfo, createdTickets, cartItems, pointsDiscount);
        byte[] receiptPdf = invoiceService.getInvoicePdf(invoiceDto.invoiceId());

        // 3) Generate ticket PDF per performance and merge into one combined PDF.
        byte[] combinedTicketPdf = null;
        if (!createdTickets.isEmpty()) {
            var byPerformance = createdTickets.stream()
                .collect(java.util.stream.Collectors.groupingBy(ticketline.domain.model.Ticket::getPerformanceId));

            var ticketPdfs = new java.util.ArrayList<byte[]>();

            for (var entry : byPerformance.entrySet()) {
                Long performanceId = entry.getKey();
                List<ticketline.domain.model.Ticket> ticketsForPerf = entry.getValue();

                Performance performance = performanceRepository.findByPerformanceId(performanceId);
                if (performance == null) {
                    throw new IllegalStateException("Performance not found: " + performanceId);
                }

                byte[] ticketPdf = ticketPdfService.generate(performance, ticketsForPerf);
                ticketPdfs.add(ticketPdf);
            }

            combinedTicketPdf = pdfMergeService.merge(ticketPdfs);
        }

        // 4) Send email with invoice and merged tickets (if any).
        if(sendReceiptToAddress) {
            purchaseEmailService.sendPurchaseEmail(resolvedEmail, receiptPdf, combinedTicketPdf);
        }
        // 5) Safe purchased tickets to journal
        invoiceId = invoiceDto.invoiceId();
        for (CartItem cartItem : cartItems) {
            if(cartItem.getMerch() != null){
                continue;
            }
            journalService.addPurchasedTicketToJournal(userId, cartItem, invoiceId);
        }

        // 6) Update event popularity scores
        for (CartItem cartItem : cartItems) {
            if(cartItem.getMerch() != null){
                continue;
            }

            Event event = cartItem.getPerformance().getEvent();

            eventService.setPopularityScore(event, event.getPopularityScore() + cartItem.getQuantity());
        }

        // 7) Clear purchased items from cart.
        if(checkoutSession.getCheckoutType() == CheckoutType.CARTCHECKOUT) {
            int rewardPointsForMerch = cartService.getTotalRewardPoints(userId);
            int rewardPointsDiscount = cartService.getRewardPointsDiscount(userId);
            merchService.takePointsFromUser(user, rewardPointsForMerch + rewardPointsDiscount);
            merchService.addPointsToUser(user, cartService.getTotal(userId));
            cartService.deleteAllTickets(userId);
            cartService.deleteAllMerch(userId);
            cartService.clearRewardPointsDiscount(userId);
        }
        else  {
            TicketInfo reservedTicket = checkoutSession.getTicketInfo();
            checkoutSession.setTicketInfo(null);
            checkoutSessionRepository.save(checkoutSession);
            if (reservedTicket != null) {
                journalService.deleteReservationFromJournal(reservedTicket.getId());
                reservationRepository.delete(reservationRepository.findReservationByTicketInfo(reservedTicket));
                merchService.addPointsToUser(user, cartService.getTotal(userId));
            }
        }

    }

    @Override
    @Transactional
    public void pay(long checkoutId, Long userId, String receiptEmail, AddressDto address) {
        pay(checkoutId, userId, receiptEmail, address, true);
    }

    /**
     * Cancels an OPEN checkout session and releases reserved seats back to availability.
     *
     * @param checkoutId id of the checkout session
     * @param userId id of the requesting user (must own the checkout)
     * @throws IllegalArgumentException if the checkout is not owned by the user
     * @throws NotFoundException if the checkout session does not exist
     * @throws IllegalStateException if checkout is not OPEN
     */
    @Override
    @Transactional
    public void cancel(long checkoutId, Long userId) {
        userCheck(checkoutId, userId);

        CheckoutSession checkoutSession =
            checkoutSessionRepository.findById(checkoutId)
                .orElseThrow(() ->
                    new NotFoundException("Checkout not found with id: " + checkoutId)
                );

        if (checkoutSession.getStatus() != CheckoutStatus.OPEN) {
            throw new IllegalStateException("Checkout is not open");
        }

        checkoutSession.setStatus(CheckoutStatus.CANCELLED);
        checkoutSessionRepository.save(checkoutSession);

        releaseTickets(userId);
    }

    /**
     * Marks all OPEN checkout sessions that passed their expiration time as EXPIRED.
     * Does not release seats here (handled elsewhere or by business rules).
     */
    @Override
    @Transactional
    public void expireExpiredCheckouts() {
        LocalDateTime now = LocalDateTime.now();
        List<CheckoutSession> expiredCheckouts = checkoutSessionRepository.findAllOpenExpired(now);


        for (CheckoutSession checkoutSession : expiredCheckouts) {
            checkoutSession.setStatus(CheckoutStatus.EXPIRED);
            if (checkoutSession.getCheckoutType() == CheckoutType.RESERVATION) {
                checkoutSession.setTicketInfo(null);
            }
            checkoutSessionRepository.save(checkoutSession);
            if(checkoutSession.getCheckoutType() == CheckoutType.CARTCHECKOUT) {
                releaseTickets(checkoutSession.getUser().getId());
            }
        }
    }


    @Override
    @Transactional
    public long buyReservedTicket(TicketInfo ticketInfo) {
        CheckoutSession checkoutSession = new CheckoutSession(
            ticketInfo.getUser(),
            LocalDateTime.now(),
            LocalDateTime.now().plusMinutes(10),
            CheckoutStatus.OPEN,
            ticketInfo.getReservationPrice(),
            CheckoutType.RESERVATION
        );
        checkoutSession.setTicketInfo(ticketInfo);
        CheckoutSession saved = checkoutSessionRepository.save(checkoutSession);

        return  saved.getId();
    }

    @Override
    public Long getOpenCartCheckoutId(Long userId) {
        CheckoutSession checkoutSession =
            checkoutSessionRepository.findFirstByUser_IdAndStatusAndCheckoutTypeOrderByCreatedAtDesc(
                userId,
                CheckoutStatus.OPEN,
                CheckoutType.CARTCHECKOUT
            );
        return checkoutSession != null ? checkoutSession.getId() : null;
    }


    /**
     * Ensures the checkout session exists and belongs to the given user.
     *
     * @param checkoutId checkout session id
     * @param userId requesting user id
     * @throws IllegalArgumentException if the session does not exist or does not belong to the user
     */
    private void userCheck(long checkoutId, Long userId) {
        CheckoutSession checkoutSession = checkoutSessionRepository.findById(checkoutId)
            .orElseThrow(() -> new IllegalArgumentException("Checkout session not found"));

        if (!checkoutSession.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("User does not own this checkout session");
        }
    }

    /**
     * Releases all cart items back to availability based on venue type.
     *
     * @param userId id of the user whose cart reservations should be released
     */
    public void releaseTickets(long userId) {
        List<CartItem> cartItems = cartService.getCartItemsByUserId(userId);
        for (CartItem cartItem : cartItems) {
            if (cartItem.isUnavailable()) {
                continue;
            }
            if (cartItem.getPerformance() == null) {
                merchService.changedMerchQuantity(cartItem.getMerch(), cartItem.getMerch().getQuantity() + cartItem.getQuantity());
                continue;
            }
                if (cartItem.getPerformance().getVenueLayout() == null) {
                    throw new IllegalStateException(
                        "Venue layout not set for performance " + cartItem.getPerformance().getPerformanceId()
                    );
                }
                VenueType type = cartItem.getPerformance().getVenueLayout().getType();

                switch (type) {
                    case STANDING:
                        seatMapService.releaseStanding(userId, cartItem.getPerformance().getPerformanceId(), cartItem.getQuantity());
                        break;

                    case SEATED:
                        for (Long seatId : cartItem.getSeatIds()) {
                            seatMapService.releaseSeat(userId, cartItem.getPerformance().getPerformanceId(), seatId);
                        }
                        break;

                    case SECTOR:
                        seatMapService.releaseSector(userId, cartItem.getPerformance().getPerformanceId(), cartItem.getSectorId(), cartItem.getQuantity());
                        break;
                }

        }
    }

    /**
     * Marks all cart items as bought/occupied in the seat map based on venue type.
     *
     * @param userId id of the user buying seats from the cart
     */
    private void buyTickets(long userId) {
        List<CartItem> cartItems = cartService.getCartItemsByUserId(userId);
        for (CartItem cartItem : cartItems) {
            if (cartItem.isUnavailable()) {
                continue;
            }
            if(cartItem.getPerformance() == null){
                merchService.changedMerchQuantity(cartItem.getMerch(), cartItem.getMerch().getQuantity() - cartItem.getQuantity());
                continue;
            }

                if (cartItem.getPerformance().getVenueLayout() == null) {
                    throw new IllegalStateException(
                        "Venue layout not set for performance " + cartItem.getPerformance().getPerformanceId()
                    );
                }
                VenueType type = cartItem.getPerformance().getVenueLayout().getType();

                switch (type) {
                    case STANDING:
                        seatMapService.buyStanding(userId, cartItem.getPerformance().getPerformanceId(), cartItem.getQuantity());
                        break;

                    case SEATED:
                        for (Long seatId : cartItem.getSeatIds()) {
                            seatMapService.buySeat(userId, cartItem.getPerformance().getPerformanceId(), seatId);
                        }
                        break;

                    case SECTOR:
                        seatMapService.buySector(userId, cartItem.getPerformance().getPerformanceId(), cartItem.getSectorId(), cartItem.getQuantity());
                        break;
                }

        }
    }
}
