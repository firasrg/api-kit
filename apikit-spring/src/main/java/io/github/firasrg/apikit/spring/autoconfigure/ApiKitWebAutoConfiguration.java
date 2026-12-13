package io.github.firasrg.apikit.spring.autoconfigure;

import io.github.firasrg.apikit.spring.web.ApiKitExceptionHandler;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;

/** Registers apikit's web defaults in servlet applications. */
@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class ApiKitWebAutoConfiguration {

  /** Creates the auto-configuration. */
  public ApiKitWebAutoConfiguration() {}

  @Bean
  @ConditionalOnMissingBean
  ApiKitExceptionHandler apiKitExceptionHandler() {
    return new ApiKitExceptionHandler();
  }
}
