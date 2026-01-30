package unittests.journal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.*;
import ticketline.api.dto.JournalTicketDto;
import ticketline.api.mapper.JournalMapper;
import ticketline.application.MerchService;
import ticketline.application.SeatMapService;
import ticketline.application.event.EventService;
import ticketline.application.impl.JournalServiceImpl;
import ticketline.application.invoice.InvoiceService;
import ticketline.domain.model.TicketInfo;
import ticketline.domain.repository.*;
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
        Pageable pageable = PageRequest.of(0, 10);

        TicketInfo ticket1 = mock(TicketInfo.class);
        TicketInfo ticket2 = mock(TicketInfo.class);

        JournalTicketDto dto1 = new JournalTicketDto(1L, "A", "P", "D", 10.0, 1, List.of(), "C", "T");
        JournalTicketDto dto2 = new JournalTicketDto(2L, "B", "P", "D", 15.0, 2, List.of(), "C", "T");

        Page<TicketInfo> repoPage = new PageImpl<>(List.of(ticket1, ticket2), pageable, 2);

        when(journalRepository.findAllByUser_IdAndType(userId, JournalItemType.PURCHASED, pageable))
            .thenReturn(repoPage);
        when(journalMapper.ticketInfoToDto(ticket1)).thenReturn(dto1);
        when(journalMapper.ticketInfoToDto(ticket2)).thenReturn(dto2);

        Page<JournalTicketDto> result = service.getAllPurchasedTickets(userId, pageable);

        assertEquals(List.of(dto1, dto2), result.getContent());
        assertEquals(2, result.getTotalElements());
        assertEquals(1, result.getTotalPages());
        assertEquals(0, result.getNumber());
        assertEquals(10, result.getSize());
    }

    @Test
    void getAllCanceledTickets_mapsDtos() {
        long userId = 9L;
        Pageable pageable = PageRequest.of(0, 10);

        TicketInfo ticket = mock(TicketInfo.class);
        JournalTicketDto dto = new JournalTicketDto(1L, "A", "P", "D", 10.0, 1, List.of(), "C", "T");

        Page<TicketInfo> repoPage = new PageImpl<>(List.of(ticket), pageable, 1);

        when(journalRepository.findAllByUser_IdAndType(userId, JournalItemType.CANCELED, pageable))
            .thenReturn(repoPage);
        when(journalMapper.ticketInfoToDto(ticket)).thenReturn(dto);

        Page<JournalTicketDto> result = service.getAllCanceledTickets(userId, pageable);

        assertEquals(List.of(dto), result.getContent());
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getTotalPages());
    }

    @Test
    void getAllPastTickets_mapsDtos() {
        long userId = 9L;
        Pageable pageable = PageRequest.of(0, 10);

        TicketInfo ticket = mock(TicketInfo.class);
        JournalTicketDto dto = new JournalTicketDto(1L, "A", "P", "D", 10.0, 1, List.of(), "C", "T");

        Page<TicketInfo> repoPage = new PageImpl<>(List.of(ticket), pageable, 1);

        when(journalRepository.findAllByUser_IdAndType(userId, JournalItemType.PAST, pageable))
            .thenReturn(repoPage);
        when(journalMapper.ticketInfoToDto(ticket)).thenReturn(dto);

        Page<JournalTicketDto> result = service.getAllPastTickets(userId, pageable);

        assertEquals(List.of(dto), result.getContent());
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getTotalPages());
    }

    @Test
    void getAllReservedTickets_excludesHiddenTicketIds_usingRepositoryFilter() {
        long userId = 9L;
        Pageable pageable = PageRequest.of(0, 10);

        TicketInfo visibleTicket = mock(TicketInfo.class);
        JournalTicketDto dto = new JournalTicketDto(2L, "B", "P", "D", 15.0, 2, List.of(), "C", "T");

        when(checkoutSessionRepository.findOpenReservationTicketIdsByUserId(userId))
            .thenReturn(List.of(1L));

        Page<TicketInfo> repoPage = new PageImpl<>(List.of(visibleTicket), pageable, 1);

        when(journalRepository.findAllByUser_IdAndTypeAndIdNotIn(
            eq(userId),
            eq(JournalItemType.RESERVATION),
            eq(List.of(1L)),
            eq(pageable)
        )).thenReturn(repoPage);

        when(journalMapper.ticketInfoToDto(visibleTicket)).thenReturn(dto);

        Page<JournalTicketDto> result = service.getAllReservedTickets(userId, pageable);

        assertEquals(List.of(dto), result.getContent());
        verify(journalRepository, never()).findAllByUser_IdAndType(userId, JournalItemType.RESERVATION, pageable);
        verify(journalMapper).ticketInfoToDto(visibleTicket);
    }

    @Test
    void getAllReservedTickets_withoutHiddenTicketIds_usesDefaultQuery() {
        long userId = 9L;
        Pageable pageable = PageRequest.of(0, 10);

        TicketInfo ticket = mock(TicketInfo.class);
        JournalTicketDto dto = new JournalTicketDto(2L, "B", "P", "D", 15.0, 2, List.of(), "C", "T");

        when(checkoutSessionRepository.findOpenReservationTicketIdsByUserId(userId))
            .thenReturn(List.of());

        Page<TicketInfo> repoPage = new PageImpl<>(List.of(ticket), pageable, 1);

        when(journalRepository.findAllByUser_IdAndType(userId, JournalItemType.RESERVATION, pageable))
            .thenReturn(repoPage);

        when(journalMapper.ticketInfoToDto(ticket)).thenReturn(dto);

        Page<JournalTicketDto> result = service.getAllReservedTickets(userId, pageable);

        assertEquals(List.of(dto), result.getContent());
        verify(journalRepository, never()).findAllByUser_IdAndTypeAndIdNotIn(any(), any(), any(), any());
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
