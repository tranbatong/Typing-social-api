package SocialTyping.com.social_typing_api.identity.service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import SocialTyping.com.social_typing_api.common.exception.AppException;
import SocialTyping.com.social_typing_api.common.exception.Errorcode;
import SocialTyping.com.social_typing_api.identity.dto.request.UserCreatedRequest;
import SocialTyping.com.social_typing_api.identity.dto.response.UserResponse;
import SocialTyping.com.social_typing_api.identity.entity.Role;
import SocialTyping.com.social_typing_api.identity.entity.User;
import SocialTyping.com.social_typing_api.identity.mapper.UserMapper;
import SocialTyping.com.social_typing_api.identity.repository.RoleRepository;
import SocialTyping.com.social_typing_api.identity.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class UserService {
    UserRepository userRepository;
    RoleRepository roleRepository;
    UserMapper userMapper;
    PasswordEncoder passwordEncoder;

    public UserResponse createUser(UserCreatedRequest request) {
        if(userRepository.existsByEmail(request.getEmail()))
            throw new AppException(Errorcode.USER_EXISTED);

        User user = userMapper.toUser(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        user.setLastLoginAt(LocalDateTime.now());
        List<Role> roles = roleRepository.findAllById(request.getRoles());
        user.setRoles(new HashSet<>(roles));
        return userMapper.toUserResponse(userRepository.save(user));
    }

    public List<UserResponse> getAllUser(){
        return userMapper.toListUsers(userRepository.findAll());
    }

    public UserResponse getUser(String userId){
        return userMapper.toUserResponse(userRepository.findById(userId)
                        .orElseThrow(() -> new AppException(Errorcode.USER_NOT_FOUND)));
    }

    public UserResponse updateUser(String userId, UserCreatedRequest request){
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(Errorcode.USER_NOT_FOUND));

        userMapper.updateUser(user, request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setUpdatedAt(LocalDateTime.now());
        List<Role> roles = roleRepository.findAllById(request.getRoles());
        user.setRoles(new HashSet<>(roles));

        if(request.getRoles().contains("USER"))
        {
            user.setStatus("ACTIVE");
        } else {
            user.setStatus("PENDING");
        }

        return userMapper.toUserResponse(userRepository.save(user));
    }

    public void deleteUser(String userId){
        userRepository.deleteById(userId);
    }

    //
    public UserResponse getMyInfo(){
        String subjectId = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findById(subjectId)
            .orElseThrow(() -> new AppException(Errorcode.USER_NOT_FOUND));

        return userMapper.toUserResponse(user);
    }
}
