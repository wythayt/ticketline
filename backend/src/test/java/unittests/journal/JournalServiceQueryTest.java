package unittests.journal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ticketline.api.dto.JournalTicketDto;
import ticketline.api.mapper.JournalMapper;
import ticketline.application.event.EventService;
import ticketline.application.MerchService;
import ticketline.application.SeatMapService;
import ticketline.application.impl.JournalServiceImpl;
import ticketline.application.invoice.InvoiceService;
import ticketline.domain.model.TicketInfo;
import ticketline.domain.repository.CheckoutSessionRepository;
import ticketline.domain.repository.JournalRepository;
import ticketline.domain.repository.SeatmapSeatJpaRepository;
import ticketline.domain.repository.SeatmapSectorJpaRepository;
import ticketline.domain.repository.UserRepository;
import ticketline.infrastructure.Types.JournalItemType;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

class JournalServiceQueryTest {

    private JournalMapper journalMapper;
    private JournalRepository journalRepository;
    private CheckoutSessionRepository checkoutSessionRepository;
    private JournalServiceImpl service;

    @BeforeEach
    void setup() {
        journalMapper = mock(JournalMapper.class);
        journalRepository = mock(JournalRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        SeatMapService seatMapService = mock(SeatMapService.class);
        InvoiceService invoiceService = mock(InvoiceService.class);
        checkoutSessionRepository = mock(CheckoutSessionRepository.class);
        MerchService merchService = mock(MerchService.class);
        SeatmapSeatJpaRepository seatmapSeatJpaRepository = mock(SeatmapSeatJpaRepository.class);
        SeatmapSectorJpaRepository seatmapSectorJpaRepository = mock(SeatmapSectorJpaRepository.class);
        EventService eventService = mock(EventService.class);
        service = new JournalServiceImpl(
            journalMapper,
            journalRepository,
            userRepository,
            seatMapService,
            invoiceService,
            checkoutSessionRepository,
            merchService,
            seatmapSeatJpaRepository,
            seatmapSectorJpaRepository,
            eventService
        );
    }

    @Test
    void getAllPurchasedTickets_mapsDtos() {
        long userId = 9L;
        TicketInfo ticket1 = mock(TicketInfo.class);
        TicketInfo ticket2 = mock(TicketInfo.class);
        JournalTicketDto dto1 = new JournalTicketDto(1L, "A", "P", "D", 10.0, 1, List.of(), "C", "T");
        JournalTicketDto dto2 = new JournalTicketDto(2L, "B", "P", "D", 15.0, 2, List.of(), "C", "T");

        when(journalRepository.findAllByUser_IdAndType(userId, JournalItemType.PURCHASED))
            .thenReturn(List.of(ticket1, ticket2));
        when(journalMapper.ticketInfoToDto(ticket1)).thenReturn(dto1);
        when(journalMapper.ticketInfoToDto(ticket2)).thenReturn(dto2);

        List<JournalTicketDto> result = service.getAllPurchasedTickets(userId);

        assertEquals(List.of(dto1, dto2), result);
    }

    @Test
    void getAllCanceledTickets_mapsDtos() {
        long userId = 9L;
        TicketInfo ticket = mock(TicketInfo.class);
        JournalTicketDto dto = new JournalTicketDto(1L, "A", "P", "D", 10.0, 1, List.of(), "C", "T");

        when(journalRepository.findAllByUser_IdAndType(userId, JournalItemType.CANCELED))
            .thenReturn(List.of(ticket));
        when(journalMapper.ticketInfoToDto(ticket)).thenReturn(dto);

        List<JournalTicketDto> result = service.getAllCanceledTickets(userId);

        assertEquals(List.of(dto), result);
    }

    @Test
    void getAllPastTickets_mapsDtos() {
        long userId = 9L;
        TicketInfo ticket = mock(TicketInfo.class);
        JournalTicketDto dto = new JournalTicketDto(1L, "A", "P", "D", 10.0, 1, List.of(), "C", "T");

        when(journalRepository.findAllByUser_IdAndType(userId, JournalItemType.PAST))
            .thenReturn(List.of(ticket));
        when(journalMapper.ticketInfoToDto(ticket)).thenReturn(dto);

        List<JournalTicketDto> result = service.getAllPastTickets(userId);

        assertEquals(List.of(dto), result);
    }

    @Test
    void getAllReservedTickets_filtersHiddenTicketIds() {
        long userId = 9L;
        TicketInfo hiddenTicket = mock(TicketInfo.class);
        TicketInfo visibleTicket = mock(TicketInfo.class);
        JournalTicketDto dto = new JournalTicketDto(2L, "B", "P", "D", 15.0, 2, List.of(), "C", "T");

        when(hiddenTicket.getId()).thenReturn(1L);
        when(visibleTicket.getId()).thenReturn(2L);
        when(checkoutSessionRepository.findOpenReservationTicketIdsByUserId(userId)).thenReturn(List.of(1L));
        when(journalRepository.findAllByUser_IdAndType(userId, JournalItemType.RESERVATION))
            .thenReturn(List.of(hiddenTicket, visibleTicket));
        when(journalMapper.ticketInfoToDto(visibleTicket)).thenReturn(dto);

        List<JournalTicketDto> result = service.getAllReservedTickets(userId);

        assertEquals(List.of(dto), result);
        verify(journalMapper, never()).ticketInfoToDto(hiddenTicket);
        verify(journalMapper).ticketInfoToDto(visibleTicket);
    }

    @Test
    void getReceiptId_returnsZeroWhenMissing() {
        long ticketId = 77L;
        when(journalRepository.findReceiptIdById(ticketId)).thenReturn(null);

        long result = service.getReceiptId(ticketId);

        assertEquals(0L, result);
    }

    @Test
    void getTicketInfo_returnsRepositoryValue() {
        TicketInfo ticket = mock(TicketInfo.class);
        when(journalRepository.findTicketInfoById(9L)).thenReturn(ticket);

        TicketInfo result = service.getTicketInfo(9L);

        assertSame(ticket, result);
    }
}
