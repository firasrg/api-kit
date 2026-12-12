package io.github.firasrg.apikit.spring.data;

import java.util.UUID;

/** Test-only repository fixture for exercising {@link CoreJpaRepository} with a UUID identifier. */
interface TestProductRepository extends CoreJpaRepository<TestProductEntity, UUID> {}
