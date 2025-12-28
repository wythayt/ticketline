package ticketline.infrastructure.pdf;

import com.lowagie.text.Document;
import com.lowagie.text.pdf.PdfCopy;
import com.lowagie.text.pdf.PdfImportedPage;
import com.lowagie.text.pdf.PdfReader;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.List;

/**
 * Utility service for merging multiple PDF byte arrays into a single PDF.
 * <p>
 * Preserves page order: PDFs are appended in the order provided, and all pages of each PDF are copied.
 */
@Service
public class PdfMergeService {

    /**
     * Merges a list of PDFs into one PDF.
     *
     * @param pdfs list of PDF byte arrays in the desired merge order
     * @return merged PDF bytes; returns empty array if input is {@code null} or empty
     * @throws RuntimeException if reading or merging fails
     */
    public byte[] merge(List<byte[]> pdfs) {
        if (pdfs == null || pdfs.isEmpty()) return new byte[0];
        if (pdfs.size() == 1) return pdfs.getFirst();

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document();
            PdfCopy copy = new PdfCopy(document, out);
            document.open();

            for (byte[] pdf : pdfs) {
                PdfReader reader = new PdfReader(pdf);
                int n = reader.getNumberOfPages();
                for (int i = 1; i <= n; i++) {
                    PdfImportedPage page = copy.getImportedPage(reader, i);
                    copy.addPage(page);
                }
                copy.freeReader(reader);
                reader.close();
            }

            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to merge PDFs", e);
        }
    }
}
