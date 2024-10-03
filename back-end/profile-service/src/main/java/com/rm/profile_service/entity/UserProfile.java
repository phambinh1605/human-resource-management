package com.rm.profile_service.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.rm.commonlibrary.enums.RoleType;
import com.rm.commonlibrary.enums.UserStatus;
import com.rm.profile_service.configuration.RolesConverter;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;


@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class UserProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String id;
    String userId;
    String username;
    String avatar;
    String fullName;
    String email;
    String phoneNumber;
    String address;
    LocalDate dob;
    UserStatus userStatus;

    @ManyToMany(mappedBy = "members")
    @JsonBackReference
    private List<Department> departments;

    @Column(columnDefinition = "JSON")
    @Convert(converter = RolesConverter.class)
    Set<RoleType> roles;
}
