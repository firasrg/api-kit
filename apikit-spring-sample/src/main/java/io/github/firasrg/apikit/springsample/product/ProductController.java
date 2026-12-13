package io.github.firasrg.apikit.springsample.product;

import io.github.firasrg.apikit.core.service.CrudService;
import io.github.firasrg.apikit.spring.web.RestCrudResource;
import io.github.firasrg.apikit.springsample.product.ProductDtos.CreateProductRequest;
import io.github.firasrg.apikit.springsample.product.ProductDtos.ProductCriteria;
import io.github.firasrg.apikit.springsample.product.ProductDtos.ProductResponse;
import io.github.firasrg.apikit.springsample.product.ProductDtos.UpdateProductRequest;
import java.util.UUID;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/products")
public class ProductController
    implements RestCrudResource<
        UUID, CreateProductRequest, UpdateProductRequest, ProductCriteria, ProductResponse> {

  private final ProductService service;

  public ProductController(ProductService service) {
    this.service = service;
  }

  @Override
  public CrudService<
          UUID, CreateProductRequest, UpdateProductRequest, ProductCriteria, ProductResponse>
      crudService() {
    return service;
  }
}
