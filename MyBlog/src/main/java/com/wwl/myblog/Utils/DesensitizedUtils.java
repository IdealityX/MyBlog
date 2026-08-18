package com.wwl.myblog.Utils;


import com.wwl.myblog.pojo.desensitized.DesensitizedUser;
import com.wwl.myblog.pojo.User;

public class DesensitizedUtils {

    public static DesensitizedUser buildDesensitizedUser(User user){
        DesensitizedUser desensitizedUser = new DesensitizedUser();
        desensitizedUser.setId(user.getId());
        desensitizedUser.setUsername(user.getUsername());
        desensitizedUser.setNickname(user.getNickname());
        desensitizedUser.setRole(user.getRole());
        return desensitizedUser;
    }
}
