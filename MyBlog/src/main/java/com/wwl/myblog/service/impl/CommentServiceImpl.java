package com.wwl.myblog.service.impl;

import com.wwl.myblog.mapper.CommentMapper;
import com.wwl.myblog.pojo.comment.Comment;
import com.wwl.myblog.pojo.comment.CommentDTO;
import com.wwl.myblog.service.CommentService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CommentServiceImpl implements CommentService {

    @Resource
    private CommentMapper commentMapper;

    @Override
    public List<CommentDTO> selectByArticleId(int id) {
        List<Comment> Comments = commentMapper.selectByArticleId(id);
        List<CommentDTO> CommentDTOS =new ArrayList<>();

        for (Comment comment : Comments) {
            CommentDTO commentDTO = new CommentDTO();
            commentDTO.setArticleId(comment.getArticleId());
            commentDTO.setUserId(comment.getUserId());
            commentDTO.setContent(comment.getContent());
            CommentDTOS.add(commentDTO);

        }
      return CommentDTOS;
    }

    @Override
    public boolean addComment(CommentDTO commentDTO, int userId) {
        Comment comment = new Comment();
        comment.setId(commentDTO.getId());
        comment.setArticleId(commentDTO.getArticleId());
        comment.setUserId(userId);
        comment.setContent(commentDTO.getContent());

        return commentMapper.addComment(comment);
    }

    @Override
    public boolean deleteComment(int id) {
        return commentMapper.deleteComment(id);
    }
}
