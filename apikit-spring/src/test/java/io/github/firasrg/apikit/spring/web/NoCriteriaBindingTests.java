package io.github.firasrg.apikit.spring.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.firasrg.apikit.core.NoCriteria;
import io.github.firasrg.apikit.core.pagination.PageResult;
import io.github.firasrg.apikit.core.service.SearchService;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Verifies that {@link NoCriteria} can be bound from a request without filter parameters. */
class NoCriteriaBindingTests {

  private final AtomicReference<Object> received = new AtomicReference<>();

  private final MockMvc mvc =
      MockMvcBuilders.standaloneSetup(new ThingController(received)).build();

  @Test
  void search_shouldBindNoCriteria_whenRequestHasOnlyPagingParameters() throws Exception {
    mvc.perform(get("/things").param("page", "0").param("size", "5")).andExpect(status().isOk());

    assertThat(received.get()).isInstanceOf(NoCriteria.class);
  }

  /** Controller that records the criteria it receives. */
  @RestController
  @RequestMapping("/things")
  @SuppressWarnings("checkstyle:TestClassName")
  static class ThingController implements RestSearchResource<NoCriteria, String> {

    private final AtomicReference<Object> received;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    ThingController(AtomicReference<Object> received) {
      this.received = received;
    }

    @Override
    public SearchService<NoCriteria, String> searchService() {
      return (criteria, query) -> {
        received.set(criteria);
        return new PageResult<>(List.of(), query.page(), query.size(), 0);
      };
    }
  }
}
