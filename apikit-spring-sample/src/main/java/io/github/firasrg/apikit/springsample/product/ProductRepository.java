package io.github.firasrg.apikit.springsample.product;

import io.github.firasrg.apikit.spring.data.CoreJpaRepository;
import java.util.UUID;

public interface ProductRepository extends CoreJpaRepository<Product, UUID> {}
