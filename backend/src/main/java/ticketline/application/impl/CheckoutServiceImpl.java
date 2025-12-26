package ticketline.application.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ticketline.api.dto.CheckoutDto;
import ticketline.api.mapper.CheckoutMapper;
import ticketline.application.CartService;
import ticketline.application.CheckoutService;
import ticketline.application.SeatMapService;
import ticketline.application.email.EmailService;
import ticketline.application.email.PurchaseEmailService;
import ticketline.application.invoice.InvoiceService;
import ticketline.application.pdf.TicketPdfService;
import ticketline.application.ticket.TicketCreationService;
import ticketline.domain.model.CartItem;
import ticketline.domain.model.CheckoutSession;
import ticketline.domain.model.Performance;
import ticketline.domain.model.User;
import ticketline.domain.repository.CheckoutSessionRepository;
import ticketline.domain.repository.PerformanceRepository;
import ticketline.domain.repository.UserRepository;
import ticketline.infrastructure.Types.CheckoutStatus;
import ticketline.infrastructure.Types.VenueType;
import ticketline.infrastructure.exception.unchecked.NotFoundException;
import ticketline.infrastructure.pdf.PdfMergeService;

import java.time.LocalDateTime;
import java.util.List;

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
        PdfMergeService pdfMergeService

    ) {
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
    }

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
            cartService.getTotal(userId)
        );

        CheckoutSession saved = checkoutSessionRepository.save(checkoutSession);
        buyTickets(userId);

        return saved.getId();
    }


    @Override
    public CheckoutDto getStatus(long checkoutId, Long userId) {
        userCheck(checkoutId, userId);

        CheckoutSession checkoutSession =
            checkoutSessionRepository.findById(checkoutId)
                .orElseThrow(() ->
                    new NotFoundException("Checkout not found with id: " + checkoutId)
                );

        return checkoutMapper.toDto(checkoutSession);
    }

    @Override
    @Transactional
    public void pay(long checkoutId, Long userId, String receiptEmail) {
        userCheck(checkoutId, userId);

        CheckoutSession checkoutSession =
            checkoutSessionRepository.findById(checkoutId)
                .orElseThrow(() -> new NotFoundException("Checkout not found with id: " + checkoutId));

        if (checkoutSession.getStatus() != CheckoutStatus.OPEN) {
            throw new IllegalStateException("Checkout is not open");
        }

        List<CartItem> cartItems = cartService.getCartItemsByUserId(userId);
        if (cartItems.isEmpty()) {
            throw new IllegalStateException("Cart is empty");
        }

        checkoutSession.setStatus(CheckoutStatus.PAID);
        checkoutSessionRepository.save(checkoutSession);

        // 1) создаём tickets (до очистки корзины)
        List<ticketline.domain.model.Ticket> createdTickets =
            ticketCreationService.createTicketsFromCart(userId, cartItems);

        // 2) invoice (customer info = имя фамилия + email для чека)
        User user = checkoutSession.getUser();
        String customerInfo =
            user.getFirstName() + " " + user.getLastName() + " (" + receiptEmail + ")";

        Long orderId = checkoutId; // временно, пока нет реального orderId/cartId

        var invoiceDto = invoiceService.createInvoice(orderId, customerInfo, createdTickets);
        byte[] receiptPdf = invoiceService.getInvoicePdf(invoiceDto.invoiceId);

        // 3) генерим ticket pdf для каждого performance и мержим в один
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

        byte[] combinedTicketPdf = pdfMergeService.merge(ticketPdfs);

        // 4) письмо (используем уже реализованное)
        purchaseEmailService.sendPurchaseEmail(receiptEmail, receiptPdf, combinedTicketPdf);

        // 5) чистим корзину
        cartService.deleteAllTickets(userId);
    }




    @Override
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

    @Override
    public void expireExpiredCheckouts() {
        LocalDateTime now = LocalDateTime.now();
        List <CheckoutSession> expiredCheckouts = checkoutSessionRepository.findAllOpenExpired(LocalDateTime.now());


        for (CheckoutSession checkoutSession : expiredCheckouts) {
            checkoutSession.setStatus(CheckoutStatus.EXPIRED);
            checkoutSessionRepository.save(checkoutSession);
        }
    }

    private void userCheck(long checkoutId, Long userId) {
        CheckoutSession checkoutSession = checkoutSessionRepository.findById(checkoutId)
            .orElseThrow(() -> new IllegalArgumentException("Checkout session not found"));

        if (!checkoutSession.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("User does not own this checkout session");
        }
    }

    private void releaseTickets(long userId) {
        List<CartItem> cartItems = cartService.getCartItemsByUserId(userId);
        for (CartItem cartItem : cartItems) {
            if(cartItem.isUnavailable()){
                continue;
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

    private void buyTickets(long userId) {
        List<CartItem> cartItems = cartService.getCartItemsByUserId(userId);
        for (CartItem cartItem : cartItems) {
            if(cartItem.isUnavailable()){
                continue;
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
