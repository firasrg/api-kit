package io.github.firasrg.apikit.spring.web;

import io.github.firasrg.apikit.core.pagination.PageQuery;
import io.github.firasrg.apikit.core.pagination.PageResult;
import io.github.firasrg.apikit.core.resource.SearchResource;
import io.github.firasrg.apikit.core.service.SearchService;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * REST binding for searching and listing: {@code GET /?<criteria>&page=&size=&sort=}.
 *
 * <p>Criteria are bound from query parameters onto the criteria type, which should be a record;
 * with no parameters its components are {@code null}. Avoid criteria components named {@code page},
 * {@code size} or {@code sort}. Paging is read by {@link WebPaging} using {@link #pagingPolicy()}.
 *
 * @param <F> criteria type
 * @param <R> response type
 */
public interface RestSearchResource<F, R> extends SearchResource<F, R> {

  /** Returns the service this endpoint delegates to. */
  SearchService<F, R> searchService();

  /** Returns the default and maximum page size; override to change the policy. */
  default PagingPolicy pagingPolicy() {
    return PagingPolicy.DEFAULT;
  }

  @Override
  default PageResult<R> search(F criteria, PageQuery page) {
    return searchService().search(criteria, page);
  }

  /**
   * HTTP entry point: binds criteria and paging from query parameters, then calls {@link
   * #search(Object, PageQuery)}.
   *
   * @param criteria criteria bound from query parameters
   * @param params raw query parameters, used for paging
   * @return the requested page
   */
  @GetMapping
  default PageResult<R> searchByRequest(
      @ModelAttribute("criteria") F criteria, @RequestParam MultiValueMap<String, String> params) {
    return search(criteria, WebPaging.toPageQuery(params, pagingPolicy()));
  }
}
