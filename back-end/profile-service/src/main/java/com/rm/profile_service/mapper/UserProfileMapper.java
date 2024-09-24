package com.rm.profile_service.mapper;


import com.rm.profile_service.dto.request.ProfileCreationRequest;
import com.rm.profile_service.dto.response.UserProfileResponse;
import com.rm.profile_service.entity.UserProfile;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface UserProfileMapper {
    @Mapping(target = "username", ignore = true)
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "avatar", ignore = true)
    void updateUserProfileFromRequest(ProfileCreationRequest request, @MappingTarget UserProfile userProfile);

    UserProfile toUserProfile(ProfileCreationRequest request);

    UserProfileResponse toUserProfileResponse(UserProfile userProfile);
}
