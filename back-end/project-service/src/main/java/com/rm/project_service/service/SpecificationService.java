package com.rm.project_service.service;


import com.rm.commonlibrary.enums.ProjectStatus;
import com.rm.project_service.entity.Project;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SpecificationService {


    //search by name
    public static Specification<Project> hasName(String searchTerm){
        return(Root<Project> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) -> {
            if(searchTerm == null || searchTerm.isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            // Build predicates based on conditions
            Predicate namePredicate = criteriaBuilder.conjunction();
            Predicate codePredicate = criteriaBuilder.conjunction();
                namePredicate = criteriaBuilder.like(criteriaBuilder.lower(root.get("projectName")), "%" + searchTerm.toLowerCase() + "%");
                codePredicate = criteriaBuilder.like(criteriaBuilder.lower(root.get("projectCode")), "%" + searchTerm.toLowerCase() + "%");

            // Combine name and code predicates with OR condition
            return criteriaBuilder.or(namePredicate, codePredicate);
        };
    }

        // filter by status
    public static Specification<Project> hasStatus(String status){
        return (Root<Project> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) -> {
            if (status == null || status.isEmpty()) {
                return criteriaBuilder.conjunction(); // No filter if status is null or empty
            }
            ProjectStatus statusEnum;
            try {
                statusEnum = ProjectStatus.valueOf(status.toUpperCase()); // Convert string to enum
            } catch (IllegalArgumentException e) {
                return criteriaBuilder.disjunction(); // No match if enum conversion fails
            }

            return criteriaBuilder.equal(root.get("status"), statusEnum);
        };
    }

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

}
