package io.github.firasrg.apikit.spring.web;

import io.github.firasrg.apikit.core.exception.InvalidSortException;
import io.github.firasrg.apikit.core.exception.ResourceNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Controller that only throws, to exercise the advice. */
@RestController
class TestFailingController {

  @GetMapping("/not-found")
  String notFound() {
    throw new ResourceNotFoundException("Product", 42);
  }

  @GetMapping("/sort")
  String sort() {
    throw new InvalidSortException("price");
  }

  @GetMapping("/locked")
  String locked() {
    throw new OptimisticLockingFailureException("stale");
  }

  @GetMapping("/integrity")
  String integrity() {
    throw new DataIntegrityViolationException("violates constraint uk_secret");
  }
}
