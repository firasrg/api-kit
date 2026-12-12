package io.github.firasrg.apikit.spring.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.firasrg.apikit.core.pagination.SortOrder;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.server.ResponseStatusException;

/** Verifies query-parameter parsing and bounds of {@link WebPaging}. */
class WebPagingTests {

  private static final PagingPolicy POLICY = new PagingPolicy(20, 50);

  private static MultiValueMap<String, String> params(String... keyValues) {
    MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
    for (int i = 0; i < keyValues.length; i += 2) {
      params.add(keyValues[i], keyValues[i + 1]);
    }
    return params;
  }

  @Test
  void toPageQuery_shouldUseDefaults_whenNoParameters() {
    var query = WebPaging.toPageQuery(params(), POLICY);

    assertThat(query.page()).isZero();
    assertThat(query.size()).isEqualTo(20);
    assertThat(query.sort()).isEmpty();
  }

  @Test
  void toPageQuery_shouldParsePageSizeAndRepeatedSort() {
    var query =
        WebPaging.toPageQuery(
            params("page", "2", "size", "10", "sort", "name,desc", "sort", "price"), POLICY);

    assertThat(query.page()).isEqualTo(2);
    assertThat(query.size()).isEqualTo(10);
    assertThat(query.sort())
        .containsExactly(
            new SortOrder("name", SortOrder.Direction.DESC),
            new SortOrder("price", SortOrder.Direction.ASC));
  }

  @Test
  void toPageQuery_shouldRejectSize_whenAboveMaximum() {
    assertThatThrownBy(() -> WebPaging.toPageQuery(params("size", "51"), POLICY))
        .isInstanceOf(ResponseStatusException.class);
  }

  @Test
  void toPageQuery_shouldRejectNegativePage() {
    assertThatThrownBy(() -> WebPaging.toPageQuery(params("page", "-1"), POLICY))
        .isInstanceOf(ResponseStatusException.class);
  }

  @Test
  void toPageQuery_shouldRejectNonNumericSize() {
    assertThatThrownBy(() -> WebPaging.toPageQuery(params("size", "abc"), POLICY))
        .isInstanceOfSatisfying(
            ResponseStatusException.class,
            ex -> assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
  }

  @Test
  void toPageQuery_shouldRejectSizeZero_whenSizeIsZero() {
    assertThatThrownBy(() -> WebPaging.toPageQuery(params("size", "0"), POLICY))
        .isInstanceOfSatisfying(
            ResponseStatusException.class,
            ex -> assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
  }

  @Test
  void toPageQuery_shouldRejectNegativeSize_whenSizeIsNegative() {
    assertThatThrownBy(() -> WebPaging.toPageQuery(params("size", "-1"), POLICY))
        .isInstanceOfSatisfying(
            ResponseStatusException.class,
            ex -> assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
  }

  @Test
  void toPageQuery_shouldRejectNonNumericPage_whenPageIsNotNumeric() {
    assertThatThrownBy(() -> WebPaging.toPageQuery(params("page", "abc"), POLICY))
        .isInstanceOfSatisfying(
            ResponseStatusException.class,
            ex -> assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
  }

  @Test
  void toPageQuery_shouldRejectBlankSortProperty_whenSortPropertyIsBlank() {
    assertThatThrownBy(() -> WebPaging.toPageQuery(params("sort", ",asc"), POLICY))
        .isInstanceOfSatisfying(
            ResponseStatusException.class,
            ex -> assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
  }

  @Test
  void toPageQuery_shouldRejectUnknownSortDirection() {
    assertThatThrownBy(() -> WebPaging.toPageQuery(params("sort", "name,up"), POLICY))
        .isInstanceOf(ResponseStatusException.class);
  }
}
