package ticketline.application.pdf;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import ticketline.api.dto.TicketQrPayloadDto;
import ticketline.application.ticket.TicketQrService;
import ticketline.domain.model.Performance;
import ticketline.domain.model.Ticket;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Maps domain tickets and performance data into {@link TicketPdfModel}
 * used for PDF rendering.
 *
 * Generates QR code PNG bytes by encoding ticket payload (JSON).
 */
@Component
public class TicketPdfMapper {

    private final TicketQrService qrService;
    private final ObjectMapper objectMapper;

    public TicketPdfMapper(TicketQrService qrService, ObjectMapper objectMapper) {
        this.qrService = qrService;
        this.objectMapper = objectMapper;
    }

    public TicketPdfModel fromTickets(Performance performance, List<Ticket> tickets) {
        return new TicketPdfModel(
            performance.getEvent().getTitle(),
            toDateTime(performance),
            performance.getVenue(),
            tickets.stream().map(t -> toLine(performance, t)).toList()
        );
    }

    private LocalDateTime toDateTime(Performance performance) {
        return LocalDateTime.of(performance.getDate(), performance.getTime());
    }

    private TicketPdfModel.TicketLine toLine(Performance performance, Ticket ticket) {
        String place = buildPlace(ticket);

        // 1) payload (raw data)
        TicketQrPayloadDto payload = new TicketQrPayloadDto(
            ticket.getTicketNumber(),
            performance.getEvent().getTitle(),
            toDateTime(performance).toString(), // ISO-8601
            performance.getVenue(),
            place
        );

        // 2) JSON string
        String json = toJson(payload);

        // 3) QR PNG
        byte[] qrPngBytes = qrService.generateQrPng(json);

        return new TicketPdfModel.TicketLine(
            ticket.getTicketNumber(),
            place,
            1,
            BigDecimal.valueOf(ticket.getPrice()),
            qrPngBytes
        );
    }

    private String toJson(TicketQrPayloadDto payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize QR payload", e);
        }
    }

    private String buildPlace(Ticket ticket) {
        Integer row = ticket.getRowNumber();
        Integer seat = ticket.getSeatNumber();
        String sector = ticket.getSectorName();

        if (row != null && seat != null) {
            return "Row " + row + ", Seat " + seat;
        }

        if (sector != null && !sector.isBlank()) {
            if (seat != null) return sector + " - Seat " + seat;
            return sector;
        }

        if (ticket.getVenueType() != null && "STANDING".equals(ticket.getVenueType().name())) {
            return "Standing";
        }

        return "—";
    }
}
