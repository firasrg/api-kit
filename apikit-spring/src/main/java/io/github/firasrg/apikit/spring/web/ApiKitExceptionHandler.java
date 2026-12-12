package io.github.firasrg.apikit.spring.web;

import io.github.firasrg.apikit.core.exception.InvalidSortException;
import io.github.firasrg.apikit.core.exception.ResourceNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Maps ApiKit and persistence exceptions to RFC 9457 {@link ProblemDetail} responses.
 *
 * <p>Standard Spring MVC exceptions (validation, malformed body, unsupported method, ...) are
 * handled by the {@link ResponseEntityExceptionHandler} base class. Responses never contain stack
 * traces, SQL or persistence details.
 */
@RestControllerAdvice
public class ApiKitExceptionHandler extends ResponseEntityExceptionHandler {

  /**
   * Maps a missing resource to HTTP 404.
   *
   * @param ex the exception
   * @return the problem detail
   */
  @ExceptionHandler(ResourceNotFoundException.class)
  protected ProblemDetail handleResourceNotFound(ResourceNotFoundException ex) {

    ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    problem.setTitle("Resource not found");

    if (ex.resource() != null) {
      problem.setProperty("resource", ex.resource());
    }

    return problem;
  }

  /**
   * Maps a non-whitelisted sort property to HTTP 400.
   *
   * @param ex the exception
   * @return the problem detail
   */
  @ExceptionHandler(InvalidSortException.class)
  protected ProblemDetail handleInvalidSort(InvalidSortException ex) {

    ProblemDetail problem =
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
    problem.setTitle("Invalid sort property");
    problem.setProperty("property", ex.property());

    return problem;
  }

  /**
   * Maps an optimistic locking failure to HTTP 409.
   *
   * @return the problem detail
   */
  @ExceptionHandler(OptimisticLockingFailureException.class)
  protected ProblemDetail handleOptimisticLock() {

    ProblemDetail problem =
        ProblemDetail.forStatusAndDetail(
            HttpStatus.CONFLICT, "The resource was modified by another request. Reload and retry.");
    problem.setTitle("Conflict");

    return problem;
  }

  /**
   * Maps a data integrity violation (e.g. unique constraint) to HTTP 409 without exposing database
   * details.
   *
   * @return the problem detail
   */
  @ExceptionHandler(DataIntegrityViolationException.class)
  protected ProblemDetail handleDataIntegrity() {

    ProblemDetail problem =
        ProblemDetail.forStatusAndDetail(
            HttpStatus.CONFLICT, "The request conflicts with the current state of the data.");
    problem.setTitle("Conflict");

    return problem;
  }
}
