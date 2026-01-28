package ticketline.application.email;

/**
 * Value object representing a file attachment for an outgoing email.
 */
public class EmailAttachment {

    private final String filename;
    private final byte[] content;
    private final String contentType;

    /**
     * Creates a new email attachment.
     *
     * @param filename attachment file name
     * @param content attachment content as bytes
     * @param contentType MIME type of the attachment
     * @throws IllegalArgumentException if any argument is null, blank, or empty
     */
    public EmailAttachment(String filename, byte[] content, String contentType) {
        if (filename == null || filename.isBlank()) {
            throw new IllegalArgumentException("filename is required");
        }
        if (content == null || content.length == 0) {
            throw new IllegalArgumentException("content is required");
        }
        if (contentType == null || contentType.isBlank()) {
            throw new IllegalArgumentException("contentType is required");
        }
        this.filename = filename;
        this.content = content;
        this.contentType = contentType;
    }

    public String getFilename() {
        return filename;
    }

    public byte[] getContent() {
        return content;
    }

    public String getContentType() {
        return contentType;
    }
}
