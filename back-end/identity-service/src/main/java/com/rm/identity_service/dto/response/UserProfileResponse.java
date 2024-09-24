package com.rm.identity_service.dto.response;

import com.rm.commonlibrary.enums.Gender;
import com.rm.commonlibrary.enums.RoleType;
import com.rm.commonlibrary.enums.Status;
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
public class UserProfileResponse {
    String userId;
    String username;
    String avatar;
    String fullName;
    String email;
    String phoneNumber;
    String address;
    LocalDate dob;
    String department;
    Gender gender;
    Set<RoleType> roles;
    Status status;
}
