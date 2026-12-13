package io.github.firasrg.apikit.spring.data;

import io.github.firasrg.apikit.core.CrudMapper;
import io.github.firasrg.apikit.core.NoCriteria;
import io.github.firasrg.apikit.core.exception.ResourceNotFoundException;
import io.github.firasrg.apikit.core.pagination.PageQuery;
import io.github.firasrg.apikit.core.pagination.PageResult;
import io.github.firasrg.apikit.core.service.CrudService;
import io.github.firasrg.apikit.spring.SortableProperties;
import java.util.function.Function;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;

/**
 * {@link CrudService} implementation that delegates to JPA-based capability services.
 *
 * <p>All methods are transactional. Read-only transactions are used for read and search.
 *
 * @param <E> entity type
 * @param <ID> identifier type
 * @param <C> create-request type
 * @param <U> update-request type
 * @param <F> search-criteria type
 * @param <R> response type
 */
@SuppressWarnings("java:S119")
public class JpaCrudService<E, ID, C, U, F, R> implements CrudService<ID, C, U, F, R> {

  private final JpaReadService<E, ID, F, R> readService;
  private final JpaCreateService<E, ID, C, R> createService;
  private final JpaUpdateService<E, ID, U, R> updateService;
  private final JpaDeleteService<E, ID> deleteService;

  /**
   * Creates the service.
   *
   * @param repository repository of the entity
   * @param mapper entity/request/response mapper
   * @param specification converts non-null criteria to a specification
   * @param sortable allowed client-facing sort properties
   */
  public JpaCrudService(
      String resourceName,
      CoreJpaRepository<E, ID> repository,
      CrudMapper<E, C, U, R> mapper,
      Function<? super F, ? extends Specification<E>> specification,
      SortableProperties sortable) {
    this.readService =
        new JpaReadService<>(resourceName, repository, mapper, specification, sortable);
    this.createService = new JpaCreateService<>(repository, mapper);
    this.updateService = new JpaUpdateService<>(resourceName, repository, mapper);
    this.deleteService = new JpaDeleteService<>(resourceName, repository);
  }

  @Override
  @Transactional(readOnly = true)
  public R get(ID id) throws ResourceNotFoundException {
    return readService.get(id);
  }

  @Override
  @Transactional(readOnly = true)
  public PageResult<R> search(F criteria, PageQuery query) {
    return readService.search(criteria, query);
  }

  @Override
  @Transactional
  public R create(C request) {
    return createService.create(request);
  }

  @Override
  @Transactional
  public R update(ID id, U request) throws ResourceNotFoundException {
    return updateService.update(id, request);
  }

  @Override
  @Transactional
  public void delete(ID id) throws ResourceNotFoundException {
    deleteService.delete(id);
  }

  /**
   * Creates a service for a resource without filters; {@code search} lists everything.
   *
   * @param repository repository of the entity
   * @param mapper entity/request/response mapper
   * @param sortable allowed client-facing sort properties
   * @return the service, with {@link NoCriteria} as its criteria type
   * @param <E> entity type
   * @param <ID> identifier type
   * @param <C> create-request type
   * @param <U> update-request type
   * @param <R> response type
   */
  public static <E, ID, C, U, R> JpaCrudService<E, ID, C, U, NoCriteria, R> unfiltered(
      String resourceName,
      CoreJpaRepository<E, ID> repository,
      CrudMapper<E, C, U, R> mapper,
      SortableProperties sortable) {
    return new JpaCrudService<>(
        resourceName, repository, mapper, criteria -> Specification.unrestricted(), sortable);
  }
}
