package com.example.base.utils;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Map;

/**
 * Utility class for safe null-check parsing of various data types from request parameters.
 */
public class ParseDataTypes {

    /**
     * Safely gets a String value from Map or returns null if key doesn't exist.
     * @param params Map containing key-value pairs
     * @param key Key to look up
     * @return String value or null
     */
    public static String getStringOrNull(Map<String, String> params, String key) {
        return params.getOrDefault(key, null);
    }

    /**
     * Parses String to BigDecimal safely.
     * @param value String to parse
     * @return Parsed BigDecimal or null if empty/invalid
     */
    public static BigDecimal parseBigDecimal(String value) {
        if (value == null || value.trim().isEmpty()) return null;
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Parses String to Short safely.
     * @param value String to parse
     * @return Parsed Short or null if empty/invalid
     */
    public static Short parseShort(String value) {
        if (value == null || value.trim().isEmpty()) return null;
        try {
            return Short.valueOf(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Parses String to OffsetDateTime using "yyyy-MM-dd HH:mm:ss" format.
     * @param dateString Date string to parse
     * @return Parsed OffsetDateTime or null if empty
     * @throws DateTimeParseException if format is invalid
     */
    public static OffsetDateTime parseDateTime(String dateString) throws DateTimeParseException {
        if (dateString == null || dateString.trim().isEmpty()) return null;

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                .withZone(ZoneId.systemDefault());

        // Parse as ZonedDateTime first, then convert to OffsetDateTime
        ZonedDateTime zonedDateTime = ZonedDateTime.parse(dateString, formatter);
        return zonedDateTime.toOffsetDateTime();
    }
}

