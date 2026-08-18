package com.wwl.myblog.service;


import com.wwl.myblog.pojo.comment.CommentDTO;

import java.util.List;

public interface CommentService {

    List<CommentDTO> selectByArticleId(int id);

    boolean addComment(CommentDTO commentDTO, int userId);

    boolean deleteComment(int id);
}
