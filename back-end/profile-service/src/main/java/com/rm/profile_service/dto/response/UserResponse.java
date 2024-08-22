package com.rm.profile_service.dto.response;


import com.rm.profile_service.enums.Gender;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.time.Instant;
import java.util.Set;


@Getter
@Setter
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserResponse {
    String username;
    String password;
    String fullName;
    String email;
    String phoneNumber;
    String address;
    @Enumerated(EnumType.STRING)
    Gender gender;
    Set<String> roles;
    Instant deletedAt;
    Instant updatedAt;
}
