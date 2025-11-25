package org.example.morocco_ascendant_platform.mapper;

import org.example.morocco_ascendant_platform.dto.UserDto;
import org.example.morocco_ascendant_platform.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface UserMapper {
    UserDto toUserDto(User user);

    @Mapping(target = "password", ignore = true)
    @Mapping(target = "enabled", ignore = true)
    User toUserEntity(UserDto userDto);
}
