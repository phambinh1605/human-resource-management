package com.rm.work_service.controller;

import com.rm.work_service.dto.WorkDTO;
import com.rm.work_service.dto.WorkingLogDTO;
import com.rm.work_service.dto.request.WorkRequest;
import com.rm.work_service.dto.request.WorkSearchRequest;
import com.rm.work_service.service.WorkService;
import com.rm.work_service.service.WorkingLogService;
import com.rm.work_service.utils.ResponseUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Slf4j
public class WorkController {

    final WorkService workService;
    final WorkingLogService workingLogService;

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> findById(@PathVariable String id) {
        Object result = workService.findById(id);
        return ResponseUtils.getResponseEntity(result);
    }

    @GetMapping(value = "/page", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> search(WorkSearchRequest request) {
        Object result = workService.search(request);
        return ResponseUtils.getResponseEntity(result);
    }

    @GetMapping(value = "/work-project/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> getWorksByProjectId(@PathVariable String id) {
        Object result = workService.getWorksByProjectId(id);
        return ResponseUtils.getResponseEntity(result);
    }

    @PostMapping(value = "", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> create(@RequestBody WorkRequest request) {
        Object result = workService.create(request);
        return ResponseUtils.getResponseEntity(result);
    }

    @PatchMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> update(@PathVariable String id,@RequestBody WorkRequest request) {
        Object result = workService.update(id, request);
        return ResponseUtils.getResponseEntity(result);
    }

    @PutMapping(value = "/update-list", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> updateList(@RequestBody List<WorkRequest> requests) {
        Object result = workService.updateList(requests);
        return ResponseUtils.getResponseEntity(result);
    }

    @DeleteMapping(value = "/delete/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> delete(@PathVariable String id) {
        Object result = workService.delete(id);
        return ResponseUtils.getResponseEntity(result);
    }

    @DeleteMapping(value = "/delete-list", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> deleteWorks(@RequestBody List<String> workIds ) {
        this.workService.deleteWorks(workIds);
        return ResponseUtils.getResponseEntity(200, "Delete list of works success!");
    }


}
