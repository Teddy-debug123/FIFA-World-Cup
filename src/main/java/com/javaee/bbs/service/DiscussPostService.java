package com.javaee.bbs.service;

import com.javaee.bbs.dao.DiscussPostMapper;
import com.javaee.bbs.entity.DiscussPost;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author: tianzihe
 * @date: 2026/4/3 - 08:26
 * @mail: maxtian123@hotmail.com
 * @info:
 */
@Service
public class DiscussPostService {
    @Autowired
    private DiscussPostMapper discussPostMapper;
    public List<DiscussPost> findDiscussPosts(int userId,int offset,int limit){
        return discussPostMapper.selectDiscussPosts(userId,offset,limit);
    }
    public int findDiscussPostRows(int userId){
        return discussPostMapper.selectDiscussPostRows(userId);
    }
    public  DiscussPost findDiscussPostById(int id){
        return discussPostMapper.selectDiscussPostById(id);
    }
    
    public int addDiscussPost(DiscussPost post) {
        if (post == null) {
            return 0;
        }
        return discussPostMapper.insertDiscussPost(post);
    }

    public int updateDiscussPost(DiscussPost post) {
        if (post == null || post.getId() == 0) {
            return 0;
        }
        return discussPostMapper.updateDiscussPost(post);
    }

    public int updatePostTop(int id, int isTop) {
        return discussPostMapper.updatePostTop(id, isTop);
    }

    public int updatePostDelete(int id, int isDelete) {
        return discussPostMapper.updatePostDelete(id, isDelete);
    }

    public int updatePostAudit(int id, int auditStatus) {
        return discussPostMapper.updatePostAudit(id, auditStatus);
    }

    public List<DiscussPost> findAdminPostList(int offset, int limit) {
        return discussPostMapper.selectAdminPostList(offset, limit);
    }

    public int findAdminPostRows() {
        return discussPostMapper.selectAdminPostRows();
    }

    public List<DiscussPost> findHotPosts(int limit) {
        return discussPostMapper.selectHotPosts(limit);
    }

    public int incrementCommentCount(int postId) {
        return discussPostMapper.incrementCommentCount(postId);
    }

    public int incrementScore(int postId) {
        return discussPostMapper.incrementScore(postId);
    }

    public int decrementScore(int postId) {
        return discussPostMapper.decrementScore(postId);
    }

    public int updatePostScore(int postId, int delta) {
        if (delta > 0) {
            return discussPostMapper.incrementScore(postId);
        } else if (delta < 0) {
            return discussPostMapper.decrementScore(postId);
        }
        return 0;
    }
}
