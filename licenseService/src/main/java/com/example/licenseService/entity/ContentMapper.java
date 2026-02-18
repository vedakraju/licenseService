package com.example.licenseService.entity;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ContentMapper {

    ContentDto convert(Content content);

    Content convert(ContentDto comboDto);

}
