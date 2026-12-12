package io.github.firasrg.apikit.spring.web;

import io.github.firasrg.apikit.core.resource.CreateResource;
import io.github.firasrg.apikit.core.service.CreateService;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * REST binding for creating a resource: {@code POST /} returning 201.
 *
 * <p>The request body is validated with Bean Validation.
 *
 * @param <C> create-request type
 * @param <R> response type
 */
public interface RestCreateResource<C, R> extends CreateResource<C, R> {

  /** Returns the service this endpoint delegates to. */
  CreateService<C, R> createService();

  @Override
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  default R create(@RequestBody @Validated C request) {
    return createService().create(request);
  }
}
