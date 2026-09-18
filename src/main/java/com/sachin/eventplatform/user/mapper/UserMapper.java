package com.sachin.eventplatform.user.mapper;

import com.sachin.eventplatform.auth.dto.RegisterResponse;
import com.sachin.eventplatform.user.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public RegisterResponse toRegisterResponse(User user){
        return new RegisterResponse(user.getId(),user.getEmail(),user.getName());
    }
}
