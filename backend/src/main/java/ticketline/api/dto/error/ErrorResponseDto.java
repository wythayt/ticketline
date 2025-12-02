package ticketline.api.dto.error;

import ticketline.api.dto.error.enums.ErrorCode;

import java.util.List;
import java.util.Map;

public class ErrorResponseDto {
    private ErrorCode code;
    private String message;
    private String field;
    private Map<String, List<String>> fieldErrors;

    public ErrorResponseDto() {
    }

    public ErrorResponseDto(ErrorCode code, String message) {
        this.code = code;
        this.message = message;
    }

    public ErrorResponseDto(ErrorCode code, String message, String field) {
        this.code = code;
        this.message = message;
        this.field = field;
    }

    public ErrorResponseDto(ErrorCode code, String message, Map<String, List<String>> fieldErrors) {
        this.code = code;
        this.message = message;
        this.fieldErrors = fieldErrors;
    }

    public ErrorCode getCode() {
        return code;
    }

    public void setCode(ErrorCode code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getField() {
        return field;
    }

    public void setField(String field) {
        this.field = field;
    }

    public Map<String, List<String>> getFieldErrors() {
        return fieldErrors;
    }

    public void setFieldErrors(Map<String, List<String>> fieldErrors) {
        this.fieldErrors = fieldErrors;
    }
}
