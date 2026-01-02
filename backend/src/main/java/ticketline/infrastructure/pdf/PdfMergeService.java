package ticketline.infrastructure.pdf;

import com.lowagie.text.Document;
import com.lowagie.text.pdf.PdfCopy;
import com.lowagie.text.pdf.PdfImportedPage;
import com.lowagie.text.pdf.PdfReader;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.List;

/**
 * Merges multiple PDF byte arrays into a single PDF.
 *
 * PDFs are appended in the given order; all pages are copied as-is.
 */
@Service
public class PdfMergeService {

    /**
     * Merges a list of PDFs into one PDF.
     *
     * @param pdfs list of PDF byte arrays in merge order
     * @return merged PDF bytes, or empty array if input is null/empty
     * @throws RuntimeException if PDF reading or merging fails
     */
    public byte[] merge(List<byte[]> pdfs) {
        if (pdfs == null || pdfs.isEmpty()) return new byte[0];
        if (pdfs.size() == 1) return pdfs.get(0);

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document();
            PdfCopy copy = new PdfCopy(document, out);
            document.open();

            for (byte[] pdf : pdfs) {
                if (pdf == null || pdf.length == 0) continue;

                try (PdfReader reader = new PdfReader(pdf)) {
                    int pages = reader.getNumberOfPages();
                    for (int i = 1; i <= pages; i++) {
                        PdfImportedPage page = copy.getImportedPage(reader, i);
                        copy.addPage(page);
                    }
                    copy.freeReader(reader);
                }
            }

            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to merge PDFs", e);
        }
    }
}
