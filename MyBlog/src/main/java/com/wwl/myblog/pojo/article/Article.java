package com.wwl.myblog.pojo.article;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

//文章类
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Article {

    private Integer id;
    private String title;
    private String summary;
    private String content;
    private String coverImage;
    private String categoryId;
    private String userId;
    private Integer viewCount;
    private Integer commentCount;
    private Integer status;
    private Integer isTop;
    private Date createTime;
    private Date updateTime;
}
