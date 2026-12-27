package com.pouya.task_management_api.user;
import com.pouya.task_management_api.user.dto.UserResponse;
import org.springframework.stereotype.Component;
@Component
public class UserMapper {
    public UserResponse toResponse(User user) {
        return new UserResponse(user.getId(),
                user.getName(),
                user.getEmail(),
                user.getCreatedAt());
    }

}
