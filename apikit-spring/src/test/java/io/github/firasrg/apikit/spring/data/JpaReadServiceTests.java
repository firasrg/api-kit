package io.github.firasrg.apikit.spring.data;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.firasrg.apikit.core.exception.InvalidSortException;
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

/** Exercises {@link JpaReadService} against a real JPA repository. */
@DataJpaTest
class JpaReadServiceTests {

  private static final PageQuery BY_NAME =
      new PageQuery(0, 10, List.of(new SortOrder("productName", SortOrder.Direction.ASC)));

  /** Criteria fixture. */
  @SuppressWarnings("checkstyle:TestClassName")
  record ByCategory(String category) {}

  @Autowired private TestProductRepository repository;

  private JpaReadService<TestProductEntity, UUID, ByCategory, TestProductMapper.View> service;

  @BeforeEach
  void setUp() {
    service =
        new JpaReadService<>(
            "Product",
            repository,
            new TestProductMapper(),
            JpaReadServiceTests::byCategory,
            SortableProperties.of(Map.of("productName", "name")));
    repository.saveAll(
        List.of(
            new TestProductEntity("Keyboard", "Peripherals"),
            new TestProductEntity("Monitor", "Displays"),
            new TestProductEntity("Mouse", "Peripherals")));
  }

  private static Specification<TestProductEntity> byCategory(ByCategory criteria) {
    return (root, query, cb) -> cb.equal(root.get("category"), criteria.category());
  }

  @Test
  void search_shouldReturnEveryResourcePaged_whenCriteriaIsNull() {
    var result = service.search(null, new PageQuery(0, 2, BY_NAME.sort()));

    assertThat(result.content())
        .extracting(TestProductMapper.View::name)
        .containsExactly("Keyboard", "Monitor");
    assertThat(result.totalElements()).isEqualTo(3);
  }

  @Test
  void search_shouldFilterAndSort_whenCriteriaIsGiven() {
    var result = service.search(new ByCategory("Peripherals"), BY_NAME);

    assertThat(result.content())
        .extracting(TestProductMapper.View::name)
        .containsExactly("Keyboard", "Mouse");
    assertThat(result.totalElements()).isEqualTo(2);
  }

  @Test
  void search_shouldThrowInvalidSort_whenSortPropertyIsNotWhitelisted() {
    var query = new PageQuery(0, 10, List.of(new SortOrder("category", SortOrder.Direction.ASC)));

    assertThatThrownBy(() -> service.search(null, query)).isInstanceOf(InvalidSortException.class);
  }
}
