package com.rm.project_service.utils;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
public class LocalDateDeserializer extends JsonDeserializer<LocalDateTime> {

    @Override
    public LocalDateTime deserialize(JsonParser p, DeserializationContext ctxt)
            throws IOException {
        String input = p.getText().replace("-", "/");
        DateTimeFormatter formatter = DateTimeFormatter.ISO_DATE_TIME;
        log.error(String.valueOf(LocalDateTime.parse(input, formatter)));
        return LocalDateTime.parse(input, formatter);
    }
}
