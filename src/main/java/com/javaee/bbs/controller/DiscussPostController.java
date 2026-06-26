package com.javaee.bbs.controller;

import com.javaee.bbs.entity.Comment;
import com.javaee.bbs.entity.DiscussPost;
import com.javaee.bbs.entity.Page;
import com.javaee.bbs.entity.User;
import com.javaee.bbs.service.CommentService;
import com.javaee.bbs.service.DiscussPostService;
import com.javaee.bbs.service.LikeService;
import com.javaee.bbs.service.UserService;
import com.javaee.bbs.util.HostHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;

/**
 * @author: tianzihe
 * @date: 2026/6/1 - 14:30
 * @mail: maxtian123@hotmail.com
 * @info:
 */
@Controller
@RequestMapping(path = "/discuss")
public class DiscussPostController {

    @Autowired
    DiscussPostService discussPostService;

    @Autowired
    UserService userService;

    @Autowired
    CommentService commentService;

    @Autowired
    LikeService likeService;

    @Autowired
    HostHolder hostHolder;

    // 访问帖子详情界面
    @RequestMapping(path = "/detail/{discussPostId}", method = RequestMethod.GET)
    public String getDiscussPost(@PathVariable("discussPostId") int discussPostId,
                                 Model model, Page page) {
        // 数据和模板结合，显示帖子，提供帖子post信息
        DiscussPost post = discussPostService.findDiscussPostById(discussPostId);
        model.addAttribute("post", post);

        // 发帖用户信息user
        User user = userService.findUserById(post.getUserId());
        model.addAttribute("user", user);

        // 帖子真实点赞数
        int postLikeCount = likeService.getLikeCount(1, discussPostId);
        model.addAttribute("postLikeCount", postLikeCount);
        
        // 当前用户是否是管理员
        User currentUser = hostHolder.getUser();
        boolean isAdmin = currentUser != null && currentUser.getType() == 1;
        model.addAttribute("isAdmin", isAdmin);

        page.setLimit(5);
        page.setPath("/discuss/detail/" + discussPostId);
        page.setRows(post.getCommentCount());

        // 获取评论列表
        List<Comment> commentList = commentService.findCommentsByEntity(1, discussPostId, page.getOffset(), page.getLimit());
        List<Map<String, Object>> comments = new ArrayList<>();
        if (commentList != null) {
            for (Comment comment : commentList) {
                Map<String, Object> map = new HashMap<>();
                map.put("comment", comment);
                User commentUser = userService.findUserById(comment.getUserId());
                map.put("user", commentUser);
                
                // 评论真实点赞数
                int commentLikeCount = likeService.getLikeCount(2, comment.getId());
                map.put("likeCount", commentLikeCount);

                // 获取回复列表
                List<Comment> replyList = commentService.findCommentsByEntity(2, comment.getId(), 0, Integer.MAX_VALUE);
                List<Map<String, Object>> replies = new ArrayList<>();
                if (replyList != null) {
                    for (Comment reply : replyList) {
                        Map<String, Object> replyMap = new HashMap<>();
                        replyMap.put("comment", reply);
                        User replyUser = userService.findUserById(reply.getUserId());
                        replyMap.put("user", replyUser);
                        // 获取被回复用户（targetId）
                        if (reply.getTargetId() != 0) {
                            User targetUser = userService.findUserById(reply.getTargetId());
                            replyMap.put("targetUser", targetUser);
                        }
                        // 回复真实点赞数
                        int replyLikeCount = likeService.getLikeCount(2, reply.getId());
                        replyMap.put("likeCount", replyLikeCount);
                        replies.add(replyMap);
                    }
                }
                map.put("replies", replies);
                comments.add(map);
            }
        }
        model.addAttribute("comments", comments);

        List<DiscussPost> hotList = discussPostService.findHotPosts(4);
        List<Map<String, Object>> hotPosts = new ArrayList<>();
        if (hotList != null) {
            for (DiscussPost hotPost : hotList) {
                Map<String, Object> map = new HashMap<>();
                map.put("post", hotPost);
                User hotUser = userService.findUserById(hotPost.getUserId());
                map.put("user", hotUser);
                hotPosts.add(map);
            }
        }
        model.addAttribute("hotPosts", hotPosts);

        return "site/discuss-detail";
    }

