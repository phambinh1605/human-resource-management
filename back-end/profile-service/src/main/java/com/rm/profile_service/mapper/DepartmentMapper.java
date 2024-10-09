package com.rm.profile_service.mapper;


import com.rm.profile_service.dto.request.DepartmentRequest;
import com.rm.profile_service.dto.response.DepartmentResponse;
import com.rm.profile_service.entity.Department;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

//@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
//public interface DepartmentMapper {
//    @Mapping(target = "parentDepartment", ignore = true)
//    Department toDepartment(DepartmentRequest request);
//
////    @Mapping(target = "parentDepartmentId", source = "parentDepartment.id")
//    DepartmentResponse toDepartmentResponse(Department department);
//}
