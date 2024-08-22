package com.rm.identity_service.dto.response;

 import com.rm.identity_service.enums.RoleType;
 import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class RoleResponse {
    @Enumerated(value = EnumType.STRING)
    RoleType roleType;
}
