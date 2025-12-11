package ticketline.application.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ticketline.api.dto.invoice.CancellationInvoiceDTO;
import ticketline.api.dto.invoice.InvoiceDTO;
import ticketline.api.mapper.CancellationInvoiceMapper;
import ticketline.api.mapper.InvoiceMapper;
import ticketline.api.mapper.InvoicePdfMapper;

import ticketline.application.InvoiceService;
import ticketline.application.PdfGeneratorService;

import ticketline.domain.model.invoice.CancellationInvoice;
import ticketline.domain.model.invoice.CancellationInvoiceItem;
import ticketline.domain.model.invoice.Invoice;
import ticketline.domain.repository.CancellationInvoiceRepository;
import ticketline.domain.repository.InvoiceRepository;

import ticketline.infrastructure.persistence.InvoiceNumberGeneratorService;
import ticketline.infrastructure.pdf.dto.InvoicePdfData;

import java.time.Instant;
import java.util.List;

@Service
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceRepository invoiceRepo;
    private final InvoiceNumberGeneratorService invoiceNumberGenerator;
    private final PdfGeneratorService pdfGenerator;

    private final InvoiceMapper invoiceMapper;
    private final InvoicePdfMapper invoicePdfMapper;

    private final CancellationInvoiceRepository cancellationInvoiceRepo;
    private final CancellationInvoiceMapper cancellationInvoiceMapper;

    public InvoiceServiceImpl(
        InvoiceRepository invoiceRepo,
        InvoiceNumberGeneratorService invoiceNumberGenerator,
        PdfGeneratorService pdfGenerator,
        InvoiceMapper invoiceMapper,
        InvoicePdfMapper invoicePdfMapper,
        CancellationInvoiceRepository cancellationInvoiceRepo,
        CancellationInvoiceMapper cancellationInvoiceMapper
    ) {
        this.invoiceRepo = invoiceRepo;
        this.invoiceNumberGenerator = invoiceNumberGenerator;
        this.pdfGenerator = pdfGenerator;
        this.invoiceMapper = invoiceMapper;
        this.invoicePdfMapper = invoicePdfMapper;
        this.cancellationInvoiceRepo = cancellationInvoiceRepo;
        this.cancellationInvoiceMapper = cancellationInvoiceMapper;
    }


    @Override
    @Transactional
    public InvoiceDTO createInvoice(Long orderId, String customerInfo) {

        // Reuse existing invoice if one already exists for this order
        var existing = invoiceRepo.findFirstByOrderId(orderId);
        if (existing.isPresent()) {
            return invoiceMapper.toDto(existing.get());
        }

        // TODO (Issue 5): Load purchased tickets from OrderService
        // TODO (Issue 5): Build InvoiceItem list based on purchased seats

        Invoice invoice = new Invoice();
        invoice.setOrderId(orderId);
        invoice.setCreatedAt(Instant.now());
        invoice.setCustomerInfo(customerInfo);
        invoice.setSellerInfo("TicketLine GmbH — Austria");

        // Generate unique invoice number (must be reused if invoice already exists)
        invoice.setInvoiceNumber(invoiceNumberGenerator.generateInvoiceNumber());

        // Items will be added in Issue 5
        invoice.setItems(List.of());

        Invoice saved = invoiceRepo.save(invoice);
        return invoiceMapper.toDto(saved);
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
        // TODO (Issue 5): validate invoice belongs to the requesting user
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
        // check if already cancelled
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

        // generate cancellation number
        ci.setCancellationInvoiceNumber(
            invoiceNumberGenerator.generateCancellationInvoiceNumber()
        );

        // reverse items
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

        // totals
        double refundGross = items.stream().mapToDouble(i -> i.getPriceGross()).sum();
        double refundVat   = items.stream().mapToDouble(i -> i.getPriceVat()).sum();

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
