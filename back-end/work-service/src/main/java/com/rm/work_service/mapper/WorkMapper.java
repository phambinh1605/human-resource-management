package com.rm.work_service.mapper;


import com.rm.work_service.dto.request.WorkRequest;
import com.rm.work_service.dto.response.WorkResponse;
import com.rm.work_service.entity.Work;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface WorkMapper {
    Work toWork (WorkRequest request);
    WorkResponse toWorkResponse (Work work);
}
