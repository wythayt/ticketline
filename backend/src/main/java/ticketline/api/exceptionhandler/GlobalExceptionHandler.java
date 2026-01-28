package ticketline.api.exceptionhandler;

import jakarta.validation.ConstraintViolationException;
import org.slf4j.MDC;
import ticketline.api.dto.error.ErrorResponseDto;
import ticketline.api.dto.error.enums.ErrorCode;
import ticketline.infrastructure.exception.unchecked.*;
import ticketline.infrastructure.exception.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.lang.invoke.MethodHandles;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Register all your Java exceptions here to map them into meaningful HTTP exceptions.
 * If you have special cases which are only important for specific endpoints, use ResponseStatusExceptions
 * https://www.baeldung.com/exception-handling-for-rest-with-spring#responsestatusexception
 */
@ControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    /*
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleNotFound(NotFoundException ex) {
        LOGGER.warn(ex.getMessage());
        var body = new ErrorResponseDto(ErrorCode.NOT_FOUND, ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }
    */

    /**
     * Override methods from ResponseEntityExceptionHandler to send a customized HTTP response for a know exception
     * from e.g. Spring
     */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status, WebRequest request) {
        Map<String, Object> body = new LinkedHashMap<>();
        //Get all errors
        List<String> errors = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(err -> err.getField() + " " + err.getDefaultMessage())
            .collect(Collectors.toList());
        body.put("Validation errors", errors);

        return new ResponseEntity<>(body.toString(), headers, status);

    }

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<ErrorResponseDto> handleEmailAlreadyExists(EmailAlreadyExistsException ex) {
        LOGGER.warn("Email already exists: {}", ex.getEmail());
        var body = new ErrorResponseDto(
            ErrorCode.EMAIL_EXISTS,
            "Email already exists: " + ex.getEmail()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }


    /**
     * Handles {@link ValidationException} thrown during request processing.
     * <p>
     * Produces a 422 Unprocessable Entity response containing a structured
     * {@link ErrorResponseDto} with validation error details. The exception
     * message is logged at WARN level together with the request correlation id.
     *
     * @param ex the thrown validation exception
     * @return an HTTP 422 response with an {@link ErrorResponseDto} describing the validation failure
     */
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponseDto> handleValidation(ValidationException ex) {
        LOGGER.warn("Validation failed: {} r={}", ex.getMessage(), MDC.get("r"));

        var body = new ErrorResponseDto();
        body.setCode(ErrorCode.VALIDATION_FAILED);
        body.setMessage(ex.getMessage());
        try {
            var field = ex.getClass().getMethod("getField").invoke(ex);
            if (field != null) body.setField(field.toString());
        } catch (Exception ignore) {
        }

        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(body);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    protected ResponseEntity<Object> handleConstraintViolation(
        ConstraintViolationException ex,
        WebRequest request) {

        Map<String, Object> body = new LinkedHashMap<>();

        List<String> errors = ex.getConstraintViolations()
            .stream()
            .map(v -> v.getPropertyPath() + " " + v.getMessage())
            .collect(Collectors.toList());

        body.put("Validation errors", errors);

        return new ResponseEntity<>(body, new HttpHeaders(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    protected ResponseEntity<Object> handleIllegalArgument(IllegalArgumentException ex, WebRequest request) {
        LOGGER.warn("Illegal argument: {}", ex.getMessage());
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("code", ErrorCode.VALIDATION_FAILED);
        body.put("message", ex.getMessage());
        body.put("error", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(NotFoundException.class)
    protected ResponseEntity<Object> handleNotFound(NotFoundException ex, WebRequest request) {
        LOGGER.warn("Not found: {}", ex.getMessage());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("error", ex.getMessage());

        return handleExceptionInternal(
            ex,
            body,
            new HttpHeaders(),
            HttpStatus.NOT_FOUND,
            request
        );
    }

    @ExceptionHandler(PasswordMissmatchException.class)
    public ResponseEntity<ErrorResponseDto> handlePasswordMismatch(PasswordMissmatchException ex) {
        LOGGER.warn("Invalid current password: {} r={}", ex.getMessage(), MDC.get("r"));
        var body = new ErrorResponseDto(ErrorCode.INVALID_CREDENTIALS, ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(ProfileEmailAlreadyUsedException.class)
    public ResponseEntity<ErrorResponseDto> handleProfileEmailConflict(ProfileEmailAlreadyUsedException ex) {
        var body = new ErrorResponseDto(
            ErrorCode.CONFLICT,
            ex.getMessage(),
            ex.getField()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    @ExceptionHandler(DuplicatePaymentMethodException.class)
    public ResponseEntity<ErrorResponseDto> handleDuplicatePaymentMethod(DuplicatePaymentMethodException ex) {
        LOGGER.warn("Duplicate payment method: {} r={}", ex.getPaymentRef(), MDC.get("r"));

        var body = new ErrorResponseDto(
            ErrorCode.CONFLICT,
            ex.getMessage(),
            "paymentRef"
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponseDto> handleIllegalState(IllegalStateException ex) {
        LOGGER.warn("Illegal state: {} r={}", ex.getMessage(), MDC.get("r"));

        var body = new ErrorResponseDto(
            ErrorCode.CONFLICT,
            ex.getMessage()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    @ExceptionHandler(StripeServiceException.class)
    public ResponseEntity<ErrorResponseDto> handleStripeService(StripeServiceException ex) {
        LOGGER.error("Stripe service error r={}", MDC.get("r"), ex);

        var body = new ErrorResponseDto(
            ErrorCode.EXTERNAL_SERVICE_ERROR,
            "Payment service is currently unavailable"
        );

        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(body);
    }
}
