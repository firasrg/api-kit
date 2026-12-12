package io.github.firasrg.apikit.spring.web;

import io.github.firasrg.apikit.core.resource.DeleteResource;
import io.github.firasrg.apikit.core.service.DeleteService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * REST binding for deleting a resource: {@code DELETE /{id}} returning 204.
 *
 * @param <ID> identifier type
 */
@SuppressWarnings("java:S119")
public interface RestDeleteResource<ID> extends DeleteResource<ID> {

  /** Returns the service this endpoint delegates to. */
  DeleteService<ID> deleteService();

  @Override
  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  default void delete(@PathVariable("id") ID id) {
    deleteService().delete(id);
  }
}
