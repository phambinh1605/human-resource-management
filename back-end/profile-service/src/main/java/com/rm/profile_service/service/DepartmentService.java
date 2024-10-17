package com.rm.profile_service.service;
import com.rm.commonlibrary.enums.ErrorCode;
import com.rm.commonlibrary.exception.AppException;
import com.rm.profile_service.dto.DepartmentDTO;
import com.rm.profile_service.entity.Department;
import com.rm.profile_service.entity.UserProfile;
//import com.rm.profile_service.repository.DepartmentMemberRepository;
import com.rm.profile_service.repository.DepartmentRepository;
import com.rm.profile_service.repository.UserProfileRepository;
import com.rm.profile_service.utils.ErrorApp;
import com.rm.profile_service.utils.Exceptions.CustomException;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
@Slf4j
public class DepartmentService {

    final DepartmentRepository departmentRepository;
//    final DepartmentMemberRepository departmentMemberRepository;
    final ModelMapper modelMapper;
    final UserProfileRepository userProfileRepository;

    public Department create(DepartmentDTO payload) {
        var departmentTemp = modelMapper.map(payload, Department.class);
        departmentTemp.setId(UUID.randomUUID().toString());
        departmentTemp.setUsed(1);
        if (payload.getMemberIds() != null) {
            List<UserProfile> members = payload.getMemberIds()
                    .stream()
                    .map(this.userProfileRepository::getUserProfileByUserId).collect(Collectors.toList());
            departmentTemp.setMembers(members);
        }
        return departmentRepository.save(departmentTemp);
    }

    public Department update(String id, DepartmentDTO payload) {
        Department existingDepartment = departmentRepository.findById(id)
                .orElseThrow(() -> new CustomException("Department not found"));
        // exclude the 'id' from being mapped
        modelMapper.typeMap(DepartmentDTO.class, Department.class).addMappings(mapper -> {
            mapper.skip(Department::setId);
        });

        modelMapper.map(payload, existingDepartment);
        if (payload.getMemberIds() != null) {
            updateMembers(id, payload.getMemberIds());
        }
        return departmentRepository.save(existingDepartment);
    }

    public Department findById(String id) {
        return departmentRepository.findById(id).orElseThrow(() -> new CustomException(ErrorApp.NOT_FOUND));
    }

    public List<Department> findAll(){
        List<Department> departments = this.departmentRepository.findAll();
        return departments.stream().filter(d -> d.getUsed() != null && d.getUsed().equals(1)).collect(Collectors.toList());
    }


    public void updateMembers(String departmentId, List<String> newMemberIds) {
        Department department = departmentRepository.findById(departmentId).orElseThrow(() -> new CustomException(ErrorApp.NOT_FOUND));
        List<UserProfile> newMembers = newMemberIds
                .stream()
                .map(this.userProfileRepository::getUserProfileByUserId).toList();
        department.setMembers(newMembers);
        departmentRepository.save(department);
    }



    public void pushNewMember(String departmentId, String memberId){
        Department department = departmentRepository.findById(departmentId).orElseThrow(() -> new CustomException(ErrorApp.NOT_FOUND));
        UserProfile newMember = this.userProfileRepository.getUserProfileByUserId(memberId);
        if (newMember == null) {
            throw new AppException(ErrorCode.PROFILE_NOT_FOUND);

        }
        log.error(newMember.toString());
        List<UserProfile> memberList = department.getMembers();
        memberList.add(newMember);
        department.setMembers(memberList);
        departmentRepository.save(department);
    }


    @Transactional
    public Department delete(String id) {
        Department department = departmentRepository.findByIdWithMembers(id).orElseThrow(() -> new CustomException(ErrorApp.NOT_FOUND));
        if (department.getUsed().equals(0)) {
            throw new CustomException("Already deleted");
        }
        if(!department.getMembers().isEmpty()) {
           department.getMembers().clear();
            log.error(Arrays.toString(department.getMembers().toArray()));
        }
        if(department.getParentDepartmentId() == null || department.getParentDepartmentId().isEmpty()){
            List<Department> departments = this.departmentRepository.findAllByParentDepartmentId(id);
            departments.forEach(d -> d.setParentDepartmentId(null));
        }
        department.setUsed(0);
        return departmentRepository.save(department);
    }



//    public void deleteByDepartment(Department department) {
//        departmentMemberRepository.findAllByDepartmentIdAndUsed(department.getId(), department.getUsed()).forEach(entity -> {
//            if (entity.getUsed().equals(0)) {
//                throw new CustomException("Already deleted");
//            }
//            entity.setUsed(0);
//            departmentMemberRepository.save(entity);
//        });
//    }

    public Page<Department> search(Pageable pageable) {
        if (pageable == null || pageable.isUnpaged()) {
            return departmentRepository.search(Pageable.unpaged());
        }
        return departmentRepository.search(pageable);
    }
}