    /**
     * 添加帖子
     */
    @RequestMapping(path = "/add", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> addDiscussPost(@RequestParam("title") String title,
                                              @RequestParam("content") String content,
                                              @RequestParam(value = "type", defaultValue = "0") int type,
                                              HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        
        if (title == null || title.trim().isEmpty()) {
            result.put("success", false);
            result.put("message", "标题不能为空");
            return result;
        }
        
        if (content == null || content.trim().isEmpty()) {
            result.put("success", false);
            result.put("message", "内容不能为空");
            return result;
        }
        
        if (title.length() > 100) {
            result.put("success", false);
            result.put("message", "标题不能超过100个字符");
            return result;
        }
        
        if (content.length() > 5000) {
            result.put("success", false);
            result.put("message", "内容不能超过5000个字符");
            return result;
        }
        
        String createIp = getClientIp(request);
        
        DiscussPost post = new DiscussPost();
        User user = hostHolder.getUser();
        post.setUserId(user != null ? user.getId() : 1);
        post.setTitle(title);
        post.setContent(content);
        post.setType(type);
        post.setStatus(0);
        post.setIsTest(0);
        post.setTopicType("football");
        post.setCreateTime(new Date());
        post.setCommentCount(0);
        post.setScore(0);
        // 用户新发的帖子自动置顶到左侧栏，并自动通过审核
        post.setIsTop(1);
        post.setIsDelete(0);
        post.setAuditStatus(1);
        post.setCreateIp(createIp);

        discussPostService.addDiscussPost(post);

        result.put("success", true);
        result.put("message", "发帖成功，帖子已置顶显示在左侧栏");
        result.put("postId", post.getId());
        return result;
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    @RequestMapping(path = "/edit/self/{postId}", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> editOwnPost(@PathVariable("postId") int postId,
                                           @RequestParam("title") String title,
                                           @RequestParam("content") String content) {
        Map<String, Object> result = new HashMap<>();
        
        User user = hostHolder.getUser();
        if (user == null) {
            result.put("success", false);
            result.put("message", "请先登录");
            return result;
        }
        
        if (user.getType() != 1) {
            result.put("success", false);
            result.put("message", "只有管理员可以编辑帖子");
            return result;
        }
        
        DiscussPost post = discussPostService.findDiscussPostById(postId);
        if (post == null) {
            result.put("success", false);
            result.put("message", "帖子不存在");
            return result;
        }
        
        if (title.length() > 100) {
            result.put("success", false);
            result.put("message", "标题不能超过100个字符");
            return result;
        }
        
        if (content.length() > 5000) {
            result.put("success", false);
            result.put("message", "内容不能超过5000个字符");
            return result;
        }
        
        post.setTitle(title);
        post.setContent(content);
        discussPostService.updateDiscussPost(post);
        
        result.put("success", true);
        result.put("message", "编辑成功");
        return result;
    }
    
    @RequestMapping(path = "/del/self/{postId}", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> deleteOwnPost(@PathVariable("postId") int postId) {
        Map<String, Object> result = new HashMap<>();
        
        User user = hostHolder.getUser();
        if (user == null) {
            result.put("success", false);
            result.put("message", "请先登录");
            return result;
        }
        
        if (user.getType() != 1) {
            result.put("success", false);
            result.put("message", "只有管理员可以删除帖子");
            return result;
        }
        
        DiscussPost post = discussPostService.findDiscussPostById(postId);
        if (post == null) {
            result.put("success", false);
            result.put("message", "帖子不存在");
            return result;
        }
        
        discussPostService.updatePostDelete(postId, 1);
        
        result.put("success", true);
        result.put("message", "删除成功");
        return result;
    }

    @RequestMapping(path = "/admin/edit/{postId}", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> adminEditPost(@PathVariable("postId") int postId,
                                             @RequestParam("title") String title,
                                             @RequestParam("content") String content,
                                             @RequestParam(value = "type", defaultValue = "0") int type) {
        Map<String, Object> result = new HashMap<>();
        
        User user = hostHolder.getUser();
        if (user == null) {
            result.put("success", false);
            result.put("message", "请先登录");
            return result;
        }
        
        if (user.getType() != 1) {
            result.put("success", false);
            result.put("message", "无管理员操作权限");
            return result;
        }
        
        DiscussPost post = discussPostService.findDiscussPostById(postId);
        if (post == null) {
            result.put("success", false);
            result.put("message", "帖子不存在");
            return result;
        }
        
        post.setTitle(title);
        post.setContent(content);
        post.setType(type);
        discussPostService.updateDiscussPost(post);
        
        result.put("success", true);
        result.put("message", "编辑成功");
        return result;
    }

    @RequestMapping(path = "/admin/remove/{postId}", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> adminRemovePost(@PathVariable("postId") int postId,
                                               @RequestParam(value = "hardDelete", defaultValue = "false") boolean hardDelete) {
        Map<String, Object> result = new HashMap<>();
        
        User user = hostHolder.getUser();
        if (user == null) {
            result.put("success", false);
            result.put("message", "请先登录");
            return result;
        }
        
        if (user.getType() != 1) {
            result.put("success", false);
            result.put("message", "无管理员操作权限");
            return result;
        }
        
        DiscussPost post = discussPostService.findDiscussPostById(postId);
        if (post == null) {
            result.put("success", false);
            result.put("message", "帖子不存在");
            return result;
        }
        
        if (hardDelete) {
            result.put("success", false);
            result.put("message", "暂不支持物理删除，请使用软删除");
            return result;
        } else {
            discussPostService.updatePostDelete(postId, 1);
            result.put("success", true);
            result.put("message", "删除成功");
        }
        
        return result;
    }

    @RequestMapping(path = "/admin/top/{postId}", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> adminTopPost(@PathVariable("postId") int postId,
                                            @RequestParam("isTop") int isTop) {
        Map<String, Object> result = new HashMap<>();
        
        User user = hostHolder.getUser();
        if (user == null) {
            result.put("success", false);
            result.put("message", "请先登录");
            return result;
        }
        
        if (user.getType() != 1) {
            result.put("success", false);
            result.put("message", "无管理员操作权限");
            return result;
        }
        
        DiscussPost post = discussPostService.findDiscussPostById(postId);
        if (post == null) {
            result.put("success", false);
            result.put("message", "帖子不存在");
            return result;
        }
        
        discussPostService.updatePostTop(postId, isTop);
        
        result.put("success", true);
        result.put("message", isTop == 1 ? "置顶成功" : "取消置顶成功");
        return result;
    }

    @RequestMapping(path = "/admin/audit/{postId}", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> adminAuditPost(@PathVariable("postId") int postId,
                                              @RequestParam("auditStatus") int auditStatus) {
        Map<String, Object> result = new HashMap<>();
        
        User user = hostHolder.getUser();
        if (user == null) {
            result.put("success", false);
            result.put("message", "请先登录");
            return result;
        }
        
        if (user.getType() != 1) {
            result.put("success", false);
            result.put("message", "无管理员操作权限");
            return result;
        }
        
        DiscussPost post = discussPostService.findDiscussPostById(postId);
        if (post == null) {
            result.put("success", false);
            result.put("message", "帖子不存在");
            return result;
        }
        
        discussPostService.updatePostAudit(postId, auditStatus);
        
        String message = "";
        switch (auditStatus) {
            case 0: message = "待审核"; break;
            case 1: message = "审核通过"; break;
            case 2: message = "审核驳回"; break;
            default: message = "状态更新";
        }
        
        result.put("success", true);
        result.put("message", message);
        return result;
    }

    @RequestMapping(path = "/admin/allList", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> adminPostList(Page page) {
        Map<String, Object> result = new HashMap<>();
        
        User user = hostHolder.getUser();
        if (user == null || user.getType() != 1) {
            result.put("success", false);
            result.put("message", "无管理员操作权限");
            return result;
        }
        
        page.setLimit(10);
        page.setPath("/discuss/admin/allList");
        page.setRows(discussPostService.findAdminPostRows());
        
        List<DiscussPost> posts = discussPostService.findAdminPostList(page.getOffset(), page.getLimit());
        
        List<Map<String, Object>> postList = new ArrayList<>();
        for (DiscussPost post : posts) {
            Map<String, Object> map = new HashMap<>();
            map.put("post", post);
            User postUser = userService.findUserById(post.getUserId());
            map.put("user", postUser);
            postList.add(map);
        }
        
        result.put("success", true);
        result.put("posts", postList);
        result.put("page", page);
        return result;
    }

    @RequestMapping(path = "/like", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> likePost(@RequestParam("postId") int postId,
                                        @RequestParam("like") boolean like) {
        Map<String, Object> result = new HashMap<>();
        
        User user = hostHolder.getUser();
        if (user == null) {
            result.put("success", false);
            result.put("message", "请先登录");
            return result;
        }

        int newCount = likeService.toggleLike(user.getId(), 1, postId, like);
        result.put("success", true);
        result.put("newCount", newCount);
        
        return result;
    }

    @RequestMapping(path = "/comment/like", method = RequestMethod.POST)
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