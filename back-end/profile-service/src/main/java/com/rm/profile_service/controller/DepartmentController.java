package com.rm.profile_service.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rm.profile_service.dto.DepartmentDTO;
import com.rm.profile_service.service.DepartmentService;
import com.rm.profile_service.utils.Constants;
import com.rm.profile_service.utils.ErrorApp;
import com.rm.profile_service.utils.ResponseUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequestMapping("")
public class DepartmentController {

    final DepartmentService departmentService;
    final ObjectMapper objectMapper;

    @GetMapping(value = "/department", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> findById(@RequestParam String id) {
        Object result = departmentService.findById(id);
        return ResponseUtils.getResponseEntity(result);
    }

    @GetMapping(value = "/departments", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> findAll() {
        Object result = departmentService.findAll();
        return ResponseUtils.getResponseEntity(result);
}
    @GetMapping(value = "/department/page", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> search(Pageable pageable) {
        Object result = departmentService.search(pageable);
        return ResponseUtils.getResponseEntity(result);
    }

    @PostMapping(value = "/department", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> create(@RequestBody DepartmentDTO payload) {
        Object result = departmentService.create(payload);
        return ResponseUtils.getResponseEntity(result);
    }

    @DeleteMapping(value = "/department/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> delete(@PathVariable String id) {
        Object result = departmentService.delete(id);
        return ResponseUtils.getResponseEntity(result);
    }

    @PatchMapping(value = "/department/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> update(@PathVariable String id, @RequestBody DepartmentDTO payload) {
        Object result = departmentService.update(id, payload);
        return ResponseUtils.getResponseEntity(result);
    }

//    @KafkaListener
//    public ResponseEntity<Object> listen(String message) {
//        try{
//            JsonNode jsonNode = objectMapper.readTree(message);
//            // Extract userId and other fields
//            String userId = jsonNode.get("userId").asText();
//            String departmentId = jsonNode.get("departmentId").asText();
//            List<String> userIds = Collections.singletonList(userId);
//            this.departmentService.updateMembers(departmentId, userIds);
//            return ResponseUtils.getResponseEntity(200, "Update department's member success", HttpStatus.OK);
//        } catch (Exception e) {
//            return ResponseUtils.getResponseEntity(ErrorApp.BAD_REQUEST, HttpStatus.BAD_REQUEST);
//        }
//    }
}
