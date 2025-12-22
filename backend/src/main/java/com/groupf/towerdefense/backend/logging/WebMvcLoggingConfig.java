package com.groupf.towerdefense.backend.logging;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcLoggingConfig implements WebMvcConfigurer {
  private final ApiLoggingInterceptor apiLoggingInterceptor;

  public WebMvcLoggingConfig(ApiLoggingInterceptor apiLoggingInterceptor) {
    this.apiLoggingInterceptor = apiLoggingInterceptor;
  }

  @Override
  public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(apiLoggingInterceptor);
  }
}
