package SocialTyping.com.social_typing_api.identity.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

import SocialTyping.com.social_typing_api.identity.dto.request.RoleCreatedRequest;
import SocialTyping.com.social_typing_api.identity.dto.request.RoleUpdatedRequest;
import SocialTyping.com.social_typing_api.identity.dto.response.RoleResponse;
import SocialTyping.com.social_typing_api.identity.entity.Role;

@Mapper(componentModel = "spring")
public interface RoleMapper {
    Role toRole(RoleCreatedRequest request);
    RoleResponse toRoleResponse(Role role);
    List<RoleResponse> toListRoles(List<Role> roles);
    void updateRole(@MappingTarget Role role, RoleUpdatedRequest request);
}
