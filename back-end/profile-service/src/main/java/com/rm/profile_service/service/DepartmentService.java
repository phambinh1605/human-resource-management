package com.rm.profile_service.service;


import com.rm.commonlibrary.enums.ErrorCode;
import com.rm.commonlibrary.exception.AppException;
import com.rm.profile_service.dto.request.DepartmentRequest;
import com.rm.profile_service.dto.response.DepartmentResponse;
import com.rm.profile_service.entity.Department;
import com.rm.profile_service.mapper.DepartmentMapper;
import com.rm.profile_service.repository.DepartmentRepository;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class DepartmentService {
    DepartmentMapper departmentMapper;
    DepartmentRepository departmentRepository;

    public DepartmentResponse createDepartment(DepartmentRequest request) {
        Department department = this.departmentMapper.toDepartment(request);
        Department parentDepartment;
        if(request.getParentDepartmentId() != null) {
            parentDepartment = this.departmentRepository.findById(request.getParentDepartmentId())
                    .orElseThrow(() -> new AppException(ErrorCode.DEPARTMENT_NOT_FOUND));
            department.setParentDepartment(parentDepartment);
        }
        return this.departmentMapper.toDepartmentResponse((this.departmentRepository.save(department)));
    }

    @Transactional
    public void deleteDepartment(String id) {
        Department department = this.departmentRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.DEPARTMENT_NOT_FOUND));
        List<Department> childDepartments = this.departmentRepository.findAllByParentDepartment(department);
        for (Department child : childDepartments) {
            child.setParentDepartment(null);  // Set the parent department to null
            departmentRepository.save(child); // Update the child department in the database
        }
        // Now delete the parent department
        departmentRepository.delete(department);
    }

    public List<DepartmentResponse> getDepartmentList() {
        List<Department> departments = this.departmentRepository.findAll();
        return departments.stream().map(this.departmentMapper::toDepartmentResponse).collect(Collectors.toList());
    }
}
