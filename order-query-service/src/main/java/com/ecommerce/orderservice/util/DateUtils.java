package com.ecommerce.orderservice.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DateUtils {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public static LocalDateTime parseDate(String dateStr) {
        return LocalDateTime.parse(dateStr, FORMATTER);
    }

    public static String formatDate(LocalDateTime date) {
        return date.format(FORMATTER);
    }

}
