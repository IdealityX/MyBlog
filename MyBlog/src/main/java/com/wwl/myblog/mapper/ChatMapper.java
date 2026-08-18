package com.wwl.myblog.mapper;

import com.wwl.myblog.pojo.article.Article;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ChatMapper {

    //根据id获取当前文章
    @Select("select * from article where id=#{id}")
    Article getArticleById(String id);
}
