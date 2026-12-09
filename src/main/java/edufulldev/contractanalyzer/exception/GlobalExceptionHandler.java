package edufulldev.contractanalyzer.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleResourceNotFound(
            ResourceNotFoundException exception,
            HttpServletRequest request
    ) {

        log.debug(
                "Resource not found. Method: {}, Path: {}, Status: 404",
                request.getMethod(),
                request.getRequestURI()
        );

        return buildProblemDetail(
                HttpStatus.NOT_FOUND,
                "Resource not found",
                exception.getMessage(),
                request
        );
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ProblemDetail handleDuplicateResource(
            DuplicateResourceException exception,
            HttpServletRequest request
    ) {

        logClientError(exception, request, HttpStatus.CONFLICT);

        return buildProblemDetail(
                HttpStatus.CONFLICT,
                "Duplicate resource",
                exception.getMessage(),
                request
        );
    }

    @ExceptionHandler(BusinessRuleException.class)
    public ProblemDetail handleBusinessRule(
            BusinessRuleException exception,
            HttpServletRequest request
    ) {

        logClientError(exception, request, HttpStatus.BAD_REQUEST);

        return buildProblemDetail(
                HttpStatus.BAD_REQUEST,
                "Business rule violation",
                exception.getMessage(),
                request
        );
    }

    @ExceptionHandler(InvalidStatusTransitionException.class)
    public ProblemDetail handleInvalidStatusTransition(
            InvalidStatusTransitionException exception,
            HttpServletRequest request
    ) {

        logClientError(exception, request, HttpStatus.CONFLICT);

        return buildProblemDetail(
                HttpStatus.CONFLICT,
                "Invalid status transition",
                exception.getMessage(),
                request
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrityViolation(
            DataIntegrityViolationException exception,
            HttpServletRequest request
    ) {

        logClientError(exception, request, HttpStatus.CONFLICT);

        return buildProblemDetail(
                HttpStatus.CONFLICT,
                "Data integrity violation",
                "The operation violates a database constraint",
                request
        );
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request
    ) {

        List<Map<String, String>> errors = exception
                .getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> Map.of(
                        "field", error.getField(),
                        "message", error.getDefaultMessage() != null
                                ? error.getDefaultMessage()
                                : "Invalid value"
                ))
                .toList();

        log.warn(
                "Request validation failed. Status: {}, Invalid fields: {}",
                status.value(),
                errors.stream()
                        .map(error -> error.get("field"))
                        .distinct()
                        .toList()
        );

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "One or more fields are invalid"
        );

        problem.setTitle("Validation error");
        problem.setProperty("timestamp", Instant.now());
        problem.setProperty("errors", errors);

        return handleExceptionInternal(
                exception,
                problem,
                headers,
                status,
                request
        );
    }

    @ExceptionHandler(AiIntegrationException.class)
    public ProblemDetail handleAiIntegrationException(
            AiIntegrationException exception,
            HttpServletRequest request
    ) {

        logServerError(
                exception,
                request,
                HttpStatus.BAD_GATEWAY
        );

        return buildProblemDetail(
                HttpStatus.BAD_GATEWAY,
                "AI integration error",
                "Unable to complete the AI analysis",
                request
        );
    }

    @ExceptionHandler(AiInvalidResponseException.class)
    public ProblemDetail handleAiInvalidResponseException(
            AiInvalidResponseException exception,
            HttpServletRequest request
    ) {

        log.warn(
                "Invalid AI response. Method: {}, Path: {}, Status: 502, Exception: {}",
                request.getMethod(),
                request.getRequestURI(),
                exception.getClass().getSimpleName()
        );

        return buildProblemDetail(
                HttpStatus.BAD_GATEWAY,
                "Invalid AI response",
                "The AI provider returned an invalid analysis",
                request
        );
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpectedException(
            Exception exception,
            HttpServletRequest request
    ) {

        logServerError(
                exception,
                request,
                HttpStatus.INTERNAL_SERVER_ERROR
        );

        return buildProblemDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal server error",
                "An unexpected error occurred",
                request
        );
    }

    private void logClientError(
            Exception exception,
            HttpServletRequest request,
            HttpStatus status
    ) {

        log.warn(
                "Request failed. Method: {}, Path: {}, Status: {}, Exception: {}",
                request.getMethod(),
                request.getRequestURI(),
                status.value(),
                exception.getClass().getSimpleName()
        );
    }

    private void logServerError(
            Exception exception,
            HttpServletRequest request,
            HttpStatus status
    ) {

        Throwable rootCause = exception;

        while (rootCause.getCause() != null
                && rootCause.getCause() != rootCause) {

            rootCause = rootCause.getCause();
        }

        log.error(
                "Server error. Method: {}, Path: {}, Status: {}, Exception: {}, Cause: {}",
                request.getMethod(),
                request.getRequestURI(),
                status.value(),
                exception.getClass().getSimpleName(),
                rootCause.getClass().getSimpleName()
        );
    }

    private ProblemDetail buildProblemDetail(
            HttpStatus status,
            String title,
            String detail,
            HttpServletRequest request
    ) {

        ProblemDetail problem =
                ProblemDetail.forStatusAndDetail(status, detail);

        problem.setTitle(title);
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("timestamp", Instant.now());

        return problem;
    }
}