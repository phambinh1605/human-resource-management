package com.rm.identity_service.dto.request;

import com.rm.identity_service.enums.Gender;
import com.rm.identity_service.enums.RoleType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserCreationRequest {
    @Size(min = 4, message = "USERNAME_INVALID")
    String username;
    @Size(min = 6, message = "PASSWORD_INVALID")
    String password;
    String fullName;
    @Email(message = "INVALID_EMAIL")
    String email;
    String phoneNumber;
    String address;
    @Enumerated(EnumType.STRING)
    Gender gender;
    Set<RoleType> roleTypes;
}
