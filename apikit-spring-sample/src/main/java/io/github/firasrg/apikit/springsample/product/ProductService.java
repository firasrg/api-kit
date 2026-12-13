package io.github.firasrg.apikit.springsample.product;

import io.github.firasrg.apikit.spring.SortableProperties;
import io.github.firasrg.apikit.spring.data.JpaCrudService;
import io.github.firasrg.apikit.springsample.product.ProductDtos.CreateProductRequest;
import io.github.firasrg.apikit.springsample.product.ProductDtos.ProductCriteria;
import io.github.firasrg.apikit.springsample.product.ProductDtos.ProductResponse;
import io.github.firasrg.apikit.springsample.product.ProductDtos.UpdateProductRequest;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
public class ProductService
    extends JpaCrudService<
        Product,
        UUID,
        CreateProductRequest,
        UpdateProductRequest,
        ProductCriteria,
        ProductResponse> {

  private static final String RESOURCE_NAME = "Product";

  public ProductService(ProductRepository repository, ProductMapper mapper) {
    super(
        RESOURCE_NAME,
        repository,
        mapper,
        ProductService::toSpecification,
        SortableProperties.of("name", "price"));
  }

  private static Specification<Product> toSpecification(ProductCriteria criteria) {
    if (criteria.name() == null) {
      return Specification.unrestricted();
    }
    return (root, query, cb) -> cb.like(root.get("name"), criteria.name() + "%");
  }
}
