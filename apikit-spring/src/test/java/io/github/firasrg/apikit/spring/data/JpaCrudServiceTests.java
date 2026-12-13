package io.github.firasrg.apikit.spring.data;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.firasrg.apikit.core.NoCriteria;
import io.github.firasrg.apikit.core.exception.ResourceNotFoundException;
import io.github.firasrg.apikit.core.pagination.PageQuery;
import io.github.firasrg.apikit.core.pagination.SortOrder;
import io.github.firasrg.apikit.spring.SortableProperties;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.jpa.domain.Specification;

/** Exercises {@link JpaCrudService} against a real JPA repository. */
@DataJpaTest
class JpaCrudServiceTests {

  @Autowired private TestProductRepository repository;

  private JpaCrudService<
          TestProductEntity,
          UUID,
          TestProductMapper.Create,
          TestProductMapper.Update,
          JpaReadServiceTests.ByCategory,
          TestProductMapper.View>
      service;

  @BeforeEach
  void setUp() {
    service =
        new JpaCrudService<>(
            "Product",
            repository,
            new TestProductMapper(),
            criteria ->
                (Specification<TestProductEntity>)
                    (root, query, cb) -> cb.equal(root.get("category"), criteria.category()),
            SortableProperties.of(Map.of("productName", "name")));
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

  @Test
  void search_shouldFilterSortAndPage_whenCriteriaAndQueryAreGiven() {
    repository.saveAll(
        List.of(
            new TestProductEntity("Keyboard", "Peripherals"),
            new TestProductEntity("Monitor", "Displays"),
            new TestProductEntity("Mouse", "Peripherals")));
    PageQuery query =
        new PageQuery(0, 1, List.of(new SortOrder("productName", SortOrder.Direction.DESC)));

    var result = service.search(new JpaReadServiceTests.ByCategory("Peripherals"), query);

    assertThat(result.content()).extracting(TestProductMapper.View::name).containsExactly("Mouse");
    assertThat(result.totalElements()).isEqualTo(2);
    assertThat(result.page()).isZero();
    assertThat(result.size()).isEqualTo(1);
  }

  @Test
  @SuppressWarnings("checkstyle:HiddenField")
  void unfiltered_shouldListEverything_whenSearchedWithNoCriteriaOrNull() {
    var service =
        JpaCrudService.unfiltered(
            "Product",
            repository,
            new TestProductMapper(),
            SortableProperties.of(Map.of("productName", "name")));
    service.create(new TestProductMapper.Create("Mouse", "Peripherals"));
    service.create(new TestProductMapper.Create("Monitor", "Displays"));

    assertThat(service.search(new NoCriteria(), PageQuery.of(0, 10)).totalElements()).isEqualTo(2);
    assertThat(service.search(null, PageQuery.of(0, 10)).totalElements()).isEqualTo(2);
  }
}
