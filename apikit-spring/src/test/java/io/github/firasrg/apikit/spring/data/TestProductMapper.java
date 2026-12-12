package io.github.firasrg.apikit.spring.data;

import io.github.firasrg.apikit.core.CrudMapper;
import java.util.UUID;

/** Test-only mapper between {@link TestProductEntity} and its request/response records. */
final class TestProductMapper
    implements CrudMapper<
        TestProductEntity,
        TestProductMapper.Create,
        TestProductMapper.Update,
        TestProductMapper.View> {

  /** Create-request fixture. */
  @SuppressWarnings("checkstyle:TestClassName")
  record Create(String name, String category) {}

  /** Update-request fixture. */
  @SuppressWarnings("checkstyle:TestClassName")
  record Update(String name, String category) {}

  /** Response fixture. */
  @SuppressWarnings("checkstyle:TestClassName")
  record View(UUID id, String name, String category) {}

  @Override
  public View toResponse(TestProductEntity entity) {
    return new View(entity.getId(), entity.getName(), entity.getCategory());
  }

  @Override
  public TestProductEntity fromCreate(Create request) {
    return new TestProductEntity(request.name(), request.category());
  }

  @Override
  public void update(Update request, TestProductEntity entity) {
    entity.change(request.name(), request.category());
  }
}
