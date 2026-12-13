package io.github.firasrg.apikit.springsample.product;

import java.math.BigDecimal;
import java.util.UUID;

/** Request, response and criteria types for products. */
public final class ProductDtos {

  private ProductDtos() {}

  public record CreateProductRequest(String name, BigDecimal price) {}

  public record UpdateProductRequest(String name, BigDecimal price) {}

  public record ProductResponse(UUID id, String name, BigDecimal price) {}

  public record ProductCriteria(String name) {}
}
