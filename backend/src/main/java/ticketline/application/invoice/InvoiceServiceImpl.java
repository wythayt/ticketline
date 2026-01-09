package ticketline.application.invoice;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ticketline.api.dto.invoice.CancellationInvoiceDTO;
import ticketline.api.dto.invoice.InvoiceDTO;
import ticketline.api.mapper.CancellationInvoiceMapper;
import ticketline.api.mapper.InvoiceMapper;
import ticketline.api.mapper.InvoicePdfMapper;
import ticketline.domain.model.CheckoutSession;
import ticketline.domain.model.Performance;
import ticketline.domain.model.Ticket;
import ticketline.domain.model.User;
import ticketline.domain.model.invoice.CancellationInvoice;
import ticketline.domain.model.invoice.CancellationInvoiceItem;
import ticketline.domain.model.invoice.Invoice;
import ticketline.domain.model.invoice.InvoiceItem;
import ticketline.domain.repository.CancellationInvoiceRepository;
import ticketline.domain.repository.CheckoutSessionRepository;
import ticketline.domain.repository.InvoiceRepository;
import ticketline.domain.repository.PerformanceRepository;
import ticketline.domain.repository.UserRepository;
import ticketline.infrastructure.Types.VenueType;
import ticketline.infrastructure.pdf.dto.InvoicePdfData;
import ticketline.infrastructure.persistence.InvoiceNumberGeneratorService;
import ticketline.infrastructure.storage.DocumentStorage;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;

/**
 * Application service responsible for invoice creation, retrieval
 * and PDF generation/storage.
 *
 * PDF files are generated via InvoicePdfGeneratorService and then
 * stored using DocumentStorage (e.g. on a Kubernetes PersistentVolume).
 * The Invoice and CancellationInvoice entities only store a relative
 * path to the persisted PDF.
 */
