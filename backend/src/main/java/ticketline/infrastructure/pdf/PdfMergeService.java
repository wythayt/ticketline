package ticketline.infrastructure.pdf;

import com.lowagie.text.Document;
import com.lowagie.text.pdf.PdfCopy;
import com.lowagie.text.pdf.PdfImportedPage;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.List;

@Service
public class PdfMergeService {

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
