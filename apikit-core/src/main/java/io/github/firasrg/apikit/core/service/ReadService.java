package io.github.firasrg.apikit.core.service;

import io.github.firasrg.apikit.core.exception.ResourceNotFoundException;

/**
 * Read access to a single resource by identifier.
 *
 * <p>Listing is done through {@link SearchService}; a {@code null} criteria returns all resources.
 *
 * @param <ID> identifier type
 * @param <R> response type
 */
@SuppressWarnings("java:S119")
public interface ReadService<ID, R> {

  /**
   * Returns the resource with the given identifier.
   *
   * @param id the identifier
   * @return the resource
   * @throws ResourceNotFoundException if it does not exist
   */
  R get(ID id) throws ResourceNotFoundException;
}
