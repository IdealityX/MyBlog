package com.wwl.myblog.pojo.desensitized;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DesensitizedUser {
    private Integer id;
    private String username;
    private String nickname;
    private Integer role;
}
