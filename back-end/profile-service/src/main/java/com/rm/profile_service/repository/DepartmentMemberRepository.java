//package com.rm.profile_service.repository;
//
//import com.rm.profile_service.entity.DepartmentMember;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.stereotype.Repository;
//
//import java.util.List;
//
//@Repository
//public interface DepartmentMemberRepository extends JpaRepository<DepartmentMember, String> {
//    List<DepartmentMember> findByDepartmentId(String departmentId);
//    List<DepartmentMember> findAllByDepartmentIdAndUsed(String id, Integer used);
//}
