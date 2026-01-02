package com.example.base.config;

import com.example.base.config.converter.StringToMultipartFileConverter;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.http.converter.ByteArrayHttpMessageConverter;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * Configuration class for setting up web-related configurations in a Spring Boot application.
 * This class implements WebMvcConfigurer to customize the web MVC configuration.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    /**
     * Adds custom formatters and converters to the Spring application context.
     * This method registers a converter that handles empty string inputs for MultipartFile fields.
     *
     * @param registry the FormatterRegistry to which formatters and converters can be added
     */
    @Override
    public void addFormatters(FormatterRegistry registry) {
        // Explicitly register for String->MultipartFile conversion
        registry.addConverter(new StringToMultipartFileConverter());
    }

    @Override
    public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
        // Ensure multipart processing happens before conversion
        converters.add(new ByteArrayHttpMessageConverter());
        converters.add(new StringHttpMessageConverter());
    }
}

