package ticketline.application.invoice;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ticketline.api.dto.invoice.CancellationInvoiceDTO;
import ticketline.api.dto.invoice.InvoiceDTO;
import ticketline.api.mapper.CancellationInvoiceMapper;
import ticketline.api.mapper.InvoiceMapper;
import ticketline.api.mapper.InvoicePdfMapper;
import ticketline.domain.model.Performance;
import ticketline.domain.model.Ticket;
import ticketline.domain.model.invoice.CancellationInvoice;
import ticketline.domain.model.invoice.CancellationInvoiceItem;
import ticketline.domain.model.invoice.Invoice;
import ticketline.domain.model.invoice.InvoiceItem;
import ticketline.domain.repository.CancellationInvoiceRepository;
import ticketline.domain.repository.InvoiceRepository;
import ticketline.domain.repository.PerformanceRepository;
import ticketline.infrastructure.Types.VenueType;
import ticketline.infrastructure.pdf.dto.InvoicePdfData;
import ticketline.infrastructure.persistence.InvoiceNumberGeneratorService;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;

/**
 * Application service responsible for invoice creation and retrieval.
 *
 * Handles generation of invoices and cancellation invoices based on purchased tickets,
 * calculates VAT amounts, persists invoice data and produces PDF representations
 * used for email delivery after checkout.
 */
@Service
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceRepository invoiceRepo;
    private final CancellationInvoiceRepository cancellationInvoiceRepo;

    private final InvoiceNumberGeneratorService invoiceNumberGenerator;
    private final InvoicePdfGeneratorService pdfGenerator;

    private final InvoiceMapper invoiceMapper;
    private final InvoicePdfMapper invoicePdfMapper;
    private final CancellationInvoiceMapper cancellationInvoiceMapper;

    private final PerformanceRepository performanceRepository;

    private static final double VAT_RATE = 0.10;
    private static final DateTimeFormatter PERF_DT_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public InvoiceServiceImpl(
        InvoiceRepository invoiceRepo,
        InvoiceNumberGeneratorService invoiceNumberGenerator,
        InvoicePdfGeneratorService pdfGenerator,
        InvoiceMapper invoiceMapper,
        InvoicePdfMapper invoicePdfMapper,
        CancellationInvoiceRepository cancellationInvoiceRepo,
        CancellationInvoiceMapper cancellationInvoiceMapper,
        PerformanceRepository performanceRepository
    ) {
        this.invoiceRepo = invoiceRepo;
        this.invoiceNumberGenerator = invoiceNumberGenerator;
        this.pdfGenerator = pdfGenerator;
        this.invoiceMapper = invoiceMapper;
        this.invoicePdfMapper = invoicePdfMapper;
        this.cancellationInvoiceRepo = cancellationInvoiceRepo;
        this.cancellationInvoiceMapper = cancellationInvoiceMapper;
        this.performanceRepository = performanceRepository;
    }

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

        // cache performances to avoid hitting DB for every ticket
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

            // Snapshot fields (immutable in invoice)
            ii.setItemName(perf.getEvent().getTitle());

            // date + time
            var ldt = perf.getDate().atTime(perf.getTime());
            ii.setPerformanceDate(PERF_DT_FMT.format(ldt));

            ii.setVenue(perf.getVenue());
            ii.setCity(perf.getCity());

            // seat / sector
            if (t.getVenueType() == VenueType.SEATED) {
                ii.setSector("Seat");
                ii.setSeat("Row " + t.getRowNumber() + ", Seat " + t.getSeatNumber());
            } else if (t.getVenueType() == VenueType.SECTOR) {
                ii.setSector(t.getSectorName() != null ? t.getSectorName() : "Sector");
                ii.setSeat("-");
            } else { // STANDING
                ii.setSector("Standing");
                ii.setSeat("-");
            }

            // price breakdown (ticket price treated as gross)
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

    private double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }


    @Override
    public InvoiceDTO getInvoice(Long invoiceId) {
        Invoice invoice = invoiceRepo.findById(invoiceId)
            .orElseThrow(() -> new RuntimeException("Invoice not found"));
        return invoiceMapper.toDto(invoice);
    }

    @Override
    public List<InvoiceDTO> getInvoicesByOrderId(Long orderId) {
        return invoiceRepo.findAllByOrderId(orderId)
            .stream()
            .map(invoiceMapper::toDto)
            .toList();
    }

    @Override
    public byte[] getInvoicePdf(Long invoiceId) {
        Invoice invoice = invoiceRepo.findById(invoiceId)
            .orElseThrow(() -> new RuntimeException("Invoice not found"));

        InvoicePdfData data = invoicePdfMapper.toPdfData(invoice);
        return pdfGenerator.generateInvoicePdf(data);
    }

    @Override
    public void checkRightfulOwner(Long userId, Long invoiceId) {
        // TODO: validate invoice belongs to user (если добавишь связь invoice->user или order->user)
    }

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

        double refundGross = items.stream().mapToDouble(CancellationInvoiceItem::getPriceGross).sum();
        double refundVat = items.stream().mapToDouble(CancellationInvoiceItem::getPriceVat).sum();

        ci.setTotalRefundAmount(refundGross);
        ci.setVatRefundAmount(refundVat);

        cancellationInvoiceRepo.save(ci);

        return cancellationInvoiceMapper.toDto(ci);
    }

    @Override
    public byte[] getCancellationInvoicePdf(Long cancellationInvoiceId) {

        CancellationInvoice ci = cancellationInvoiceRepo.findById(cancellationInvoiceId)
            .orElseThrow(() -> new RuntimeException("Cancellation invoice not found"));

        InvoicePdfData data = invoicePdfMapper.toCancellationPdfData(ci);
        return pdfGenerator.generateCancellationInvoicePdf(data);
    }
}
