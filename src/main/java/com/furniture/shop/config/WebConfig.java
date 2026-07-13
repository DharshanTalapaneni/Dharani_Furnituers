package com.furniture.shop.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Serve static resources (CSS, JS, Images)
        registry
                .addResourceHandler("/css/**", "/js/**", "/images/**")
                .addResourceLocations("classpath:/static/css/", "classpath:/static/js/", "classpath:/static/images/")
                .setCachePeriod(3600);

        // Serve uploaded product images from file system (outside target folder for persistence)
        registry
                .addResourceHandler("/uploads/products/**")
                .addResourceLocations("file:uploads/products/")
                .setCachePeriod(0); // No cache during development

        System.out.println("========================================");
        System.out.println("✓ Resource Handlers Configured");
        System.out.println("========================================");
        System.out.println("Static Resources: /css/**, /js/**, /images/**");
        System.out.println("Product Images: /uploads/products/**");
        System.out.println("Image Location: " + new File("uploads/products/").getAbsolutePath());
        System.out.println("========================================");
    }
}