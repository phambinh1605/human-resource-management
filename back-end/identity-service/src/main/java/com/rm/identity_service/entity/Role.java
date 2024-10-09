package com.rm.identity_service.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.rm.commonlibrary.enums.RoleType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import java.util.HashSet;
import java.util.Set;


@Entity
@Getter
@Setter
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(updatable = false, nullable = false, name = "id")
    Long id;
    @Enumerated(value = EnumType.STRING)
    RoleType roleType;
    @JsonIgnore
    @ManyToMany(mappedBy = "roles")
    Set<User> users = new HashSet<>();
}
