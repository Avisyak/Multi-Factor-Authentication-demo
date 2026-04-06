package com.mfa.demo.util;

import com.mfa.demo.dto.response.UserProfileResponse;
import com.mfa.demo.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "role", expression = "java(user.getRole().name())")
    UserProfileResponse toProfileResponse(User user);
}
