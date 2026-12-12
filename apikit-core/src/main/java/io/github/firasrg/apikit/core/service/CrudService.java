package io.github.firasrg.apikit.core.service;

/**
 * CRUD service interface that combines read/search, create, update and delete operations.
 *
 * @param <ID> identifier type
 * @param <C> create-request type
 * @param <U> update-request type
 * @param <F> search-criteria type
 * @param <R> response type
 */
@SuppressWarnings("java:S119")
public interface CrudService<ID, C, U, F, R>
    extends ReadService<ID, F, R>,
        CreateService<C, R>,
        UpdateService<ID, U, R>,
        DeleteService<ID> {}
