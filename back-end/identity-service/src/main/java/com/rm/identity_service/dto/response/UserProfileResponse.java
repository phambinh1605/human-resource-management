package com.rm.identity_service.dto.response;

import com.rm.commonlibrary.enums.RoleType;
import com.rm.commonlibrary.enums.UserStatus;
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
public class UserProfileResponse {
    String userId;
    String username;
    String avatar;
    String fullName;
    String email;
    String phoneNumber;
    String address;
    UserStatus userStatus;
    LocalDate dob;
    List<String> departmentIds;
    Set<RoleType> roles;
}
