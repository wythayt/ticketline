package unittests.invoice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;
import ticketline.api.dto.invoice.CancellationInvoiceDTO;
import ticketline.api.dto.invoice.InvoiceDTO;
import ticketline.api.endpoint.InvoiceEndpoint;
import ticketline.application.invoice.InvoiceService;

import java.time.Instant;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class InvoiceEndpointTest {

    private MockMvc mockMvc;
    private InvoiceService invoiceService;

    private final String username = "user@test.com";

    @BeforeEach
    void setup() {
        invoiceService = Mockito.mock(InvoiceService.class);
        mockMvc = MockMvcBuilders
            .standaloneSetup(new InvoiceEndpoint(invoiceService))
            .build();
    }

    private Authentication auth() {
        return new UsernamePasswordAuthenticationToken(username, "N/A");
    }

    @Test
    void getInvoice_returnsInvoiceDTO_and_callsService() throws Exception {

        InvoiceDTO dto = new InvoiceDTO(
            7L,
            "INV-2025-000123",
            null,              // orderId
            Instant.now(),     // createdAt
            0.0,               // totalAmount
            0.0,               // vatAmount
            null,              // customerInfo
            null,              // sellerInfo
            List.of()          // items
        );

        when(invoiceService.getInvoiceForUser(7L, username)).thenReturn(dto);

        mockMvc.perform(get("/api/invoice/7").principal(auth()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.invoiceId").value(7))
            .andExpect(jsonPath("$.invoiceNumber").value("INV-2025-000123"));

        verify(invoiceService, times(1)).getInvoiceForUser(7L, username);
        verifyNoMoreInteractions(invoiceService);
    }

    @Test
    void getInvoicePdf_returnsPdfBytes_and_callsService() throws Exception {

        byte[] pdfBytes = new byte[]{1, 2, 3};

        when(invoiceService.getInvoicePdfForUser(5L, username)).thenReturn(pdfBytes);

        mockMvc.perform(get("/api/invoice/5/pdf").principal(auth()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_PDF))
            .andExpect(content().bytes(pdfBytes))
            .andExpect(header().string("Content-Disposition", "attachment; filename=\"invoice-5.pdf\""));

        verify(invoiceService, times(1)).getInvoicePdfForUser(5L, username);
        verifyNoMoreInteractions(invoiceService);
    }

    @Test
    void createCancellationInvoice_returnsDto_and_callsService() throws Exception {

        CancellationInvoiceDTO dto = new CancellationInvoiceDTO(
            99L,                // cancellationInvoiceId
            "CIN-2025-000003",  // cancellationInvoiceNumber
            null,               // originalInvoiceId
            null,               // originalInvoiceNumber
            Instant.now(),      // createdAt
            0.0,                // totalRefundAmount
            0.0,                // vatRefundAmount
            null,               // customerInfo
            null,               // sellerInfo
            List.of()           // items
        );

        when(invoiceService.createCancellationInvoiceForUser(10L, username)).thenReturn(dto);

        mockMvc.perform(post("/api/invoice/10/cancel").principal(auth()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.cancellationInvoiceId").value(99))
            .andExpect(jsonPath("$.cancellationInvoiceNumber").value("CIN-2025-000003"));

        verify(invoiceService, times(1)).createCancellationInvoiceForUser(10L, username);
        verifyNoMoreInteractions(invoiceService);
    }

    @Test
    void getCancellationPdf_returnsPdfBytes_and_callsService() throws Exception {

        byte[] pdfBytes = new byte[]{9, 9, 9};

        when(invoiceService.getCancellationInvoicePdfForUser(55L, username)).thenReturn(pdfBytes);

        mockMvc.perform(get("/api/invoice/cancellation/55/pdf").principal(auth()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_PDF))
            .andExpect(content().bytes(pdfBytes))
            .andExpect(header().string(
                "Content-Disposition",
                "attachment; filename=\"cancellation-invoice-55.pdf\""
            ));

        verify(invoiceService, times(1)).getCancellationInvoicePdfForUser(55L, username);
        verifyNoMoreInteractions(invoiceService);
    }

    @Test
    void getInvoice_returns404_whenInvoiceNotFound() throws Exception {
        when(invoiceService.getInvoiceForUser(999L, username))
            .thenThrow(new ResponseStatusException(NOT_FOUND, "Invoice not found"));

        mockMvc.perform(get("/api/invoice/999").principal(auth()))
            .andExpect(status().isNotFound());

        verify(invoiceService, times(1)).getInvoiceForUser(999L, username);
        verifyNoMoreInteractions(invoiceService);
    }

    @Test
    void getInvoicePdf_returns404_whenInvoiceNotFound() throws Exception {
        when(invoiceService.getInvoicePdfForUser(999L, username))
            .thenThrow(new ResponseStatusException(NOT_FOUND, "Invoice PDF not found"));

        mockMvc.perform(get("/api/invoice/999/pdf").principal(auth()))
            .andExpect(status().isNotFound());

        verify(invoiceService, times(1)).getInvoicePdfForUser(999L, username);
        verifyNoMoreInteractions(invoiceService);
    }
}
