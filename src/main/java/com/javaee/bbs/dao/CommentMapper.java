package com.javaee.bbs.dao;

import com.javaee.bbs.entity.Comment;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 评论数据访问层
 */
@Mapper
public interface CommentMapper {
    /**
     * 根据实体类型和实体ID查询评论列表
     */
    List<Comment> selectCommentsByEntity(int entityType, int entityId, int offset, int limit);

    /**
     * 根据实体类型和实体ID查询评论数量
     */
    int selectCountByEntity(int entityType, int entityId);

    /**
     * 插入评论
     */
    int insertComment(Comment comment);

    /**
     * 根据ID查询评论
     */
    Comment selectCommentById(int id);

    /**
     * 删除评论
     */
    int deleteComment(int id);
}