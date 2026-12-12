package io.github.firasrg.apikit.spring.web;

import io.github.firasrg.apikit.core.service.CreateService;
import io.github.firasrg.apikit.core.service.CrudService;
import io.github.firasrg.apikit.core.service.DeleteService;
import io.github.firasrg.apikit.core.service.ReadService;
import io.github.firasrg.apikit.core.service.UpdateService;

/**
 * REST bindings for lookup, search, create, update and delete, backed by one {@link CrudService}.
 *
 * @param <ID> identifier type
 * @param <C> create-request type
 * @param <U> update-request type
 * @param <F> search-criteria type
 * @param <R> response type
 */
@SuppressWarnings("java:S119")
public interface RestCrudResource<ID, C, U, F, R>
    extends RestReadResource<ID, F, R>,
        RestCreateResource<C, R>,
        RestUpdateResource<ID, U, R>,
        RestDeleteResource<ID> {

  /** Returns the service all CRUD endpoints delegate to. */
  CrudService<ID, C, U, F, R> crudService();

  @Override
  default ReadService<ID, F, R> readService() {
    return crudService();
  }

  @Override
  default CreateService<C, R> createService() {
    return crudService();
  }

  @Override
  default UpdateService<ID, U, R> updateService() {
    return crudService();
  }

  @Override
  default DeleteService<ID> deleteService() {
    return crudService();
  }
}
