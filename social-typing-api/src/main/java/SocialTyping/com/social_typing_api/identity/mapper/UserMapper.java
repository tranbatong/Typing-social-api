package SocialTyping.com.social_typing_api.identity.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import SocialTyping.com.social_typing_api.identity.dto.request.UserCreatedRequest;
import SocialTyping.com.social_typing_api.identity.dto.response.UserResponse;
import SocialTyping.com.social_typing_api.identity.entity.User;

@Mapper(componentModel = "spring")
public interface UserMapper {
    @Mapping(target = "roles", ignore = true)
    User toUser(UserCreatedRequest userCreatedRequest);
    UserResponse toUserResponse(User user);
    List<UserResponse> toListUsers(List<User> user);
    @Mapping(target = "roles", ignore = true)
    void updateUser(@MappingTarget User user, UserCreatedRequest request);
}
