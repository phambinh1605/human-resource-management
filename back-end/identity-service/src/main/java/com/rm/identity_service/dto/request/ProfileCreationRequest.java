package com.rm.identity_service.dto.request;

import com.rm.commonlibrary.enums.Gender;
import com.rm.commonlibrary.enums.RoleType;
import com.rm.commonlibrary.enums.UserStatus;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import java.time.LocalDate;
import java.util.List;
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
    UserStatus userStatus;
    LocalDate dob;
    Set<RoleType> roles;
    String avatar;
    List<String> departmentIds;
}

