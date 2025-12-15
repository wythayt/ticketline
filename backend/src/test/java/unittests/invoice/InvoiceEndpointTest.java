package unittests.invoice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import ticketline.api.dto.invoice.CancellationInvoiceDTO;
import ticketline.api.dto.invoice.InvoiceDTO;
import ticketline.api.endpoint.InvoiceEndpoint;
import ticketline.application.invoice.InvoiceService;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class InvoiceEndpointTest {

    private MockMvc mockMvc;
    private InvoiceService invoiceService;

    @BeforeEach
    void setup() {
        invoiceService = Mockito.mock(InvoiceService.class);
        mockMvc = MockMvcBuilders
            .standaloneSetup(new InvoiceEndpoint(invoiceService))
            .build();
    }


    // POST /api/invoice/{orderId}
    @Test
    void createInvoice_returnsInvoiceDTO_and_callsService() throws Exception {

        InvoiceDTO dto = new InvoiceDTO();
        dto.invoiceId = 10L;
        dto.invoiceNumber = "INV-2025-000001";

        when(invoiceService.createInvoice(anyLong(), anyString()))
            .thenReturn(dto);

        mockMvc.perform(post("/api/invoice/5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.invoiceId").value(10))
            .andExpect(jsonPath("$.invoiceNumber").value("INV-2025-000001"));

        verify(invoiceService, times(1))
            .createInvoice(5L, "TEMP CUSTOMER");
    }

    // GET /api/invoice/{invoiceId}
    @Test
    void getInvoice_returnsInvoiceDTO_and_callsService() throws Exception {

        InvoiceDTO dto = new InvoiceDTO();
        dto.invoiceId = 7L;
        dto.invoiceNumber = "INV-2025-000123";

        when(invoiceService.getInvoice(7L)).thenReturn(dto);

        mockMvc.perform(get("/api/invoice/7"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.invoiceId").value(7))
            .andExpect(jsonPath("$.invoiceNumber").value("INV-2025-000123"));

        verify(invoiceService, times(1)).getInvoice(7L);
    }


    // GET /api/invoice/{invoiceId}/pdf
    @Test
    void getInvoicePdf_returnsPdfBytes_and_callsService() throws Exception {

        byte[] pdfBytes = new byte[]{1, 2, 3};

        when(invoiceService.getInvoicePdf(5L)).thenReturn(pdfBytes);

        mockMvc.perform(get("/api/invoice/5/pdf"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_PDF))
            .andExpect(content().bytes(pdfBytes));

        verify(invoiceService, times(1)).getInvoicePdf(5L);
    }

    // POST /api/invoice/{invoiceId}/cancel
    @Test
    void createCancellationInvoice_returnsDto_and_callsService() throws Exception {

        CancellationInvoiceDTO dto = new CancellationInvoiceDTO();
        dto.cancellationInvoiceId = 99L;
        dto.cancellationInvoiceNumber = "CIN-2025-000003";

        when(invoiceService.createCancellationInvoice(10L))
            .thenReturn(dto);

        mockMvc.perform(post("/api/invoice/10/cancel"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.cancellationInvoiceId").value(99))
            .andExpect(jsonPath("$.cancellationInvoiceNumber").value("CIN-2025-000003"));

        verify(invoiceService, times(1)).createCancellationInvoice(10L);
    }

    // GET /api/invoice/cancellation/{id}/pdf
    @Test
    void getCancellationPdf_returnsPdfBytes_and_callsService() throws Exception {

        byte[] pdfBytes = new byte[]{9, 9, 9};

        when(invoiceService.getCancellationInvoicePdf(55L))
            .thenReturn(pdfBytes);

        mockMvc.perform(get("/api/invoice/cancellation/55/pdf"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_PDF))
            .andExpect(content().bytes(pdfBytes));

        verify(invoiceService, times(1)).getCancellationInvoicePdf(55L);
    }


}
