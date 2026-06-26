package com.javaee.bbs.controller;

import com.javaee.bbs.entity.Comment;
import com.javaee.bbs.entity.User;
import com.javaee.bbs.service.CommentService;
import com.javaee.bbs.service.LikeService;
import com.javaee.bbs.util.HostHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 评论控制器
 */
@Controller
@RequestMapping(path = "/comment")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @Autowired
    private LikeService likeService;

    @Autowired
    private HostHolder hostHolder;

    /**
     * 添加评论/回复
     */
    @RequestMapping(path = "/add/{discussPostId}", method = RequestMethod.POST)
    public String addComment(@PathVariable("discussPostId") int discussPostId,
                             @RequestParam("content") String content,
                             @RequestParam(value = "entityType", defaultValue = "1") int entityType,
                             @RequestParam(value = "entityId", required = false) Integer entityId,
                             @RequestParam(value = "targetId", defaultValue = "0") int targetId) {
        User user = hostHolder.getUser();
        if (user == null) {
            return "redirect:/login";
        }
        
        Comment comment = new Comment();
        comment.setUserId(user.getId());
        comment.setContent(content);
        comment.setEntityType(entityType);
        comment.setEntityId(entityId != null ? entityId : discussPostId);
        comment.setTargetId(targetId);
        comment.setStatus(0);
        comment.setCreateTime(new Date());

        commentService.addComment(comment);

        return "redirect:/discuss/detail/" + discussPostId;
    }

    /**
     * 删除评论（管理员）
     */
    @RequestMapping(path = "/delete", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> deleteComment(@RequestParam("commentId") int commentId) {
        Map<String, Object> map = new HashMap<>();
        
        User user = hostHolder.getUser();
        if (user == null || user.getType() != 1) {
            map.put("success", false);
            map.put("message", "需要管理员权限");
            return map;
        }
        
        commentService.deleteComment(commentId);
        
        map.put("success", true);
        map.put("message", "删除成功");
        return map;
    }

    /**
     * 评论点赞
     */
    @RequestMapping(path = "/like", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> likeComment(@RequestParam("commentId") int commentId,
                                           @RequestParam("like") boolean like) {
        Map<String, Object> result = new HashMap<>();
        
        User user = hostHolder.getUser();
        if (user == null) {
            result.put("success", false);
            result.put("message", "请先登录");
            return result;
        }

        int newCount = likeService.toggleLike(user.getId(), 2, commentId, like);
        result.put("success", true);
        result.put("newCount", newCount);
        
        return result;
    }
}