package com.example.licenseService.entity;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserDto convert(User user);

    User convert(UserDto userDto);

}
