package ticketline.infrastructure.storage.enums;

public enum EImageType {
    JPG("image/jpeg"),
    PNG("image/png");

    private final String mimeType;

    EImageType(String mimeType) {
        this.mimeType = mimeType;
    }

    public String mimeType() {
        return mimeType;
    }
}
