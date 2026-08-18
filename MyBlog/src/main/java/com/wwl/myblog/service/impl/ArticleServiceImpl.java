package com.wwl.myblog.service.impl;

import com.wwl.myblog.mapper.ArticleMapper;
import com.wwl.myblog.pojo.article.Article;
import com.wwl.myblog.pojo.article.ArticleDto;
import com.wwl.myblog.service.ArticleService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

@Component
public class ArticleServiceImpl implements ArticleService {

    @Resource
    private ArticleMapper articleMapper;


    @Override
    public List<Article> selectAll() {
        return articleMapper.selectAll();
    }

    @Override
    public Article selectById(int id) {
        return articleMapper.selectById(id);
    }

    //添加文章
    @Override
    public Article insert(ArticleDto articleDto) {
        Article article = new Article();
        article.setTitle(articleDto.getTitle());
        article.setContent(articleDto.getContent());
        article.setSummary(articleDto.getSummary());
        article.setCoverImage(articleDto.getCoverImage());
        article.setCategoryId(articleDto.getCategoryId());
        article.setUserId(articleDto.getUserId());
        article.setViewCount(articleDto.getViewCount());
        article.setCommentCount(articleDto.getCommentCount());
        article.setStatus(articleDto.getStatus());
        article.setIsTop(articleDto.getIsTop());
        article.setCreateTime(new Date());
        article.setUpdateTime(new Date());

        Integer insert = articleMapper.insert(article);
        if (insert >0) {
            return article;
        }
        return null;
    }

    //删除文章
    @Override
    public Integer deleteById(int id) {
        return articleMapper.deleteById(id);
    }

    //修改文章
    @Override
    public Integer updateById(int id, ArticleDto articleDto) {
        Article article = new Article();
        article.setId(id);
        article.setTitle(articleDto.getTitle());
        article.setSummary(articleDto.getSummary());
        article.setContent(articleDto.getContent());
        article.setCoverImage(articleDto.getCoverImage());
        article.setCategoryId(articleDto.getCategoryId());
        article.setUserId(articleDto.getUserId());
        article.setViewCount(articleDto.getViewCount());
        article.setCommentCount(articleDto.getCommentCount());
        article.setStatus(articleDto.getStatus());
        article.setIsTop(articleDto.getIsTop());
        article.setUpdateTime(new Date());

        return articleMapper.updateById(article);
    }
}
