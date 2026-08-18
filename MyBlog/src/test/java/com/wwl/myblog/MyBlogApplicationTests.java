package com.wwl.myblog;

import com.wwl.myblog.pojo.article.Article;
import com.wwl.myblog.service.impl.ArticleServiceImpl;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
@MapperScan("com.wwl.myblog.mapper")
class MyBlogApplicationTests {

    @Resource
    private ArticleServiceImpl articleimpl;


    @Test
    void contextLoads() {
        List<Article> Articles = articleimpl.selectAll();

        for (Article article : Articles) {
            System.out.println(article);
        }
    }

}
