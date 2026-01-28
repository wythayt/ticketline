package ticketline.api.dto.user_account;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class BillingAddressDto {

    @NotBlank
    @Size(max = 255)
    private String line1;

    @Size(max = 255)
    private String line2;

    @NotBlank
    @Size(max = 120)
    private String city;

    @NotBlank
    @Size(max = 32)
    private String postalCode;

    @NotBlank
    @Size(min = 2, max = 2)
    private String country;

    public BillingAddressDto() {
    }

    public BillingAddressDto(String line1, String line2, String city, String postalCode, String country) {
        this.line1 = line1;
        this.line2 = line2;
        this.city = city;
        this.postalCode = postalCode;
        this.country = country;
    }

    public String getLine1() {
        return line1;
    }

    public void setLine1(String line1) {
        this.line1 = line1;
    }

    public String getLine2() {
        return line2;
    }

    public void setLine2(String line2) {
        this.line2 = line2;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }
}
