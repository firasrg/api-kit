package io.github.firasrg.apikit.spring.data;

import io.github.firasrg.apikit.core.CrudMapper;
import io.github.firasrg.apikit.core.exception.ResourceNotFoundException;
import io.github.firasrg.apikit.core.service.UpdateService;
import java.util.Objects;
import org.springframework.transaction.annotation.Transactional;

/**
 * {@link UpdateService} backed by a {@link CoreJpaRepository}.
 *
 * <p>The entity is loaded, modified in place by {@link CrudMapper#update} and persisted by dirty
 * checking at transaction commit.
 *
 * @param <E> entity type
 * @param <ID> identifier type
 * @param <U> update-request type
 * @param <R> response type
 */
@SuppressWarnings("java:S119")
public class JpaUpdateService<E, ID, U, R> implements UpdateService<ID, U, R> {

  private final CoreJpaRepository<E, ID> repository;
  private final CrudMapper<E, ?, U, R> mapper;
  private final String resourceName;

  /**
   * Creates the service.
   *
   * @param repository repository of the entity
   * @param mapper mapper used to apply the request and build the response
   * @param resourceName resource name reported in not-found errors
   */
  public JpaUpdateService(
      CoreJpaRepository<E, ID> repository, CrudMapper<E, ?, U, R> mapper, String resourceName) {
    this.repository = Objects.requireNonNull(repository, "repository");
    this.mapper = Objects.requireNonNull(mapper, "mapper");
    this.resourceName = Objects.requireNonNull(resourceName, "resourceName");
  }

  @Override
  @Transactional
  public R update(ID id, U request) throws ResourceNotFoundException {
    E entity =
        repository.findById(id).orElseThrow(() -> new ResourceNotFoundException(resourceName, id));
    mapper.update(request, entity);
    return mapper.toResponse(entity);
  }
}
