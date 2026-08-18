
package com.wwl.myblog.controller;


import com.wwl.myblog.Utils.DesensitizedUtils;
import com.wwl.myblog.configuration.LoginInterceptor;
import com.wwl.myblog.pojo.RegisterUserDto.RegisterUserDto;
import com.wwl.myblog.pojo.ResultUtils.Result;
import com.wwl.myblog.pojo.desensitized.DesensitizedUser;
import com.wwl.myblog.pojo.User;
import com.wwl.myblog.service.impl.UserServiceImpl;
import io.micrometer.common.util.StringUtils;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpSession;
import org.apache.ibatis.annotations.Param;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 用户 UserService
 */
@RestController
@RequestMapping("/wwl/user")
public class UserController {

    @Resource
    private UserServiceImpl userServiceImpl;

    //登录
    @PostMapping("/login")
    public Result<DesensitizedUser> login(@Param("username") String username,
                                          @Param("pwd") String pwd,
                                          HttpSession session) {

        // 1. 参数校验(并且实现登录)
        if (StringUtils.isBlank(username) || StringUtils.isBlank(pwd))
            return Result.fail(400, "用户名或密码不能为空");

        //查询当前用户是否存在（存在就继续往下去执行登录操作）
        if (userServiceImpl.getUserByUsername(username) == null)
            return Result.fail("当前用户名不存在，请注册...");
        User login = userServiceImpl.login(username.trim(), pwd.trim());


        if (login == null) {
            return Result.fail("用户名或密码错误，请重新输入");
        }
        //2.登录成功后 注册redis(可以完善)

        //3.保存session(返回脱敏对象)
        DesensitizedUser desensitizedUser = DesensitizedUtils.buildDesensitizedUser(login);
        session.setAttribute(LoginInterceptor.SESSION_KEY, desensitizedUser);

        return Result.success("登录成功,即将跳转...", desensitizedUser);

    }

    //注册
    @PostMapping("/register")
    public Result<DesensitizedUser> register(@RequestBody RegisterUserDto registeruserdto) {
        User user = userServiceImpl.register(registeruserdto);
        if (user != null) {
            DesensitizedUser desensitizedUser = DesensitizedUtils.buildDesensitizedUser(user);
            return Result.success("注册成功", desensitizedUser);
        }
        return Result.fail("注册失败,当前用户名已经被注册，请重新输入");
    }


    //注销
    @GetMapping("/logout")
    public Result<Map<String, Object>> logout(HttpSession session) {
        session.removeAttribute(LoginInterceptor.SESSION_KEY);
        return Result.success("注销成功");
    }

}
