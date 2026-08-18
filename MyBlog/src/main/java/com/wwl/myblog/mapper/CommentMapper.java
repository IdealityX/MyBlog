package com.wwl.myblog.mapper;


import com.wwl.myblog.pojo.comment.Comment;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface CommentMapper {

    boolean deleteComment(int id);

    List<Comment> selectByArticleId(int id);

    boolean addComment(Comment comment);
}
