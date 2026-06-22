package com.project.library.user.internal.service.mapper;

import com.project.library.user.api.dto.UserCredentials;
import com.project.library.user.internal.dto.response.UserResponse;
import com.project.library.user.internal.entity.Permission;
import com.project.library.user.internal.entity.Role;
import com.project.library.user.internal.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "roles", source = "roles", qualifiedByName = "mapRolesToCodes")
    @Mapping(target = "permissions", source = "roles", qualifiedByName = "mapRolesToPermissions")
    UserCredentials toCredentials(User user);

    @Mapping(target = "roles", source = "roles", qualifiedByName = "mapRolesToCodes")
    UserResponse toUserResponse(User user);



    @Named("mapRolesToCodes")
    default Set<String> mapRolesToCodes(Set<Role> roles) {
        if (roles == null) return null;
        return roles.stream()
                .map(Role::getCode)
                .collect(Collectors.toSet());
    }

    @Named("mapRolesToPermissions")
    default Set<String> mapRolesToPermissions(Set<Role> roles) {
        if (roles == null) return null;
        return roles.stream()
                .filter(role -> role.getPermissions() != null)
                .flatMap(role -> role.getPermissions().stream())
                .map(Permission::getCode)
                .collect(Collectors.toSet());
    }

}
