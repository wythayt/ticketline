package ticketline.application.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ticketline.api.dto.invoice.InvoiceDTO;
import ticketline.api.mapper.InvoiceMapper;
import ticketline.api.mapper.InvoicePdfMapper;

import ticketline.application.InvoiceService;
import ticketline.application.PdfGeneratorService;

import ticketline.domain.model.invoice.Invoice;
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

    public InvoiceServiceImpl(
        InvoiceRepository invoiceRepo,
        InvoiceNumberGeneratorService invoiceNumberGenerator,
        PdfGeneratorService pdfGenerator,
        InvoiceMapper invoiceMapper,
        InvoicePdfMapper invoicePdfMapper
    ) {
        this.invoiceRepo = invoiceRepo;
        this.invoiceNumberGenerator = invoiceNumberGenerator;
        this.pdfGenerator = pdfGenerator;
        this.invoiceMapper = invoiceMapper;
        this.invoicePdfMapper = invoicePdfMapper;
    }

    /**
     * Creates a new invoice for the given order.
     * If an invoice already exists, reuse it as required.
     */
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
}
