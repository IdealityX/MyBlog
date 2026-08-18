package com.wwl.myblog.pojo;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//文章类别表
@Data
@AllArgsConstructor
@NoArgsConstructor
public class category {
    private Integer id;
    private String categoryName;
    private Integer sort;
    private String createTime;
    private String updateTime;
}
