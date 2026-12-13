package io.github.firasrg.apikit.spring.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.firasrg.apikit.spring.web.ApiKitExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;

/** Verifies the conditions of {@link ApiKitWebAutoConfiguration}. */
class ApiKitWebAutoConfigurationTests {

  private static final AutoConfigurations CONFIG =
      AutoConfigurations.of(ApiKitWebAutoConfiguration.class);

  private final WebApplicationContextRunner runner =
      new WebApplicationContextRunner().withConfiguration(CONFIG);

  @Test
  void shouldRegisterHandler_byDefault() {
    runner.run(context -> assertThat(context).hasSingleBean(ApiKitExceptionHandler.class));
  }

  @Test
  void shouldBackOff_whenApplicationDefinesHandler() {
    ApiKitExceptionHandler custom = new ApiKitExceptionHandler();

    runner
        .withBean("customHandler", ApiKitExceptionHandler.class, () -> custom)
        .run(
            context ->
                assertThat(context)
                    .hasSingleBean(ApiKitExceptionHandler.class)
                    .getBean(ApiKitExceptionHandler.class)
                    .isSameAs(custom));
  }

  @Test
  void shouldNotRegisterHandler_outsideServletApplication() {
    new ApplicationContextRunner()
        .withConfiguration(CONFIG)
        .run(context -> assertThat(context).doesNotHaveBean(ApiKitExceptionHandler.class));
  }
}
