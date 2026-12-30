package in.mysteriouszero.dawaza_backend.storefront.internal;

import java.net.URI;
import java.time.Instant;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class StorefrontExceptionHandler {

    @ExceptionHandler(StorefrontNotFoundException.class)
    public ProblemDetail handleNotFound(StorefrontNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Storefront Not Found");
        problem.setType(URI.create("urn:dawaza:problem:storefront-not-found"));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    @ExceptionHandler(StorefrontUnavailableException.class)
    public ProblemDetail handleUnavailable(StorefrontUnavailableException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage());
        problem.setTitle("Storefront Unavailable");
        problem.setType(URI.create("urn:dawaza:problem:storefront-unavailable"));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }
}
