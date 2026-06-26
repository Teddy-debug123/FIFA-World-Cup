package com.javaee.bbs.service;

import com.javaee.bbs.dao.CommentMapper;
import com.javaee.bbs.entity.Comment;
import com.javaee.bbs.entity.DiscussPost;
import com.javaee.bbs.dao.DiscussPostMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 评论服务层
 */
@Service
public class CommentService {

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private DiscussPostMapper discussPostMapper;

    /**
     * 根据实体类型和实体ID查询评论列表
     */
    public List<Comment> findCommentsByEntity(int entityType, int entityId, int offset, int limit) {
        return commentMapper.selectCommentsByEntity(entityType, entityId, offset, limit);
    }

    /**
     * 根据实体类型和实体ID查询评论数量
     */
    public int findCommentCount(int entityType, int entityId) {
        return commentMapper.selectCountByEntity(entityType, entityId);
    }

    /**
     * 添加评论
     */
    public int addComment(Comment comment) {
        if (comment == null || comment.getContent() == null || comment.getContent().trim().isEmpty()) {
            return 0;
        }
        comment.setContent(comment.getContent().trim());
        int result = commentMapper.insertComment(comment);
        if (result > 0 && comment.getEntityType() == 1) {
            discussPostMapper.incrementCommentCount(comment.getEntityId());
        }
        return result;
    }

    /**
     * 根据ID查询评论
     */
    public Comment findCommentById(int id) {
        return commentMapper.selectCommentById(id);
    }

    /**
     * 删除评论
     */
    public void deleteComment(int id) {
        Comment comment = commentMapper.selectCommentById(id);
        if (comment != null) {
            commentMapper.deleteComment(id);
            if (comment.getEntityType() == 1) {
                discussPostMapper.decrementCommentCount(comment.getEntityId());
            }
        }
    }
}