package com.wwl.myblog.pojo.category;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//文章类别表
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Category {
    private Integer id;
    private String categoryName;
    private Integer sort;
    private String createTime;
    private String updateTime;
}
