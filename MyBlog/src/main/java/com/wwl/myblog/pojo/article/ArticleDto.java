package com.wwl.myblog.pojo.article;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ArticleDto {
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
}
