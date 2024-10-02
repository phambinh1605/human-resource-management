package com.rm.profile_service.service;

import com.rm.profile_service.dto.DepartmentDTO;
import com.rm.profile_service.entity.Department;
import com.rm.profile_service.entity.DepartmentMember;
import com.rm.profile_service.repository.DepartmentMemberRepository;
import com.rm.profile_service.repository.DepartmentRepository;
import com.rm.profile_service.utils.ErrorApp;
import com.rm.profile_service.utils.Exceptions.CustomException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class DepartmentService {

    final DepartmentRepository departmentRepository;
    final DepartmentMemberRepository departmentMemberRepository;
    final ModelMapper modelMapper;

    public Department create(DepartmentDTO payload) {
        var departmentTemp = modelMapper.map(payload, Department.class);
        departmentTemp.setId(UUID.randomUUID().toString());
        departmentTemp.setUsed(1);
        if (payload.getMemberIds() != null) {
            createMember(departmentTemp.getId(), payload.getMemberIds());
        }
        return departmentRepository.save(departmentTemp);
    }

    public Department update(String id, DepartmentDTO payload) {
        Department existingDepartment = departmentRepository.findById(id)
                .orElseThrow(() -> new CustomException("Department not found"));

        modelMapper.map(payload, existingDepartment);
        if (payload.getMemberIds() != null) {
            updateMembers(id, payload.getMemberIds());
        }
        return departmentRepository.save(existingDepartment);
    }

    public Department findById(String id) {
        Department department = departmentRepository.findById(id).orElseThrow(() -> new CustomException(ErrorApp.NOT_FOUND));
        department.setDepartmentMembers(departmentMemberRepository.findAllByDepartmentIdAndUsed(department.getId(), department.getUsed()));
        return department;
    }


    private void updateMembers(String departmentId, List<String> newMemberIds) {
        List<DepartmentMember> currentMembers = departmentMemberRepository.findByDepartmentId(departmentId);

        List<String> currentMemberIds = currentMembers.stream()
                .map(DepartmentMember::getMemberId)
                .toList();

        List<DepartmentMember> membersToDelete = currentMembers.stream()
                .filter(member -> !newMemberIds.contains(member.getMemberId()))
                .collect(Collectors.toList());
        departmentMemberRepository.deleteAll(membersToDelete);

        List<String> membersToAdd = newMemberIds.stream()
                .filter(memberId -> !currentMemberIds.contains(memberId))
                .toList();

        if (!membersToAdd.isEmpty()) {
            List<DepartmentMember> departmentMembers = membersToAdd.stream()
                    .map(memberId -> {
                        DepartmentMember departmentMember = new DepartmentMember();
                        departmentMember.setMemberId(memberId);
                        departmentMember.setDepartmentId(departmentId);
                        departmentMember.setId(UUID.randomUUID().toString());
                        departmentMember.setUsed(1);
                        return departmentMember;
                    })
                    .collect(Collectors.toList());

            departmentMemberRepository.saveAll(departmentMembers);
        }
    }


    private void createMember(String id, List<String> getMemberIds) {
        if (getMemberIds != null) {
            List<DepartmentMember> departmentMembers = getMemberIds.stream()
                    .map(memId -> {
                        DepartmentMember departmentMember = new DepartmentMember();
                        departmentMember.setMemberId(memId);
                        return departmentMember;
                    })
                    .collect(Collectors.toList());
            departmentMembers.forEach(item -> {
                        item.setId(UUID.randomUUID().toString());
                        item.setUsed(1);
                        item.setDepartmentId(id);
                    }
            );
            departmentMemberRepository.saveAll(departmentMembers);
        }
    }

    public Department delete(String id) {
        Department department = departmentRepository.findById(id).orElseThrow(() -> new CustomException(ErrorApp.NOT_FOUND));
        if (department.getUsed().equals(0)) {
            throw new CustomException("Already deleted");
        }
        deleteByDepartment(department);
        department.setUsed(0);
        return departmentRepository.save(department);
    }

    private void deleteByDepartment(Department department) {
        departmentMemberRepository.findAllByDepartmentIdAndUsed(department.getId(), department.getUsed()).forEach(entity -> {
            if (entity.getUsed().equals(0)) {
                throw new CustomException("Already deleted");
            }
            entity.setUsed(0);
            departmentMemberRepository.save(entity);
        });
    }

    public Page<Department> search(Pageable pageable) {
        if (pageable == null || pageable.isUnpaged()) {
            return departmentRepository.search(Pageable.unpaged());
        }
        return departmentRepository.search(pageable);
    }
}
