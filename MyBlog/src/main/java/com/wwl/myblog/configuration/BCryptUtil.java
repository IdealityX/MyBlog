package com.wwl.myblog.configuration;

import org.mindrot.jbcrypt.BCrypt;

//密码加密
public class BCryptUtil  {

    // 加密（自动加盐）
    public static  String encryptPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    // 验证
    public static boolean checkPassword(String password, String hashedPassword) {
        return BCrypt.checkpw(password, hashedPassword);
    }

}
