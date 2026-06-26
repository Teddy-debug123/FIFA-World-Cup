package com.javaee.bbs.controller;

import com.javaee.bbs.entity.DiscussPost;
import com.javaee.bbs.entity.Page;
import com.javaee.bbs.entity.User;
import com.javaee.bbs.service.DiscussPostService;
import com.javaee.bbs.service.LikeService;
import com.javaee.bbs.service.UserService;
import com.javaee.bbs.util.HostHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author: tianzihe
 * @date: 2026/4/3 - 08:51
 * @mail: maxtian123@hotmail.com
 * @info:
 */
@Controller
public class HomeController {
    @Autowired
    private DiscussPostService discussPostService;
    @Autowired
    private LikeService likeService;
    @Autowired
    private UserService userService;
    @Autowired
    private HostHolder hostHolder;

    @RequestMapping(path = {"/", "/index"}, method = RequestMethod.GET)
    public String getIndexPage(Model model, Page page) {
        // 获取总行数
        page.setRows(discussPostService.findDiscussPostRows(0));
        page.setPath("/index");

        // 获取帖子列表（按时间倒序排列）
        List<DiscussPost> list = discussPostService.findDiscussPosts(0,
                page.getOffset(), page.getLimit());
        List<Map<String, Object>> discussPosts = new ArrayList<>();
        if (list != null) {
            for (DiscussPost post : list) {
                Map<String, Object> map = new HashMap<>();
                map.put("post", post);
                User user = userService.findUserById(post.getUserId());
                map.put("user", user);
                int likeCount = likeService.getLikeCount(1, post.getId());
                map.put("likeCount", likeCount);
                discussPosts.add(map);
            }
        }
        model.addAttribute("discussPosts", discussPosts);
        model.addAttribute("page", page);

        List<DiscussPost> hotList = discussPostService.findHotPosts(4);
        List<Map<String, Object>> hotPosts = new ArrayList<>();
        if (hotList != null) {
            for (DiscussPost post : hotList) {
                Map<String, Object> map = new HashMap<>();
                map.put("post", post);
                User user = userService.findUserById(post.getUserId());
                map.put("user", user);
                int likeCount = likeService.getLikeCount(1, post.getId());
                map.put("likeCount", likeCount);
                hotPosts.add(map);
            }
        }
        model.addAttribute("hotPosts", hotPosts);

        User currentUser = hostHolder.getUser();
        boolean isAdmin = currentUser != null && currentUser.getType() == 1;
        model.addAttribute("isAdmin", isAdmin);

        return "/index";
    }

    @RequestMapping(path = "/tactics", method = RequestMethod.GET)
    public String getTacticsPage() {
        return "site/tactics";
    }

    @RequestMapping(path = "/match", method = RequestMethod.GET)
    public String getMatchPage() {
        return "site/match";
    }

    @RequestMapping(path = "/team", method = RequestMethod.GET)
    public String getTeamPage() {
        return "site/team";
    }

    @RequestMapping(path = "/star", method = RequestMethod.GET)
    public String getStarPage() {
        return "site/star";
    }

    @RequestMapping(path = "/letter", method = RequestMethod.GET)
    public String getLetterPage() {
        return "site/letter";
    }
}
