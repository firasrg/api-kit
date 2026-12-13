package io.github.firasrg.apikit.spring.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.firasrg.apikit.core.exception.ResourceNotFoundException;
import io.github.firasrg.apikit.core.pagination.PageQuery;
import io.github.firasrg.apikit.core.pagination.PageResult;
import io.github.firasrg.apikit.core.pagination.SortOrder;
import io.github.firasrg.apikit.core.service.CrudService;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Verifies that the default-method bindings are picked up by Spring MVC, including generic
 * identifier and body types.
 */
class RestCrudResourceTests {

  private final InMemoryItems service = new InMemoryItems();

  private final MockMvc mvc =
      MockMvcBuilders.standaloneSetup(new ItemController(service))
          .setControllerAdvice(new ApiKitExceptionHandler())
          .build();

  @Test
  void create_shouldReturn201AndBody() throws Exception {
    mvc.perform(
            post("/items").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Mouse\"}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.name").value("Mouse"));
  }

  @Test
  void get_shouldBindUuidPathVariable() throws Exception {
    Item item = service.seed("Mouse");

    mvc.perform(get("/items/{id}", item.id()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("Mouse"));
  }

  @Test
  void get_shouldReturn404Problem_whenMissing() throws Exception {
    mvc.perform(get("/items/{id}", UUID.randomUUID())).andExpect(status().isNotFound());
  }

  @Test
  void update_shouldReturnUpdatedBody() throws Exception {
    Item item = service.seed("Mouse");

    mvc.perform(
            put("/items/{id}", item.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Mouse Pro\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("Mouse Pro"));
  }

  @Test
  void update_shouldReturn404_whenMissing() throws Exception {
    mvc.perform(
            put("/items/{id}", UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Missing\"}"))
        .andExpect(status().isNotFound());
  }

  @Test
  void delete_shouldReturn204() throws Exception {
    Item item = service.seed("Mouse");

    mvc.perform(delete("/items/{id}", item.id())).andExpect(status().isNoContent());
  }

  @Test
  void delete_shouldReturn404_whenMissing() throws Exception {
    mvc.perform(delete("/items/{id}", UUID.randomUUID())).andExpect(status().isNotFound());
  }

  @Test
  void create_shouldReturn400_whenJsonIsMalformed() throws Exception {
    mvc.perform(post("/items").contentType(MediaType.APPLICATION_JSON).content("{"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void search_shouldBindCriteriaAndPaging() throws Exception {
    service.seed("Keyboard");
    service.seed("Monitor");
    service.seed("Mouse");

    mvc.perform(get("/items").param("name", "Mo").param("size", "1").param("sort", "name,desc"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].name").value("Mouse"))
        .andExpect(jsonPath("$.totalElements").value(2))
        .andExpect(jsonPath("$.size").value(1));
  }

  @Test
  void search_shouldReturn400_whenSizeExceedsMaximum() throws Exception {
    mvc.perform(get("/items").param("size", "1000")).andExpect(status().isBadRequest());
  }

  /** Response fixture. */
  @SuppressWarnings("checkstyle:TestClassName")
  record Item(UUID id, String name) {}

  /** Create-request fixture. */
  @SuppressWarnings("checkstyle:TestClassName")
  record CreateItem(String name) {}

  /** Update-request fixture. */
  @SuppressWarnings("checkstyle:TestClassName")
  record UpdateItem(String name) {}

  /** Criteria fixture. */
  @SuppressWarnings("checkstyle:TestClassName")
  record ItemFilter(String name) {}

  /** Controller composed only from the library's binding interfaces. */
  @RestController
  @RequestMapping("/items")
  @SuppressWarnings("checkstyle:TestClassName")
  static class ItemController
      implements RestCrudResource<UUID, CreateItem, UpdateItem, ItemFilter, Item> {

    private final InMemoryItems service;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    ItemController(InMemoryItems service) {
      this.service = service;
    }

    @Override
    public CrudService<UUID, CreateItem, UpdateItem, ItemFilter, Item> crudService() {
      return service;
    }
  }

  /** In-memory service fixture. */
  @SuppressWarnings("checkstyle:TestClassName")
  static class InMemoryItems
      implements CrudService<UUID, CreateItem, UpdateItem, ItemFilter, Item> {

    private final Map<UUID, Item> items = new LinkedHashMap<>();

    Item seed(String name) {
      Item item = new Item(UUID.randomUUID(), name);
      items.put(item.id(), item);
      return item;
    }

    private Item find(UUID id) {
      Item item = items.get(id);
      if (item == null) {
        throw new ResourceNotFoundException("Item", id);
      }
      return item;
    }

    @Override
    public Item get(UUID id) {
      return find(id);
    }

    @Override
    public Item create(CreateItem request) {
      return seed(request.name());
    }

    @Override
    public Item update(UUID id, UpdateItem request) {
      find(id);
      Item updated = new Item(id, request.name());
      items.put(id, updated);
      return updated;
    }

    @Override
    public void delete(UUID id) {
      find(id);
      items.remove(id);
    }

    @Override
    public PageResult<Item> search(ItemFilter filter, PageQuery query) {
      List<Item> all = new ArrayList<>(items.values());
      if (filter != null && filter.name() != null) {
        all.removeIf(item -> !item.name().startsWith(filter.name()));
      }
      Comparator<Item> byName = Comparator.comparing(Item::name);
      boolean desc =
          !query.sort().isEmpty() && query.sort().get(0).direction() == SortOrder.Direction.DESC;
      all.sort(desc ? byName.reversed() : byName);
      int from = Math.min(query.page() * query.size(), all.size());
      int to = Math.min(from + query.size(), all.size());
      return new PageResult<>(all.subList(from, to), query.page(), query.size(), all.size());
    }
  }
}
