package com.example.youtubevideosearch.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Converts the ISO-8601 publishTime from the API into a readable date. */
public final class DateFormatUtils {

    private static final String OUTPUT_PATTERN = "MMM d, yyyy";

    private DateFormatUtils() {
        // Utility class: no instances.
    }

    /**
     * Example input: "2024-05-10T12:34:56Z" -> "May 10, 2024".
     * Returns null if the value cannot be parsed so the caller can show a localized fallback.
     */
    public static String formatPublishTime(String publishTime) {
        if (publishTime == null || publishTime.trim().isEmpty()) {
            return null;
        }

        try {
            // Remove optional fractional seconds and normalize the UTC / offset suffix.
            String cleaned = publishTime.trim()
                    .replaceAll("\\.\\d+", "")
                    .replaceAll("([+-]\\d\\d):(\\d\\d)$", "$1$2")
                    .replace("Z", "+0000");

            SimpleDateFormat inputFormat =
                    new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ", Locale.US);
            inputFormat.setLenient(false);
            Date date = inputFormat.parse(cleaned);
            if (date == null) {
                return null;
            }

            // Use Locale.US for consistent English month names in the English UI.
            SimpleDateFormat outputFormat =
                    new SimpleDateFormat(OUTPUT_PATTERN, Locale.US);
            return outputFormat.format(date);
        } catch (ParseException e) {
            return null;
        }
    }
}
