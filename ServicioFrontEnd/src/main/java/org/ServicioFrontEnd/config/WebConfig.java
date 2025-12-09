package org.ServicioFrontEnd.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.lang.NonNull;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private static final Logger logger = LoggerFactory.getLogger(WebConfig.class);

    @Override
    public void addResourceHandlers(@NonNull ResourceHandlerRegistry registry) {
        // Expose classpath:/static/ under the /static/ path so templates that
        // reference ../../static/... can load CSS/JS/images as expected.
        registry.addResourceHandler("/static/**")
                .addResourceLocations("classpath:/static/");

        // Expose uploads directory for multimedia files from filesystem
        String moduleDir = System.getProperty("user.dir");
        Path uploadPath;

        logger.info("=== WebConfig Resource Handler Setup ===");
        logger.info("Working directory: {}", moduleDir);

        if (moduleDir.endsWith("2025-tpa-mi-no-grupo-07")) {
            uploadPath = Paths.get(moduleDir, "ServicioFrontEnd/src/main/resources/static/uploads/");
        } else {
            uploadPath = Paths.get(moduleDir, "src/main/resources/static/uploads/");
        }

        String uploadLocation = "file:" + uploadPath.toAbsolutePath().toString() + "/";
        logger.info("Upload path: {}", uploadPath.toAbsolutePath());
        logger.info("Resource location: {}", uploadLocation);
        logger.info("Directory exists: {}", Files.exists(uploadPath));
        logger.info("Directory is readable: {}", Files.isReadable(uploadPath));

        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(uploadLocation);

        logger.info("Resource handler registered for /uploads/** -> {}", uploadLocation);
    }
}
