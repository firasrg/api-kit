package io.github.firasrg.apikit.spring.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.firasrg.apikit.core.exception.InvalidSortException;
import io.github.firasrg.apikit.core.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Verifies the RFC 9457 mapping of {@link ApiKitExceptionHandler}. */
class ApiKitExceptionHandlerTests {

  private final MockMvc mvc =
      MockMvcBuilders.standaloneSetup(new TestFailingController())
          .setControllerAdvice(new ApiKitExceptionHandler())
          .build();

  @Test
  void handle_shouldReturn404Problem_whenResourceNotFound() throws Exception {
    mvc.perform(get("/not-found"))
        .andExpect(status().isNotFound())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.title").value("Resource not found"))
        .andExpect(jsonPath("$.resource").value("Product"));
  }

  @Test
  void handle_shouldNotIncludeResourceProperty_whenResourceNotFoundIsUnnamed() throws Exception {
    mvc.perform(get("/unnamed-not-found"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.resource").doesNotExist());
  }

  @Test
  void handle_shouldReturn400Problem_whenSortPropertyIsInvalid() throws Exception {
    mvc.perform(get("/sort"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.property").value("price"));
  }

  @Test
  void handle_shouldReturn409Problem_whenOptimisticLockFails() throws Exception {
    mvc.perform(get("/locked"))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.title").value("Conflict"));
  }

  @Test
  void handle_shouldReturn409WithoutDatabaseDetails_whenIntegrityIsViolated() throws Exception {
    mvc.perform(get("/integrity"))
        .andExpect(status().isConflict())
        .andExpect(content().string(not(containsString("uk_secret"))));
  }

  @Test
  void handle_shouldReturnProblemJson_whenStandardMvcExceptionOccurs() throws Exception {
    mvc.perform(post("/not-found"))
        .andExpect(status().isMethodNotAllowed())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
  }

  /** Controller that only throws, to exercise the advice. */
  @RestController
  static class TestFailingController {

    @GetMapping("/not-found")
    String notFound() {
      throw new ResourceNotFoundException("Product", 42);
    }

    @GetMapping("/unnamed-not-found")
    String unnamedNotFound() {
      throw new ResourceNotFoundException((String) null, 42);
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
}
