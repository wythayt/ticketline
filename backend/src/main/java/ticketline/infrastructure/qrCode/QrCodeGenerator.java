package ticketline.infrastructure.qrCode;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Generates QR codes as PNG byte arrays using ZXing.
 *
 * This is an infrastructure utility component. It does not know anything about
 * ticket domain objects and only encodes provided text.
 */
@Component
public class QrCodeGenerator {

    /**
     * Encodes given text into a QR code PNG image.
     *
     * @param text   payload text to encode
     * @param sizePx image size in pixels (width and height)
     * @return PNG bytes representing the QR code
     * @throws IllegalStateException if QR generation fails
     */
    public byte[] toPngBytes(String text, int sizePx) {
        try {
            BitMatrix matrix = new MultiFormatWriter().encode(
                new String(text.getBytes(StandardCharsets.UTF_8), StandardCharsets.UTF_8),
                BarcodeFormat.QR_CODE,
                sizePx,
                sizePx
            );

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", out);
            return out.toByteArray();

        } catch (Exception e) {
            throw new IllegalStateException("Failed to generate QR", e);
        }
    }
}
