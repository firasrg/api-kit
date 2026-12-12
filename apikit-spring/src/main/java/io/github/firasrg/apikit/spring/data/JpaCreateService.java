package io.github.firasrg.apikit.spring.data;

import io.github.firasrg.apikit.core.CrudMapper;
import io.github.firasrg.apikit.core.service.CreateService;
import java.util.Objects;
import org.springframework.transaction.annotation.Transactional;

/**
 * {@link CreateService} backed by a {@link CoreJpaRepository}.
 *
 * @param <E> entity type
 * @param <ID> identifier type
 * @param <C> create-request type
 * @param <R> response type
 */
@SuppressWarnings("java:S119")
public class JpaCreateService<E, ID, C, R> implements CreateService<C, R> {

  private final CoreJpaRepository<E, ID> repository;
  private final CrudMapper<E, C, ?, R> mapper;

  /**
   * Creates the service.
   *
   * @param repository repository of the entity
   * @param mapper mapper used to build the entity and the response
   */
  public JpaCreateService(CoreJpaRepository<E, ID> repository, CrudMapper<E, C, ?, R> mapper) {
    this.repository = Objects.requireNonNull(repository, "repository");
    this.mapper = Objects.requireNonNull(mapper, "mapper");
  }

  @Override
  @Transactional
  public R create(C request) {
    return mapper.toResponse(repository.save(mapper.fromCreate(request)));
  }
}
