package io.github.firasrg.apikit.spring.web;

import io.github.firasrg.apikit.core.resource.UpdateResource;
import io.github.firasrg.apikit.core.service.UpdateService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * REST binding for updating a resource: {@code PUT /{id}}.
 *
 * <p>The request body is validated with Bean Validation. Override {@link #update} to expose a
 * different verb, such as {@code PATCH}.
 *
 * @param <ID> identifier type
 * @param <U> update-request type
 * @param <R> response type
 */
@SuppressWarnings("java:S119")
public interface RestUpdateResource<ID, U, R> extends UpdateResource<ID, U, R> {

  /** Returns the service this endpoint delegates to. */
  UpdateService<ID, U, R> updateService();

  @Override
  @PutMapping("/{id}")
  default R update(@PathVariable("id") ID id, @RequestBody @Validated U request) {
    return updateService().update(id, request);
  }
}
