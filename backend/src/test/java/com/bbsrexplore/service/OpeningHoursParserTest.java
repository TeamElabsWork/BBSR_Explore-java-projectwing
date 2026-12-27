package com.bbsrexplore.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

class OpeningHoursParserTest {

    private final OpeningHoursParser parser = new OpeningHoursParser(new ObjectMapper());

    @Test
    void parsesAJsonObject() {
        assertThat(parser.parse("{\"monday\": \"10:00-22:00\", \"tuesday\": \"10:00-22:00\"}"))
                .containsEntry("monday", "10:00-22:00")
                .hasSize(2);
    }

    @Test
    void toleratesADoubleEncodedString() {
        assertThat(parser.parse("\"{\\\"monday\\\": \\\"09:00-17:00\\\"}\""))
                .containsEntry("monday", "09:00-17:00");
    }

    @Test
    void unknownOrUnreadableHours_returnNull() {
        assertThat(parser.parse(null)).isNull();
        assertThat(parser.parse("  ")).isNull();
        assertThat(parser.parse("{}")).isNull();
        assertThat(parser.parse("[1, 2]")).isNull();
        assertThat(parser.parse("not json")).isNull();
    }
}
