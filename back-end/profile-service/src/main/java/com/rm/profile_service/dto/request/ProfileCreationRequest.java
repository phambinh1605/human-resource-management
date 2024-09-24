package com.rm.profile_service.dto.request;


import com.rm.commonlibrary.enums.Gender;
import com.rm.commonlibrary.enums.RoleType;
import com.rm.commonlibrary.enums.Status;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import java.time.LocalDate;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProfileCreationRequest {
    String userId;
    String username;
    String fullName;
    String email;
    String phoneNumber;
    String address;
    Set<RoleType> roles;
    String avatar;
    LocalDate dob;
    String department;
    Status status;
}
