package io.github.firasrg.apikit.spring.data;

import io.github.firasrg.apikit.core.CrudMapper;
import io.github.firasrg.apikit.core.exception.ResourceNotFoundException;
import io.github.firasrg.apikit.core.pagination.PageQuery;
import io.github.firasrg.apikit.core.pagination.PageResult;
import io.github.firasrg.apikit.core.service.ReadService;
import io.github.firasrg.apikit.spring.SortableProperties;
import io.github.firasrg.apikit.spring.SpringPaging;
import java.util.Objects;
import java.util.function.Function;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;

/**
 * {@link ReadService} backed by a {@link CoreJpaRepository}.
 *
 * @param <E> entity type
 * @param <ID> identifier type
 * @param <F> criteria type
 * @param <R> response type
 */
@SuppressWarnings("java:S119")
public class JpaReadService<E, ID, F, R> implements ReadService<ID, F, R> {

  private final String resourceName;
  private final CoreJpaRepository<E, ID> repository;
  private final CrudMapper<E, ?, ?, R> mapper;
  private final Function<? super F, ? extends Specification<E>> specification;
  private final SortableProperties sortable;

  /**
   * Creates the service.
   *
   * @param resourceName name of the resource
   * @param repository repository of the entity
   * @param mapper mapper used to build responses
   * @param specification converts non-null criteria to a specification
   * @param sortable allowed client-facing sort properties
   */
  public JpaReadService(
      String resourceName,
      CoreJpaRepository<E, ID> repository,
      CrudMapper<E, ?, ?, R> mapper,
      Function<? super F, ? extends Specification<E>> specification,
      SortableProperties sortable) {
    this.resourceName = Objects.requireNonNull(resourceName, "resourceName");
    this.repository = Objects.requireNonNull(repository, "repository");
    this.mapper = Objects.requireNonNull(mapper, "mapper");
    this.specification = Objects.requireNonNull(specification, "specification");
    this.sortable = Objects.requireNonNull(sortable, "sortable");
  }

  @Override
  @Transactional(readOnly = true)
  public R get(ID id) throws ResourceNotFoundException {
    return repository
        .findById(id)
        .map(mapper::toResponse)
        .orElseThrow(() -> new ResourceNotFoundException(resourceName, id));
  }

  @Override
  @Transactional(readOnly = true)
  public PageResult<R> search(F criteria, PageQuery query) {
    Specification<E> spec =
        criteria == null ? Specification.unrestricted() : specification.apply(criteria);
    return SpringPaging.toPageResult(
        repository.findAll(spec, SpringPaging.toPageable(query, sortable)).map(mapper::toResponse));
  }
}
