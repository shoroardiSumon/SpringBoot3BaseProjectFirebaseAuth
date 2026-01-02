package com.example.base.config.converter;

import org.springframework.core.convert.converter.Converter;
import org.springframework.web.multipart.MultipartFile;
/*
 * Converter to handle empty string inputs for MultipartFile fields.
 * This converter will throw an exception if a non-empty string is provided,
 * as MultipartFile should not be populated from text input.
 */
public class StringToMultipartFileConverter implements Converter<String, MultipartFile> {
    @Override
    public MultipartFile convert(String source) {
        // Handle all cases where the field exists but has no file
        if (source == null || source.isEmpty() || "null".equals(source)) {
            return null;
        }
        throw new IllegalArgumentException("Text input not allowed for file fields");
    }

    // No other methods needed!
}
