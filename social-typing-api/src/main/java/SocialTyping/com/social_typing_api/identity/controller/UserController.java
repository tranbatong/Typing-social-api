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
import SocialTyping.com.social_typing_api.identity.dto.request.UserCreatedRequest;
import SocialTyping.com.social_typing_api.identity.dto.response.UserResponse;
import SocialTyping.com.social_typing_api.identity.service.UserService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserController {
    UserService userService;
    @PostMapping
    ApiResponse<UserResponse> createUser(@RequestBody UserCreatedRequest request){
        return ApiResponse.<UserResponse>builder()
                    .code(1000)
                    .result(userService.createUser(request))
                    .build();
    }

    @GetMapping
    ApiResponse<List<UserResponse>> getAllUser(){
        return ApiResponse.<List<UserResponse>>builder()
            .code(1000)
            .result(userService.getAllUser())
            .build();
    }

    @GetMapping("/{userId}")
    ApiResponse<UserResponse> getUser(@PathVariable String userId){
        return ApiResponse.<UserResponse>builder()
                    .code(1000)
                    .result(userService.getUser(userId))
                    .build();
    }

    @PutMapping("/{userId}")
    ApiResponse<UserResponse> updateUser(@PathVariable String userId, @RequestBody UserCreatedRequest request){
        return ApiResponse.<UserResponse>builder()
                .code(1000)
                .result(userService.updateUser(userId, request))
                .build();
    }

    @DeleteMapping("/{userId}")
    ApiResponse<Void> deleteUser(@PathVariable String userId){
        return ApiResponse.<Void>builder()
                .code(1000)
                .message("User has been successfully deleted")
                .build();
    }
}
