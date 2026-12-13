package io.github.firasrg.apikit.springsample.product;

import io.github.firasrg.apikit.core.CrudMapper;
import io.github.firasrg.apikit.springsample.product.ProductDtos.CreateProductRequest;
import io.github.firasrg.apikit.springsample.product.ProductDtos.ProductResponse;
import io.github.firasrg.apikit.springsample.product.ProductDtos.UpdateProductRequest;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper
    implements CrudMapper<Product, CreateProductRequest, UpdateProductRequest, ProductResponse> {

  @Override
  public ProductResponse toResponse(Product p) {
    return new ProductResponse(p.getId(), p.getName(), p.getPrice());
  }

  @Override
  public Product fromCreate(CreateProductRequest request) {
    return new Product(request.name(), request.price());
  }

  @Override
  public void update(UpdateProductRequest request, Product product) {
    product.setName(request.name());
    product.setPrice(request.price());
  }
}
