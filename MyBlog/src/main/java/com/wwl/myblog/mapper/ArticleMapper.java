package com.wwl.myblog.mapper;

import java.util.List;
import com.wwl.myblog.pojo.article.Article;
import com.wwl.myblog.pojo.article.ArticleDto;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ArticleMapper {

    //查询所有
    List<Article> selectAll();

    Article selectById(int id);

    Integer insert(Article article);

    //删除文章
    Integer deleteById(int id);

    //修改文章
    Integer updateById(Article article);
}
