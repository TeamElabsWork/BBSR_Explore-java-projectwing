package com.bbsrexplore.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Reads the places.opening_hours JSON text into a map. Returns null when hours are unknown or unreadable. */
@Component
public class OpeningHoursParser {

    private static final Logger log = LoggerFactory.getLogger(OpeningHoursParser.class);

    private final ObjectMapper objectMapper;

    public OpeningHoursParser(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public Map<String, Object> parse(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            JsonNode node = objectMapper.readTree(json);
            if (node.isTextual()) { // tolerate a double-encoded JSON string
                node = objectMapper.readTree(node.asText());
            }
            if (!node.isObject() || node.isEmpty()) {
                return null;
            }
            return objectMapper.convertValue(node, new TypeReference<LinkedHashMap<String, Object>>() { });
        } catch (JsonProcessingException e) {
            log.warn("Could not parse opening_hours JSON: {}", e.getOriginalMessage());
            return null;
        }
    }
}
