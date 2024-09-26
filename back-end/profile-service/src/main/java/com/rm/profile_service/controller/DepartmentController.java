package com.rm.profile_service.controller;

import com.rm.profile_service.dto.DepartmentDTO;
import com.rm.profile_service.service.DepartmentService;
import com.rm.profile_service.utils.Constants;
import com.rm.profile_service.utils.ResponseUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequestMapping(Constants.REQUEST_MAPPING_PREFIX)
public class DepartmentController {

    final DepartmentService departmentService;

    @GetMapping(value = "/v1/department", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> findById(@RequestParam String id) {
        Object result = departmentService.findById(id);
        return ResponseUtils.getResponseEntity(result);
    }

    @PostMapping(value = "/v1/department", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> create(@RequestBody DepartmentDTO payload) {
        Object result = departmentService.create(payload);
        return ResponseUtils.getResponseEntity(result);
    }

    @PutMapping(value = "/v1/department/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> delete(@PathVariable String id) {
        Object result = departmentService.delete(id);
        return ResponseUtils.getResponseEntity(result);
    }

    @DeleteMapping(value = "/v1/department/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> update(@PathVariable String id, @RequestBody DepartmentDTO payload) {
        Object result = departmentService.update(id, payload);
        return ResponseUtils.getResponseEntity(result);
    }
}
