package org.delcom.ifs25044springbootcvlens.config;

import org.delcom.ifs25044springbootcvlens.adapter.storage.FileStorage;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Melayani file upload (foto profil dan foto CV) di /uploads/**. */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final FileStorage fileStorage;

    public WebConfig(FileStorage fileStorage) {
        this.fileStorage = fileStorage;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(fileStorage.root().toUri().toString());
    }
}
