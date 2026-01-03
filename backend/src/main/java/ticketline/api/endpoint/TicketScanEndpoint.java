package ticketline.api.endpoint;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ticketline.api.dto.TicketScanViewDto;
import ticketline.application.ticket.TicketScanService;

/**
 * REST controller for ticket scan views.
 */
@RestController
@RequestMapping("/scan")
public class TicketScanEndpoint{

    private final TicketScanService ticketScanService;

    public TicketScanEndpoint(TicketScanService ticketScanService) {
        this.ticketScanService = ticketScanService;
    }

    /**
     * Returns scan view data by ticket number.
     *
     * @param ticketNumber ticket number from QR
     * @return scan view dto
     */
    @GetMapping("/{ticketNumber}")
    public ResponseEntity<TicketScanViewDto> get(@PathVariable("ticketNumber") String ticketNumber) {
        return ResponseEntity.ok(ticketScanService.getScanView(ticketNumber));
    }
}
