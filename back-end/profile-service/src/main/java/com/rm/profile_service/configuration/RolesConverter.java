package com.rm.profile_service.configuration;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rm.commonlibrary.enums.RoleType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.util.Set;

@Converter
@RequiredArgsConstructor
public class RolesConverter implements AttributeConverter<Set<RoleType>, String> {
    private final ObjectMapper objectMapper;
    @Override
    public String convertToDatabaseColumn(Set<RoleType> roles) {
        try{
            return objectMapper.writeValueAsString(roles);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error converting roles to JSON", e);
        }
    }

    @Override
    public Set<RoleType> convertToEntityAttribute(String roleJson) {
        try{
            return objectMapper.readValue(roleJson, new TypeReference<Set<RoleType>>() {});
        } catch (IOException e) {
            throw new RuntimeException("Error converting JSON to roles", e);
        }
    }
}

