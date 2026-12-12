package io.github.firasrg.apikit.spring.data;

import io.github.firasrg.apikit.core.CrudMapper;
import io.github.firasrg.apikit.core.exception.ResourceNotFoundException;
import io.github.firasrg.apikit.core.service.CrudService;
import org.springframework.transaction.annotation.Transactional;

/**
 * {@link CrudService} composed from the single-capability JPA services.
 *
 * <p>Transactions are declared here as well as on the delegates: delegates are plain objects, so
 * only the outermost Spring bean is proxied. Listing and filtering come from {@link
 * JpaSearchService}: implement {@code SearchService} and delegate to it.
 *
 * @param <E> entity type
 * @param <ID> identifier type
 * @param <C> create-request type
 * @param <U> update-request type
 * @param <R> response type
 */
@SuppressWarnings("java:S119")
public class JpaCrudService<E, ID, C, U, R> implements CrudService<ID, C, U, R> {

  private final JpaReadService<E, ID, R> read;
  private final JpaCreateService<E, ID, C, R> create;
  private final JpaUpdateService<E, ID, U, R> update;
  private final JpaDeleteService<E, ID> delete;

  /**
   * Creates the service.
   *
   * @param repository repository of the entity
   * @param mapper entity/request/response mapper
   * @param resourceName resource name reported in not-found errors
   */
  public JpaCrudService(
      CoreJpaRepository<E, ID> repository, CrudMapper<E, C, U, R> mapper, String resourceName) {
    this.read = new JpaReadService<>(repository, mapper, resourceName);
    this.create = new JpaCreateService<>(repository, mapper);
    this.update = new JpaUpdateService<>(repository, mapper, resourceName);
    this.delete = new JpaDeleteService<>(repository, resourceName);
  }

  @Override
  @Transactional(readOnly = true)
  public R get(ID id) throws ResourceNotFoundException {
    return read.get(id);
  }

  @Override
  @Transactional
  public R create(C request) {
    return create.create(request);
  }

  @Override
  @Transactional
  public R update(ID id, U request) throws ResourceNotFoundException {
    return update.update(id, request);
  }

  @Override
  @Transactional
  public void delete(ID id) throws ResourceNotFoundException {
    delete.delete(id);
  }
}
