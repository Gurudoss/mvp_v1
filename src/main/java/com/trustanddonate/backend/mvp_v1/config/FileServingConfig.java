package com.trustanddonate.backend.mvp_v1.config;

import org.springframework.beans.factory.annotation.Value;
// import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

// ⚠️ DEPRECATED: File serving is now handled securely by SecureFileController.
// @Configuration has been commented out to disable this unsafe static serving.
// @Configuration
public class FileServingConfig implements WebMvcConfigurer {

    @Value("${file.upload.dir:${user.home}/trust-and-donate-uploads}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Dynamically configure the resource handler to serve files from the upload directory.
        // Using Paths.get().toUri() handles OS-specific separators (like backslashes on Windows) correctly.
        String resourceLocation = Paths.get(uploadDir).toUri().toString();

        registry.addResourceHandler("/files/**")
                .addResourceLocations(resourceLocation);
    }
}