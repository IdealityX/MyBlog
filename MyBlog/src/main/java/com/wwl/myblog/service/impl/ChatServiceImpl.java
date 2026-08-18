package com.wwl.myblog.service.impl;

import com.wwl.myblog.mapper.ChatMapper;
import com.wwl.myblog.pojo.article.Article;
import com.wwl.myblog.service.ChatService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class ChatServiceImpl implements ChatService {

    @Resource
    private ChatMapper chatMapper;

    @Override
    public Article getArticleByID(String id) {
        return chatMapper.getArticleById(id);
    }
}
