package io.github.firasrg.apikit.core.resource;

/**
 * Transport-neutral contract for reading resources by identifier or typed criteria.
 *
 * @param <ID> identifier type
 * @param <F> search-criteria type
 * @param <R> response type
 */
@SuppressWarnings("java:S119")
public interface ReadResource<ID, F, R> extends SearchResource<F, R> {

  /**
   * Returns the resource with the supplied identifier.
   *
   * @param id identifier of the resource to read
   * @return the resource
   */
  R get(ID id);
}
