package io.github.firasrg.apikit.core.resource;

/**
 * CRUD resource interface that combines read/search, create, update and delete operations.
 *
 * @param <ID> identifier type
 * @param <C> create-request type
 * @param <U> update-request type
 * @param <F> search-criteria type
 * @param <R> response type
 */
@SuppressWarnings("java:S119")
public interface CrudResource<ID, C, U, F, R>
    extends ReadResource<ID, F, R>,
        CreateResource<C, R>,
        UpdateResource<ID, U, R>,
        DeleteResource<ID> {}
