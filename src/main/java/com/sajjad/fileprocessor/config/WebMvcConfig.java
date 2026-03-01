package com.sajjad.fileprocessor.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

/**
 * Serves the Mofi admin template's static assets from the
 * D:\Sajjad\template\template\assets directory under the /assets/** URL path.
 *
 * In production, copy the assets into src/main/resources/static/assets/
 * instead.
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Serve Mofi template assets from the external template directory
        registry.addResourceHandler("/assets/**")
                .addResourceLocations("file:///D:/Sajjad/template/template/assets/");

        // Fallback: also serve from classpath static (for bundled assets later)
        registry.addResourceHandler("/static/**")
                .addResourceLocations("classpath:/static/");
    }
}
