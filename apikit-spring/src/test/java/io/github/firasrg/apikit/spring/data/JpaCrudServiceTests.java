package io.github.firasrg.apikit.spring.data;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.firasrg.apikit.core.exception.ResourceNotFoundException;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

/** Exercises {@link JpaCrudService} against a real JPA repository. */
@DataJpaTest
class JpaCrudServiceTests {

  @Autowired private TestProductRepository repository;

  private JpaCrudService<
          TestProductEntity,
          UUID,
          TestProductMapper.Create,
          TestProductMapper.Update,
          TestProductMapper.View>
      service;

  @BeforeEach
  void setUp() {
    service = new JpaCrudService<>(repository, new TestProductMapper(), "Product");
  }

  @Test
  void get_shouldReturnResponse_whenEntityExists() throws ResourceNotFoundException {
    TestProductEntity saved = repository.save(new TestProductEntity("Mouse", "Peripherals"));

    var result = service.get(saved.getId());

    assertThat(result.id()).isEqualTo(saved.getId());
    assertThat(result.name()).isEqualTo("Mouse");
  }

  @Test
  void get_shouldThrowNotFound_whenEntityDoesNotExist() {
    assertThatThrownBy(() -> service.get(UUID.randomUUID()))
        .isInstanceOf(ResourceNotFoundException.class);
  }

  @Test
  void create_shouldPersistEntityAndReturnResponse() {
    var result = service.create(new TestProductMapper.Create("Monitor", "Displays"));

    assertThat(result.name()).isEqualTo("Monitor");
    assertThat(repository.findById(result.id())).isPresent();
  }

  @Test
  void update_shouldApplyRequestAndReturnResponse_whenEntityExists()
      throws ResourceNotFoundException {
    TestProductEntity saved = repository.save(new TestProductEntity("Mouse", "Peripherals"));

    var result = service.update(saved.getId(), new TestProductMapper.Update("Mouse Pro", "Gaming"));
    repository.flush();

    assertThat(result.name()).isEqualTo("Mouse Pro");
    assertThat(repository.findById(saved.getId()))
        .get()
        .extracting(TestProductEntity::getName, TestProductEntity::getCategory)
        .containsExactly("Mouse Pro", "Gaming");
  }

  @Test
  void update_shouldThrowNotFound_whenEntityDoesNotExist() {
    assertThatThrownBy(
            () -> service.update(UUID.randomUUID(), new TestProductMapper.Update("x", "y")))
        .isInstanceOf(ResourceNotFoundException.class);
  }

  @Test
  void delete_shouldRemoveEntity_whenEntityExists() throws ResourceNotFoundException {
    TestProductEntity saved = repository.save(new TestProductEntity("Mouse", "Peripherals"));

    service.delete(saved.getId());

    assertThat(repository.existsById(saved.getId())).isFalse();
  }

  @Test
  void delete_shouldThrowNotFound_whenEntityDoesNotExist() {
    assertThatThrownBy(() -> service.delete(UUID.randomUUID()))
        .isInstanceOf(ResourceNotFoundException.class);
  }
}
