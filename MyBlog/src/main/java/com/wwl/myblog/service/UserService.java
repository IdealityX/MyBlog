package com.wwl.myblog.service;

import com.wwl.myblog.pojo.RegisterUserDto.RegisterUserDto;
import com.wwl.myblog.pojo.User;
import org.springframework.stereotype.Component;

@Component
public interface UserService {
    User login(String username, String encryptPwd);

    User register(RegisterUserDto user);

    User getUserByUsername(String username);
}
