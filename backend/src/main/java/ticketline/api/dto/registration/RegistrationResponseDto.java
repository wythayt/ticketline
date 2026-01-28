package ticketline.api.dto.registration;

public class RegistrationResponseDto {
    private Long id;
    private String message;

    public RegistrationResponseDto() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
