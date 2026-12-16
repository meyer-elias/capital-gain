package com.nubank.capitalgain.adapter.cli.in;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.UncheckedIOException;

class JsonMapper {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public String writeValuesAsString(Object object) {
        try {
            return objectMapper.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            throw new UncheckedIOException("Error serializing object to JSON", e);
        }
    }

    public <T> T readValue(String json, Class<T> valueType) {
        try {
            return objectMapper.readValue(json, valueType);
        } catch (JsonProcessingException e) {
            throw new UncheckedIOException("Error deserializing JSON to object", e);
        }
    }
}