@Service
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceRepository invoiceRepo;
    private final CancellationInvoiceRepository cancellationInvoiceRepo;
    private final CheckoutSessionRepository checkoutSessionRepository;
    private final UserRepository userRepository;

    private final InvoiceNumberGeneratorService invoiceNumberGenerator;
    private final InvoicePdfGeneratorService pdfGenerator;

    private final InvoiceMapper invoiceMapper;
    private final InvoicePdfMapper invoicePdfMapper;

    private final CancellationInvoiceRepository cancellationInvoiceRepo;
    private final CancellationInvoiceMapper cancellationInvoiceMapper;

    private final PerformanceRepository performanceRepository;

    private final DocumentStorage documentStorage;

    /** VAT rate used for invoice calculations. */
    private static final double VAT_RATE = 0.10;

    /** Date format used for performance snapshot on invoice items. */
    private static final DateTimeFormatter PERF_DT_FMT =
        DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    /**
     * Creates a new invoice service.
     */
    public InvoiceServiceImpl(
        InvoiceRepository invoiceRepo,
        InvoiceNumberGeneratorService invoiceNumberGenerator,
        InvoicePdfGeneratorService pdfGenerator,
        InvoiceMapper invoiceMapper,
        InvoicePdfMapper invoicePdfMapper,
        CancellationInvoiceRepository cancellationInvoiceRepo,
        CancellationInvoiceMapper cancellationInvoiceMapper,
        PerformanceRepository performanceRepository,
        CheckoutSessionRepository checkoutSessionRepository,
        UserRepository userRepository,
        DocumentStorage documentStorage
    ) {
        this.invoiceRepo = invoiceRepo;
        this.invoiceNumberGenerator = invoiceNumberGenerator;
        this.pdfGenerator = pdfGenerator;
        this.invoiceMapper = invoiceMapper;
        this.invoicePdfMapper = invoicePdfMapper;
        this.cancellationInvoiceRepo = cancellationInvoiceRepo;
        this.cancellationInvoiceMapper = cancellationInvoiceMapper;
        this.performanceRepository = performanceRepository;
        this.checkoutSessionRepository = checkoutSessionRepository;
        this.userRepository = userRepository;
        this.documentStorage = documentStorage;
    }



    /**
     * Creates an invoice for an order or returns an existing one.
     *
     * @param orderId order identifier
     * @param customerInfo customer billing data
     * @param tickets purchased tickets
     * @return created or existing invoice
     */
    @Override
    @Transactional
    public InvoiceDTO createInvoice(Long orderId, String customerInfo, List<Ticket> tickets) {
        var existing = invoiceRepo.findFirstByOrderId(orderId);
        if (existing.isPresent()) {
            return invoiceMapper.toDto(existing.get());
        }

        if (tickets == null || tickets.isEmpty()) {
            throw new IllegalArgumentException("Cannot create invoice: tickets list is empty");
        }

        Invoice invoice = new Invoice();
        invoice.setOrderId(orderId);
        invoice.setCreatedAt(Instant.now());
        invoice.setCustomerInfo(customerInfo);
        invoice.setSellerInfo("TicketLine GmbH — Austria");
        invoice.setInvoiceNumber(invoiceNumberGenerator.generateInvoiceNumber());

        var perfCache = new HashMap<Long, Performance>();

        List<InvoiceItem> items = tickets.stream().map(t -> {
            Performance perf = perfCache.computeIfAbsent(
                t.getPerformanceId(),
                pid -> performanceRepository.findByPerformanceId(pid)
            );

            if (perf == null) {
                throw new IllegalStateException(
                    "Performance not found for ticket. performanceId=" + t.getPerformanceId()
                );
            }

            InvoiceItem ii = new InvoiceItem();
            ii.setInvoice(invoice);
            ii.setItemName(perf.getEvent().getTitle());

            var ldt = perf.getDate().atTime(perf.getTime());
            ii.setPerformanceDate(PERF_DT_FMT.format(ldt));

            ii.setVenue(perf.getVenue());
            ii.setCity(perf.getCity());

            if (t.getVenueType() == VenueType.SEATED) {
                ii.setSector("Seat");
                ii.setSeat("Row " + t.getRowNumber() + ", Seat " + t.getSeatNumber());
            } else if (t.getVenueType() == VenueType.SECTOR) {
                ii.setSector(t.getSectorName() != null ? t.getSectorName() : "Sector");
                ii.setSeat("-");
            } else {
                ii.setSector("Standing");
                ii.setSeat("-");
            }

            double gross = t.getPrice();
            double net = gross / (1.0 + VAT_RATE);
            double vat = gross - net;

            ii.setPriceGross(round2(gross));
            ii.setPriceNet(round2(net));
            ii.setPriceVat(round2(vat));

            return ii;
        }).toList();

        invoice.setItems(items);

        double totalGross = items.stream().mapToDouble(InvoiceItem::getPriceGross).sum();
        double totalVat = items.stream().mapToDouble(InvoiceItem::getPriceVat).sum();

        invoice.setTotalAmount(round2(totalGross));
        invoice.setVatAmount(round2(totalVat));

        Invoice saved = invoiceRepo.save(invoice);
        return invoiceMapper.toDto(saved);
    }

    /**
     * Rounds a value to two decimal places.
     *
     * @param v value to round
     * @return rounded value
     */
    private double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }



    /**
     * Returns an invoice by id.
     *
     * @param invoiceId invoice id
     * @return invoice DTO
     */
    @Override
    public InvoiceDTO getInvoice(Long invoiceId) {
        Invoice invoice = invoiceRepo.findById(invoiceId)
            .orElseThrow(() -> new RuntimeException("Invoice not found"));
        return invoiceMapper.toDto(invoice);
    }

    /**
     * Returns all invoices for an order.
     *
     * @param orderId order id
     * @return list of invoices
     */
    @Override
    public List<InvoiceDTO> getInvoicesByOrderId(Long orderId) {
        return invoiceRepo.findAllByOrderId(orderId)
            .stream()
            .map(invoiceMapper::toDto)
            .toList();
    }

    /**
     * Returns the PDF bytes for an invoice.
     *
     * If a pdfPath is already stored on the Invoice, the PDF is loaded
     * from DocumentStorage. Otherwise a new PDF is generated, stored,
     * pdfPath is updated on the entity and the generated bytes are returned.
     */
    @Override
    @Transactional
    public byte[] getInvoicePdf(Long invoiceId) {
        Invoice invoice = invoiceRepo.findById(invoiceId)
            .orElseThrow(() -> new RuntimeException("Invoice not found"));

        // If we already have a stored PDF, load it from the filesystem.
        if (invoice.getPdfPath() != null) {
            return documentStorage.load(invoice.getPdfPath());
        }

        // Otherwise generate a fresh PDF and store it on the volume.
        InvoicePdfData data = invoicePdfMapper.toPdfData(invoice);
        byte[] pdfBytes = pdfGenerator.generateInvoicePdf(data);

        String pdfPath = documentStorage.saveInvoicePdf(invoice.getInvoiceNumber(), pdfBytes);
        invoice.setPdfPath(pdfPath);
        invoiceRepo.save(invoice);

        return pdfBytes;
    }

    /**
     * Creates a cancellation invoice for an invoice.
     *
     * @param invoiceId original invoice id
     * @return cancellation invoice DTO
     */
    @Override
    @Transactional
    public CancellationInvoiceDTO createCancellationInvoice(Long invoiceId) {
        Invoice original = invoiceRepo.findById(invoiceId)
            .orElseThrow(() -> new RuntimeException("Invoice not found"));

        if (original.getInvoiceNumber() == null) {
            throw new IllegalStateException(
                "Cannot create cancellation invoice: original invoice has no invoiceNumber"
            );
        }

        var existing = cancellationInvoiceRepo.findFirstByOriginalInvoiceId(invoiceId);
        if (existing.isPresent()) {
            return cancellationInvoiceMapper.toDto(existing.get());
        }

        CancellationInvoice ci = new CancellationInvoice();
        ci.setCreatedAt(Instant.now());
        ci.setOriginalInvoiceId(original.getInvoiceId());
        ci.setOriginalInvoiceNumber(original.getInvoiceNumber());
        ci.setCustomerInfo(original.getCustomerInfo());
        ci.setSellerInfo(original.getSellerInfo());
        ci.setCancellationInvoiceNumber(
            invoiceNumberGenerator.generateCancellationInvoiceNumber()
        );

        List<CancellationInvoiceItem> items = original.getItems().stream().map(item -> {
            CancellationInvoiceItem ciItem = new CancellationInvoiceItem();
            ciItem.setCancellationInvoice(ci);

            ciItem.setItemName(item.getItemName());
            ciItem.setPerformanceDate(item.getPerformanceDate());
            ciItem.setVenue(item.getVenue());
            ciItem.setCity(item.getCity());
            ciItem.setSector(item.getSector());
            ciItem.setSeat(item.getSeat());

            ciItem.setPriceNet(-item.getPriceNet());
            ciItem.setPriceVat(-item.getPriceVat());
            ciItem.setPriceGross(-item.getPriceGross());

            return ciItem;
        }).toList();

        ci.setItems(items);

        double refundGross = items.stream()
            .mapToDouble(CancellationInvoiceItem::getPriceGross)
            .sum();
        double refundVat = items.stream()
            .mapToDouble(CancellationInvoiceItem::getPriceVat)
            .sum();

        ci.setTotalRefundAmount(refundGross);
        ci.setVatRefundAmount(refundVat);

        cancellationInvoiceRepo.save(ci);
        return cancellationInvoiceMapper.toDto(ci);
    }

    /**
     * Returns the PDF bytes for a cancellation invoice.
     *
     * If a pdfPath is already stored, the PDF is loaded from DocumentStorage.
     * Otherwise a new PDF is generated, stored and the path is updated.
     */
    @Override
    @Transactional
    public byte[] getCancellationInvoicePdf(Long cancellationInvoiceId) {

        CancellationInvoice ci = cancellationInvoiceRepo.findById(cancellationInvoiceId)
            .orElseThrow(() -> new RuntimeException("Cancellation invoice not found"));

        if (ci.getPdfPath() != null) {
            return documentStorage.load(ci.getPdfPath());
        }

        InvoicePdfData data = invoicePdfMapper.toCancellationPdfData(ci);
        byte[] pdfBytes = pdfGenerator.generateCancellationInvoicePdf(data);

        String pdfPath = documentStorage.saveCancellationInvoicePdf(
            ci.getCancellationInvoiceNumber(),
            pdfBytes
        );
        ci.setPdfPath(pdfPath);
        cancellationInvoiceRepo.save(ci);

        return pdfBytes;
    }

    /**
     * Returns an invoice for a user after ownership check.
     */
    @Override
    public InvoiceDTO getInvoiceForUser(Long invoiceId, String jwtSubject) {
        Invoice invoice = invoiceRepo.findById(invoiceId)
            .orElseThrow(() -> new RuntimeException("Invoice not found"));

        checkRightfulOwner(jwtSubject, invoiceId);
        return invoiceMapper.toDto(invoice);
    }

    /**
     * Returns an invoice PDF for a user after ownership check.
     *
     * Internally delegates to getInvoicePdf(...) which handles
     * generation + storage on first access.
     */
    @Override
    public byte[] getInvoicePdfForUser(Long invoiceId, String jwtSubject) {
        checkRightfulOwner(jwtSubject, invoiceId);
        return getInvoicePdf(invoiceId);
    }

    /**
     * Creates a cancellation invoice for a user.
     */
    @Override
    @Transactional
    public CancellationInvoiceDTO createCancellationInvoiceForUser(
        Long invoiceId,
        String jwtSubject
    ) {
        checkRightfulOwner(jwtSubject, invoiceId);
        return createCancellationInvoice(invoiceId);
    }

    /**
     * Returns a cancellation invoice PDF for a user after ownership check.
     *
     * Internally delegates to getCancellationInvoicePdf(...) which handles
     * generation + storage on first access.
     */
    @Override
    public byte[] getCancellationInvoicePdfForUser(
        Long cancellationInvoiceId,
        String jwtSubject
    ) {
        CancellationInvoice ci = cancellationInvoiceRepo.findById(cancellationInvoiceId)
            .orElseThrow(() -> new RuntimeException("Cancellation invoice not found"));

        checkRightfulOwner(jwtSubject, ci.getOriginalInvoiceId());
        return getCancellationInvoicePdf(cancellationInvoiceId);
    }

    /**
     * Checks that the invoice belongs to the authenticated user.
     *
     * Uses CheckoutSession (orderId == checkoutId) to verify ownership
     * between Invoice and User.
     */
    @Override
    public void checkRightfulOwner(String principalName, Long invoiceId) {
        if (principalName == null || principalName.isBlank()) {
            throw new AccessDeniedException("Unauthenticated");
        }
        if (invoiceId == null) {
            throw new AccessDeniedException("Invoice id is missing");
        }

        User user = userRepository.findByEmail(principalName);
        if (user == null || user.getId() == null) {
            throw new AccessDeniedException("User not found for subject: " + principalName);
        }

        Invoice invoice = invoiceRepo.findById(invoiceId)
            .orElseThrow(() -> new AccessDeniedException("Invoice not found"));

        Long orderId = invoice.getOrderId();
        if (orderId == null) {
            throw new AccessDeniedException("Invoice has no orderId");
        }

        CheckoutSession session = checkoutSessionRepository.findCheckoutSessionById(orderId);
        if (session == null || session.getUser() == null || session.getUser().getId() == null) {
            throw new AccessDeniedException("Order not found for invoice");
        }

        if (!session.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("You do not have access to this invoice");
        }
    }

    /**
     * Returns an invoice for a user after ownership check.
     *
     * @param invoiceId invoice id
     * @param jwtSubject authenticated user identifier
     * @return invoice DTO
     */
    @Override
    public InvoiceDTO getInvoiceForUser(Long invoiceId, String jwtSubject) {
        Invoice invoice = invoiceRepo.findById(invoiceId)
            .orElseThrow(() -> new RuntimeException("Invoice not found"));

        checkRightfulOwner(jwtSubject, invoiceId);
        return invoiceMapper.toDto(invoice);
    }

    /**
     * Generates an invoice PDF for a user.
     *
     * @param invoiceId invoice id
     * @param jwtSubject authenticated user identifier
     * @return PDF bytes
     */
    @Override
    public byte[] getInvoicePdfForUser(Long invoiceId, String jwtSubject) {
        checkRightfulOwner(jwtSubject, invoiceId);

        Invoice invoice = invoiceRepo.findById(invoiceId)
            .orElseThrow(() -> new RuntimeException("Invoice not found"));

        InvoicePdfData data = invoicePdfMapper.toPdfData(invoice);
        return pdfGenerator.generateInvoicePdf(data);
    }

    /**
     * Creates a cancellation invoice for a user.
     *
     * @param invoiceId invoice id
     * @param jwtSubject authenticated user identifier
     * @return cancellation invoice DTO
     */
    @Override
    @Transactional
    public CancellationInvoiceDTO createCancellationInvoiceForUser(
        Long invoiceId,
        String jwtSubject
    ) {
        checkRightfulOwner(jwtSubject, invoiceId);
        return createCancellationInvoice(invoiceId);
    }

    /**
     * Generates a cancellation invoice PDF for a user.
     *
     * @param cancellationInvoiceId cancellation invoice id
     * @param jwtSubject authenticated user identifier
     * @return PDF bytes
     */
    @Override
    public byte[] getCancellationInvoicePdfForUser(
        Long cancellationInvoiceId,
        String jwtSubject
    ) {
        CancellationInvoice ci = cancellationInvoiceRepo.findById(cancellationInvoiceId)
            .orElseThrow(() -> new RuntimeException("Cancellation invoice not found"));

        checkRightfulOwner(jwtSubject, ci.getOriginalInvoiceId());

        InvoicePdfData data = invoicePdfMapper.toCancellationPdfData(ci);
        return pdfGenerator.generateCancellationInvoicePdf(data);
    }

    /**
     * Checks that the invoice belongs to the authenticated user.
     *
     * @param principalName JWT subject (user identifier)
     * @param invoiceId invoice id
     * @throws AccessDeniedException if access is denied
     */
    @Override
    public void checkRightfulOwner(String principalName, Long invoiceId) {
        if (principalName == null || principalName.isBlank()) {
            throw new AccessDeniedException("Unauthenticated");
        }
        if (invoiceId == null) {
            throw new AccessDeniedException("Invoice id is missing");
        }

        User user = userRepository.findByEmail(principalName);
        if (user == null || user.getId() == null) {
            throw new AccessDeniedException("User not found for subject: " + principalName);
        }

        Invoice invoice = invoiceRepo.findById(invoiceId)
            .orElseThrow(() -> new AccessDeniedException("Invoice not found"));

        Long orderId = invoice.getOrderId();
        if (orderId == null) {
            throw new AccessDeniedException("Invoice has no orderId");
        }

        CheckoutSession session = checkoutSessionRepository.findCheckoutSessionById(orderId);
        if (session == null || session.getUser() == null || session.getUser().getId() == null) {
            throw new AccessDeniedException("Order not found for invoice");
        }

        if (!session.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("You do not have access to this invoice");
        }
    }
}
