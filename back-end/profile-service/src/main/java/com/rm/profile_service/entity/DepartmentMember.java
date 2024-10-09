//package com.rm.profile_service.entity;
//
//import jakarta.persistence.Entity;
//import jakarta.persistence.Id;
//import jakarta.persistence.JoinColumn;
//import jakarta.persistence.ManyToOne;
//import lombok.*;
//import lombok.experimental.FieldDefaults;
//
//@Getter
//@Setter
//@Builder
//@NoArgsConstructor
//@AllArgsConstructor
//@FieldDefaults(level = AccessLevel.PRIVATE)
//@Entity
//public class DepartmentMember extends BaseEntity{
//    @Id
//    String id;
//
//    String departmentId;
//
//    String memberId;

//    @ManyToOne
//    @JoinColumn(name = "departmentId", insertable = false, updatable = false) // Foreign key in DepartmentMember
//    private Department department;
//
//    @ManyToOne
//    @JoinColumn(name = "memberId", insertable = false, updatable = false) // Foreign key referencing Profile
//    private UserProfile profile;
//}
