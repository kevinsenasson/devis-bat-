package com.btpfacture.mapper;

import com.btpfacture.dto.response.UserResponse;
import com.btpfacture.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserResponse toResponse(User user);
}
