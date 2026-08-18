package com.wwl.myblog.service;

import com.wwl.myblog.pojo.article.Article;
import com.wwl.myblog.pojo.article.ArticleDto;

import java.util.List;

public interface ArticleService {

    //查询所有
    List<Article> selectAll();

    Article selectById(int id);

    //添加文章
    Article insert(ArticleDto article);

    //删除文章
    Integer deleteById(int id);

    //修改文章
    Integer updateById(int id, ArticleDto article);
}
