package io.github.firasrg.apikit.spring.data;

import io.github.firasrg.apikit.core.CrudMapper;
import io.github.firasrg.apikit.core.exception.ResourceNotFoundException;
import io.github.firasrg.apikit.core.service.ReadService;
import java.util.Objects;
import org.springframework.transaction.annotation.Transactional;

/**
 * {@link ReadService} backed by a {@link CoreJpaRepository}.
 *
 * @param <E> entity type
 * @param <ID> identifier type
 * @param <R> response type
 */
@SuppressWarnings("java:S119")
public class JpaReadService<E, ID, R> implements ReadService<ID, R> {

  private final CoreJpaRepository<E, ID> repository;
  private final CrudMapper<E, ?, ?, R> mapper;
  private final String resourceName;

  /**
   * Creates the service.
   *
   * @param repository repository of the entity
   * @param mapper mapper used to build responses
   * @param resourceName resource name reported in not-found errors
   */
  public JpaReadService(
      CoreJpaRepository<E, ID> repository, CrudMapper<E, ?, ?, R> mapper, String resourceName) {
    this.repository = Objects.requireNonNull(repository, "repository");
    this.mapper = Objects.requireNonNull(mapper, "mapper");
    this.resourceName = Objects.requireNonNull(resourceName, "resourceName");
  }

  @Override
  @Transactional(readOnly = true)
  public R get(ID id) throws ResourceNotFoundException {
    return repository
        .findById(id)
        .map(mapper::toResponse)
        .orElseThrow(() -> new ResourceNotFoundException(resourceName, id));
  }
}
