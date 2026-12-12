package io.github.firasrg.apikit.spring.web;

import io.github.firasrg.apikit.core.pagination.PageQuery;
import io.github.firasrg.apikit.core.pagination.SortOrder;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.util.MultiValueMap;
import org.springframework.web.server.ResponseStatusException;

/**
 * Builds a {@link PageQuery} from HTTP query parameters.
 *
 * <p>Supported parameters: {@code page} (zero-based), {@code size} and repeatable {@code sort}
 * values such as {@code sort=name,desc} (direction defaults to ascending). Invalid values are
 * rejected with HTTP 400; sort properties are validated later against a whitelist.
 */
public final class WebPaging {

  private WebPaging() {}

  /**
   * Converts query parameters to a page query.
   *
   * @param params raw query parameters
   * @param policy default and maximum page size
   * @return the page query
   * @throws ResponseStatusException with status 400 if a value is invalid or out of bounds
   */
  public static PageQuery toPageQuery(MultiValueMap<String, String> params, PagingPolicy policy) {
    int page = intParam(params, "page", 0);
    int size = intParam(params, "size", policy.defaultSize());
    if (page < 0) {
      throw badRequest("page must be >= 0");
    }
    if (size < 1 || size > policy.maxSize()) {
      throw badRequest("size must be between 1 and " + policy.maxSize());
    }
    List<String> rawSort = params.get("sort");
    List<SortOrder> sort =
        rawSort == null ? List.of() : rawSort.stream().map(WebPaging::toSortOrder).toList();
    return new PageQuery(page, size, sort);
  }

  private static int intParam(MultiValueMap<String, String> params, String name, int fallback) {
    String value = params.getFirst(name);
    if (value == null || value.isBlank()) {
      return fallback;
    }
    try {
      return Integer.parseInt(value.trim());
    } catch (NumberFormatException ex) {
      throw badRequest(name + " must be an integer");
    }
  }

  private static SortOrder toSortOrder(String raw) {
    int comma = raw.lastIndexOf(',');
    String property = (comma < 0 ? raw : raw.substring(0, comma)).trim();
    String direction = comma < 0 ? "asc" : raw.substring(comma + 1).trim();
    if (property.isEmpty()) {
      throw badRequest("sort property must not be blank");
    }
    return switch (direction.toLowerCase(Locale.ROOT)) {
      case "asc" -> new SortOrder(property, SortOrder.Direction.ASC);
      case "desc" -> new SortOrder(property, SortOrder.Direction.DESC);
      default -> throw badRequest("sort direction must be asc or desc");
    };
  }

  private static ResponseStatusException badRequest(String reason) {
    return new ResponseStatusException(HttpStatus.BAD_REQUEST, reason);
  }
}
