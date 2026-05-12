package SocialTyping.com.social_typing_api.identity.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import SocialTyping.com.social_typing_api.common.exception.AppException;
import SocialTyping.com.social_typing_api.common.exception.Errorcode;
import SocialTyping.com.social_typing_api.identity.dto.request.RoleCreatedRequest;
import SocialTyping.com.social_typing_api.identity.dto.request.RoleUpdatedRequest;
import SocialTyping.com.social_typing_api.identity.dto.response.RoleResponse;
import SocialTyping.com.social_typing_api.identity.entity.Role;
import SocialTyping.com.social_typing_api.identity.mapper.RoleMapper;
import SocialTyping.com.social_typing_api.identity.repository.RoleRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RoleService {
    RoleRepository roleRepository;
    RoleMapper roleMapper;

    public RoleResponse createRole(RoleCreatedRequest request){
        if(roleRepository.existsById(request.getRoleName()))
            throw new AppException(Errorcode.ROLE_EXISTED);
        Role role = roleMapper.toRole(request);  
        role.setCreatedAt(LocalDateTime.now());
        role.setUpdatedAt(LocalDateTime.now());

        return roleMapper.toRoleResponse(roleRepository.save(role));
    }

    public RoleResponse updateRole(String nameRole,RoleUpdatedRequest request){
        Role role = roleRepository.findById(nameRole)
                .orElseThrow(() -> new AppException(Errorcode.ROLE_NOT_FOUND));
        roleMapper.updateRole(role, request);
        role.setUpdatedAt(LocalDateTime.now());

        return roleMapper.toRoleResponse(roleRepository.save(role));
    }

    public RoleResponse getRole(String nameRole){
        Role role = roleRepository.findById(nameRole)
                .orElseThrow(() -> new AppException(Errorcode.ROLE_NOT_FOUND));
        return roleMapper.toRoleResponse(role);
    }
    // Dành riêng cho Admin
    public List<RoleResponse> getAllRole(){
        List<Role> roles = roleRepository.findAll();
        return roleMapper.toListRoles(roles);
    }
    public void deleteRole(String nameRole){
        Role role = roleRepository.findById(nameRole)
                .orElseThrow(() -> new AppException(Errorcode.ROLE_NOT_FOUND));
        roleRepository.delete(role);
    }
}
