package ticketline.api.endpoint;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import ticketline.application.pdf.TicketPdfService;
import ticketline.domain.model.Performance;
import ticketline.domain.model.Ticket;
import ticketline.domain.model.User;
import ticketline.domain.repository.PerformanceRepository;
import ticketline.domain.repository.TicketRepository;
import ticketline.domain.repository.UserRepository;
import ticketline.infrastructure.exception.unchecked.NotFoundException;
import ticketline.infrastructure.pdf.PdfMergeService;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * REST endpoint for downloading merged ticket PDFs for a given checkout.
 *
 * Only authenticated users may access their tickets. Ownership is verified
 * by filtering tickets via (userId, orderId).
 */
@RestController
@RequestMapping("/api/tickets")
public class TicketPdfEndpoint {

    private final TicketRepository ticketRepository;
    private final PerformanceRepository performanceRepository;
    private final TicketPdfService ticketPdfService;
    private final PdfMergeService pdfMergeService;
    private final UserRepository userRepository;

    public TicketPdfEndpoint(
        TicketRepository ticketRepository,
        PerformanceRepository performanceRepository,
        TicketPdfService ticketPdfService,
        PdfMergeService pdfMergeService,
        UserRepository userRepository
    ) {
        this.ticketRepository = ticketRepository;
        this.performanceRepository = performanceRepository;
        this.ticketPdfService = ticketPdfService;
        this.pdfMergeService = pdfMergeService;
        this.userRepository = userRepository;
    }

    /**
     * Returns a merged PDF of all tickets belonging to the authenticated user
     * for a given checkout (order).
     *
     * @param checkoutId id of the checkout/order
     * @return merged ticket PDF file
     */
    @GetMapping("/checkout/{checkoutId}/pdf")
    public ResponseEntity<Resource> downloadTickets(@PathVariable Long checkoutId) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String principalName = auth != null ? auth.getName() : null;

        if (principalName == null) {
            throw new AccessDeniedException("Unauthenticated user");
        }

        User user = userRepository.findByEmail(principalName);
        if (user == null || user.getId() == null) {
            throw new AccessDeniedException("User not found for principal: " + principalName);
        }

        // Load tickets for (userId, checkoutId). This implicitly enforces ownership.
        List<Ticket> tickets =
            ticketRepository.findAllByUserIdAndOrderId(user.getId(), checkoutId);

        if (tickets.isEmpty()) {
            throw new NotFoundException("No tickets found for checkout id: " + checkoutId);
        }

        // Group tickets per performance to render one PDF per performance
        Map<Long, List<Ticket>> byPerformance = tickets.stream()
            .collect(Collectors.groupingBy(Ticket::getPerformanceId));

        List<byte[]> pdfs = new ArrayList<>();

        for (var entry : byPerformance.entrySet()) {
            Long performanceId = entry.getKey();
            List<Ticket> perfTickets = entry.getValue();

            Performance performance = performanceRepository.findByPerformanceId(performanceId);
            if (performance == null) {
                throw new IllegalStateException("Performance not found: " + performanceId);
            }

            byte[] pdf = ticketPdfService.generate(performance, perfTickets);
            pdfs.add(pdf);
        }

        byte[] merged = pdfMergeService.merge(pdfs);
        ByteArrayResource resource = new ByteArrayResource(merged);

        String filename = "tickets-" + checkoutId + ".pdf";

        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF)
            .header(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"" + filename + "\"")
            .body(resource);
    }
}
