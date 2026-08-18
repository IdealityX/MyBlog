package com.wwl.myblog.controller;

import com.wwl.myblog.pojo.ResultUtils.Result;
import com.wwl.myblog.pojo.comment.CommentDTO;
import com.wwl.myblog.pojo.desensitized.DesensitizedUser;
import com.wwl.myblog.service.CommentService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.wwl.myblog.configuration.LoginInterceptor.SESSION_KEY;

@RestController
@RequestMapping("/wwl/comment")
public class CommentController {

    @Resource
    private CommentService commentService;

    //查询全部评论
    @PostMapping("/articleid/{id}")
    public Result<List<CommentDTO>> selectByArticleId(@PathVariable int id) {
        List<CommentDTO> CommentDTOS = commentService.selectByArticleId(id);
        if (CommentDTOS != null)
            return Result.success("查询全部评论成功", CommentDTOS);

        return Result.fail("查询失败");
    }


    //添加评论 (在拦截器中拦截所有的评论相关操作，前提是用户已经登录)
    @PostMapping("/addComment")
    public Result<CommentDTO> addComment(@RequestBody CommentDTO commentdto, HttpSession session) {
        DesensitizedUser attribute = (DesensitizedUser)session.getAttribute(SESSION_KEY);
        if (attribute == null)
            return Result.fail("用户未登录");

        boolean result = commentService.addComment(commentdto,attribute.getId());
        if (result)
            return Result.success("添加评论成功", commentdto);

        return Result.fail("添加评论失败");
    }

    //删除评论（在拦截器中拦截所有的评论相关操作，前提是用户已经登录）
    @DeleteMapping("/deleteComment/{id}")
    public Result<String> deleteComment(@PathVariable int id) {
        boolean result = commentService.deleteComment(id);
        if (result)
            return Result.success("删除评论成功");

        return Result.fail("删除评论失败");
    }


}
