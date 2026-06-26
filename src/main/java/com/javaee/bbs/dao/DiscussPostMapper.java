package com.javaee.bbs.dao;

import com.javaee.bbs.entity.DiscussPost;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author: tianzihe
 * @date: 2026/3/30 - 14:29
 * @mail: maxtian123@hotmail.com
 * @info:
 */
@Mapper
public interface DiscussPostMapper {
    List<DiscussPost>selectDiscussPosts(@Param("userId") int userId,@Param("offset")int offset,@Param("limit") int limit);
    //帖子的总条数
    int selectDiscussPostRows(@Param("userId")int userId);
    int insertDiscussPost(DiscussPost discussPost);
    DiscussPost selectDiscussPostById(int id);
    int updateDiscussPost(DiscussPost discussPost);
    int updatePostTop(@Param("id") int id, @Param("isTop") int isTop);
    int updatePostDelete(@Param("id") int id, @Param("isDelete") int isDelete);
    int updatePostAudit(@Param("id") int id, @Param("auditStatus") int auditStatus);
    List<DiscussPost> selectAdminPostList(@Param("offset") int offset, @Param("limit") int limit);
    int selectAdminPostRows();
    @Select("SELECT * FROM discuss_post WHERE status != 2 AND is_delete = 0 AND is_test = 0 AND topic_type = 'football' ORDER BY score DESC, create_time DESC LIMIT #{limit}")
    List<DiscussPost> selectHotPosts(@Param("limit") int limit);

    int incrementCommentCount(@Param("id") int id);
    
    int decrementCommentCount(@Param("id") int id);

    int incrementScore(@Param("id") int id);

    int decrementScore(@Param("id") int id);
}
