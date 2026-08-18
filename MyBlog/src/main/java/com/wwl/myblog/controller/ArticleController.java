package com.wwl.myblog.controller;

import com.wwl.myblog.pojo.article.Article;
import com.wwl.myblog.pojo.ResultUtils.Result;
import com.wwl.myblog.pojo.article.ArticleDto;
import com.wwl.myblog.service.impl.ArticleServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 文章
 * 因为是个人博客，只有管理员（作者）能增删改，其他用户只能查看，评论
 * Article
 */
@RestController
@RequestMapping("/wwl/article")
public class ArticleController {

    @Resource
    private ArticleServiceImpl articleServiceImpl;


    /**
     * 查询所有文章
     * @return List<Article>
     */
    @RequestMapping("selectAll")
    public Result<List<Article>> selectAll(){
        List<Article> Articles = articleServiceImpl.selectAll();
       return Articles ==null?Result.fail():Result.success("查询成功", Articles);
    }

    /**
     * 根据 id 查询文章详情
     */
    @GetMapping("/{id}")
    public Result<Article> selectById(@PathVariable int id) {
        Article article = articleServiceImpl.selectById(id);
        return article != null ? Result.success("查询成功", article) : Result.fail("文章不存在");
    }

    /**
     * 添加文章（仅管理员，由 LoginInterceptor 统一校验登录与权限）
     * 成功后返回到首页（并显示刚才增加的为第一条显示）
     */
    @PostMapping("/insert")
    public Result<Article> insertArticle(@RequestBody ArticleDto articleDto){
        Article insert = articleServiceImpl.insert(articleDto);
        return insert != null ? Result.success("添加成功", insert) : Result.fail("添加失败");
    }

    /**
     * 删除文章（仅管理员，由 LoginInterceptor 统一校验）
     */
    @DeleteMapping("/delete/{id}")
    public Result<String> deleteArticle(@PathVariable int id){
        Integer rows = articleServiceImpl.deleteById(id);
        return rows != null && rows > 0 ? Result.success("删除成功") : Result.fail("删除失败，文章不存在");
    }

    /**
     * 修改文章（仅管理员，由 LoginInterceptor 统一校验）
     */
    @PutMapping("/update/{id}")
    public Result<String> updateArticle(@PathVariable int id, @RequestBody ArticleDto articleDto){
        Integer rows = articleServiceImpl.updateById(id, articleDto);
        return rows != null && rows > 0 ? Result.success("修改成功") : Result.fail("修改失败，文章不存在");
    }
}
