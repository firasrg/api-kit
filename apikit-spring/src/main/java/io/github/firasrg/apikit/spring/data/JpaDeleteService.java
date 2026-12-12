package io.github.firasrg.apikit.spring.data;

import io.github.firasrg.apikit.core.exception.ResourceNotFoundException;
import io.github.firasrg.apikit.core.service.DeleteService;
import java.util.Objects;
import org.springframework.transaction.annotation.Transactional;

/**
 * {@link DeleteService} backed by a {@link CoreJpaRepository}.
 *
 * <p>Deleting an unknown identifier is an error, not a no-op.
 *
 * @param <E> entity type
 * @param <ID> identifier type
 */
@SuppressWarnings("java:S119")
public class JpaDeleteService<E, ID> implements DeleteService<ID> {

  private final CoreJpaRepository<E, ID> repository;
  private final String resourceName;

  /**
   * Creates the service.
   *
   * @param repository repository of the entity
   * @param resourceName resource name reported in not-found errors
   */
  public JpaDeleteService(CoreJpaRepository<E, ID> repository, String resourceName) {
    this.repository = Objects.requireNonNull(repository, "repository");
    this.resourceName = Objects.requireNonNull(resourceName, "resourceName");
  }

  @Override
  @Transactional
  public void delete(ID id) throws ResourceNotFoundException {
    repository.delete(
        repository.findById(id).orElseThrow(() -> new ResourceNotFoundException(resourceName, id)));
  }
}
