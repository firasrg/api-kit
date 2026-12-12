package io.github.firasrg.apikit.core.service;

import io.github.firasrg.apikit.core.exception.ResourceNotFoundException;

/**
 * Read access to resources, including lookup by identifier and filtered search.
 *
 * @param <ID> identifier type
 * @param <F> search-criteria type
 * @param <R> response type
 */
@SuppressWarnings("java:S119")
public interface ReadService<ID, F, R> extends SearchService<F, R> {

  /**
   * Returns the resource with the given identifier.
   *
   * @param id the identifier
   * @return the resource
   * @throws ResourceNotFoundException if it does not exist
   */
  R get(ID id) throws ResourceNotFoundException;
}
