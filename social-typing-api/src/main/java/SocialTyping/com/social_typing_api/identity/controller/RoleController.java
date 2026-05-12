package SocialTyping.com.social_typing_api.identity.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import SocialTyping.com.social_typing_api.common.dto.response.ApiResponse;
import SocialTyping.com.social_typing_api.identity.dto.request.RoleCreatedRequest;
import SocialTyping.com.social_typing_api.identity.dto.request.RoleUpdatedRequest;
import SocialTyping.com.social_typing_api.identity.dto.response.RoleResponse;
import SocialTyping.com.social_typing_api.identity.service.RoleService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@RestController
@RequestMapping("/roles")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RoleController {
    RoleService roleService;

    @PostMapping
    ApiResponse<RoleResponse> createRole(@RequestBody RoleCreatedRequest request){
        return ApiResponse.<RoleResponse>builder()
                .code(1000)
                .result(roleService.createRole(request))
                .build();
    }

    @GetMapping
    ApiResponse<List<RoleResponse>> getAllRoles(){
        return ApiResponse.<List<RoleResponse>>builder()
                .code(1000)
                .result(roleService.getAllRole())
                .build();
    }

    @GetMapping("/{roleName}")
    ApiResponse<RoleResponse> getRole(@PathVariable String roleName){
        return ApiResponse.<RoleResponse>builder()
                .code(1000)
                .result(roleService.getRole(roleName))
                .build();
    }

    @PutMapping("/{roleName}")
    ApiResponse<RoleResponse> updateRole(@PathVariable String roleName, @RequestBody RoleUpdatedRequest request){
        return ApiResponse.<RoleResponse>builder()
                .code(1000)
                .result(roleService.updateRole(roleName, request))
                .build();
    }

    @DeleteMapping("/{roleName}")
    ApiResponse<Void> deleteRole(@PathVariable String roleName){
        roleService.deleteRole(roleName);
        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Role has been successfully deleted")
                .build();
    }
}
