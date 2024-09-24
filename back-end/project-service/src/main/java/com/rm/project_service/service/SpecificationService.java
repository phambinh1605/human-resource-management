//package com.rm.project_service.service;
//
//
//import com.rm.commonlibrary.enums.Status;
//import com.rm.project_service.entity.UserProfile;
//import jakarta.persistence.criteria.CriteriaBuilder;
//import jakarta.persistence.criteria.CriteriaQuery;
//import jakarta.persistence.criteria.Root;
//import lombok.AccessLevel;
//import lombok.RequiredArgsConstructor;
//import lombok.experimental.FieldDefaults;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.data.jpa.domain.Specification;
//import org.springframework.stereotype.Service;
//
//@Service
//@RequiredArgsConstructor
//@Slf4j
//@FieldDefaults(level = AccessLevel.PRIVATE)
//public class SpecificationService {
//
//
//    //search by name
//    public static Specification<UserProfile> hasName(String name){
//        return(Root<UserProfile> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) -> {
//            if(name == null || name.isEmpty()) {
//                return criteriaBuilder.conjunction();
//            }
//            return criteriaBuilder.like(criteriaBuilder.lower(root.get("fullName")), "%" + name.toLowerCase() + "%");
//        };
//    }
//
//    //filtering fy roles
//    public static Specification<UserProfile> hasRole(String role) {
//        return (Root<UserProfile> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) -> {
//            if (role == null || role.isEmpty()) {
//                return criteriaBuilder.conjunction(); // No filter if role is null or empty
//            }
//            else {
//                String roleTypeString = "\"" + role + "\""; // Wrap roleType in quotes to match JSON format
//                // Construct JSON_CONTAINS function as a Predicate
//                return criteriaBuilder.equal(
//                        criteriaBuilder.function(
//                                "JSON_CONTAINS",
//                                Boolean.class,
//                                root.get("roles"), // JSON column
//                                criteriaBuilder.literal(roleTypeString), // Role to check for
//                                criteriaBuilder.literal("$") // JSON path to root
//                        ),
//                        true // JSON_CONTAINS returns boolean, so compare with true
//                );
//            }
//        };
//    }
//
//
//
//    // filter by status
//    public static Specification<UserProfile> hasStatus(String status){
//        return (Root<UserProfile> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) -> {
//            if (status == null || status.isEmpty()) {
//                return criteriaBuilder.conjunction(); // No filter if status is null or empty
//            }
//            Status statusEnum;
//            try {
//                statusEnum = Status.valueOf(status.toUpperCase()); // Convert string to enum
//            } catch (IllegalArgumentException e) {
//                return criteriaBuilder.disjunction(); // No match if enum conversion fails
//            }
//
//            return criteriaBuilder.equal(root.get("status"), statusEnum);
//        };
//    }
//}
