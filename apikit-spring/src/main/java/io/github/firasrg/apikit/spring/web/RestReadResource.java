package io.github.firasrg.apikit.spring.web;

import io.github.firasrg.apikit.core.resource.ReadResource;
import io.github.firasrg.apikit.core.service.ReadService;
import io.github.firasrg.apikit.core.service.SearchService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * REST binding for reading resources: {@code GET /} and {@code GET /{id}}.
 *
 * @param <ID> identifier type
 * @param <F> criteria type
 * @param <R> response type
 */
@SuppressWarnings("java:S119")
public interface RestReadResource<ID, F, R>
    extends ReadResource<ID, F, R>, RestSearchResource<F, R> {

  /** Returns the combined service this read endpoint delegates to. */
  ReadService<ID, F, R> readService();

  @Override
  default SearchService<F, R> searchService() {
    return readService();
  }

  @Override
  @GetMapping("/{id}")
  default R get(@PathVariable("id") ID id) {
    return readService().get(id);
  }
}
