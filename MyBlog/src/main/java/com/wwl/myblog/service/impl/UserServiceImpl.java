package com.wwl.myblog.service.impl;

import com.wwl.myblog.configuration.BCryptUtil;
import com.wwl.myblog.mapper.UserMapper;
import com.wwl.myblog.pojo.RegisterUserDto.RegisterUserDto;
import com.wwl.myblog.pojo.User;
import com.wwl.myblog.service.UserService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class UserServiceImpl implements UserService {

    @Resource
    private UserMapper userMapper;

    //login
    @Override
    public User login(String username, String pwd) {
        //没有当前用户就为null
        User userByUserName = userMapper.getUserByUserName(username);
        if(userByUserName==null){
            return null;
        }

        User loginUser = userMapper.login(username);
        if (BCryptUtil.checkPassword(pwd, loginUser.getPassword())) {
            return loginUser;
        }

        return null;
    }


    //register
    @Override
    public User register(RegisterUserDto user) {
        User login = userMapper.getUserByUserName(user.getUsername());
        if (login != null) {
            return null;//说明用户名重复
        }

        //返回注册好的对象，跳转到登录页面
        User newUser = new User();
        newUser.setUsername(user.getUsername().trim());
        newUser.setPassword(BCryptUtil.encryptPassword(user.getPassword().trim())); // ✅ 只加密一次
        newUser.setNickname(user.getNickname());
        newUser.setAvatar(user.getAvatar());
        newUser.setBio(user.getBio());
        newUser.setEmail(user.getEmail());
        newUser.setCreateTime(new Date());
        newUser.setUpdateTime(new Date());
        newUser.setRole(0);

        int rows = userMapper.register(newUser);
        if (rows > 0) {
            return newUser;
        }
        return null;
    }

    @Override
    public User getUserByUsername(String username) {
        return userMapper.getUserByUserName(username);
    }


}



