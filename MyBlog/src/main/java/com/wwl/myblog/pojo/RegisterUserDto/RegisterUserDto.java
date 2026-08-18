package com.wwl.myblog.pojo.RegisterUserDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegisterUserDto {
    private String username;
    private String password;
    private String nickname;
    private String avatar;
    private String bio;
    private String email;
}
