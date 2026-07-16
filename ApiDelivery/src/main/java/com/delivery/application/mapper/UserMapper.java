package com.delivery.application.mapper;

import com.delivery.application.dto.auth.UserResponse;
import com.delivery.domain.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserResponse toResponse(User user);
}
