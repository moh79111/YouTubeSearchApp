package com.example.youtubevideosearch.utils;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/** Local JVM tests for ISO-8601 date formatting. */
public class DateFormatUtilsTest {

    @Test
    public void formatsUtcPublishTime() {
        assertEquals("May 10, 2024", DateFormatUtils.formatPublishTime("2024-05-10T12:34:56Z"));
    }

    @Test
    public void formatsFractionalSecondsAndOffset() {
        assertEquals("Jan 1, 2023",
                DateFormatUtils.formatPublishTime("2023-01-01T00:00:00.123456+00:00"));
    }

    @Test
    public void returnsNullForNullOrInvalidInput() {
        assertNull(DateFormatUtils.formatPublishTime(null));
        assertNull(DateFormatUtils.formatPublishTime(""));
        assertNull(DateFormatUtils.formatPublishTime("not-a-date"));
    }
}
