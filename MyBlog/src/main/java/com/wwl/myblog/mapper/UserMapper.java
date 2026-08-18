package com.wwl.myblog.mapper;

import com.wwl.myblog.pojo.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@Mapper
public interface UserMapper {

    //登录
    User login(@Param("username") String username);

    //注册
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int register(User user);

    //根据用户名查询用户
    User getUserByUserName(@Param("username") String username);

}