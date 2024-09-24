package com.rm.identity_service.mapper;

import com.rm.identity_service.dto.request.ProfileCreationRequest;
import com.rm.identity_service.dto.request.UserCreationRequest;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProfileMapper {
    ProfileCreationRequest toProfileCreationRequest(UserCreationRequest request);
}
