package com.smartinfra.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

import java.io.File;
import java.io.IOException;

/**
 * Replicates two behaviors from server/index.js:
 *
 * 1. app.use('/uploads', express.static(uploadsDir))
 *    -> Serve files from the uploads directory at /uploads/**
 *
 * 2. app.use(express.static(distDir)) + app.get('*', (req, res) => res.sendFile('index.html'))
 *    -> Serve Vite dist/ as static files, fallback all non-API routes to index.html
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${app.uploads.dir:./uploads}")
    private String uploadsDir;

    private static final String DIST_PATH = "../dist/";

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Resolve uploads directory (relative to spring-backend working dir, i.e., server/uploads)
        File uploadsFile = new File(uploadsDir).isAbsolute()
                ? new File(uploadsDir)
                : new File(System.getProperty("user.dir"), uploadsDir);
        uploadsFile.mkdirs();

        // 1. /uploads/** -> uploads directory
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadsFile.getAbsolutePath() + "/");

        // 2. /** -> Vite dist/ with React Router fallback
        File distFile = new File(System.getProperty("user.dir"), DIST_PATH);
        if (distFile.exists()) {
            registry.addResourceHandler("/**")
                    .addResourceLocations("file:" + distFile.getAbsolutePath() + "/")
                    .resourceChain(true)
                    .addResolver(new PathResourceResolver() {
                        @Override
                        protected Resource getResource(@NonNull String resourcePath,
                                                       @NonNull Resource location) throws IOException {
                            Resource resource = location.createRelative(resourcePath);
                            // If resource exists (JS, CSS, images), serve it directly
                            if (resource.exists() && resource.isReadable()) {
                                return resource;
                            }
                            // Otherwise fallback to index.html for React Router
                            return new FileSystemResource(new File(distFile, "index.html"));
                        }
                    });
        }
    }
}
