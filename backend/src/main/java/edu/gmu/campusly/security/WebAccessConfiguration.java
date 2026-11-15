package edu.gmu.campusly.security;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;
@Configuration
public class WebAccessConfiguration implements WebMvcConfigurer {
 private final ApiAccessInterceptor interceptor;
 public WebAccessConfiguration(ApiAccessInterceptor interceptor) { this.interceptor=interceptor; }
 @Override public void addInterceptors(InterceptorRegistry registry) { registry.addInterceptor(interceptor).addPathPatterns("/api/**"); }
}

