package io.github.firasrg.apikit.spring.data;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.util.UUID;

/**
 * Test-only JPA entity for repository filtering and sorting. Its UUID identifier avoids assuming
 * that repository identifiers are numeric.
 */
@Entity
@SuppressWarnings("checkstyle:MissingJavadocType")
public class TestProductEntity {

  @Id private final UUID id = UUID.randomUUID();
  private String name;
  private String category;

  protected TestProductEntity() {}

  TestProductEntity(String name, String category) {
    this.name = name;
    this.category = category;
  }

  UUID getId() {
    return id;
  }

  String getCategory() {
    return category;
  }

  String getName() {
    return name;
  }

  @SuppressWarnings("checkstyle:HiddenField")
  void change(String name, String category) {
    this.name = name;
    this.category = category;
  }
}
