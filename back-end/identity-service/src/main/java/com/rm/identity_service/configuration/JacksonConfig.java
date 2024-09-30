//package com.rm.identity_service.configuration;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.fasterxml.jackson.databind.cfg.CoercionInputShape;
//import com.fasterxml.jackson.databind.cfg.CoercionAction;
//import com.rm.commonlibrary.enums.UserStatus;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//@Configuration
//public class JacksonConfig {
//
//    @Bean
//    public ObjectMapper objectMapper() {
//        ObjectMapper mapper = new ObjectMapper();
//        // Cấu hình Jackson để cho phép chuỗi rỗng chuyển thành null cho Enum
//        mapper.coercionConfigFor(UserStatus.class)
//                .setCoercion(CoercionInputShape.EmptyString, CoercionAction.AsNull);
//        return mapper;
//    }
//}
