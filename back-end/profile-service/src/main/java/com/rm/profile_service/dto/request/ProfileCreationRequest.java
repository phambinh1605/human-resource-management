package com.rm.profile_service.dto.request;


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
public class ProfileCreationRequest {
    String userId;
    String username;
    String fullName;
    String email;
    String phoneNumber;
    String address;
    Set<RoleType> roles;
    UserStatus userStatus;
    String avatar;
    LocalDate dob;
    List<String> departmentIds;
}
