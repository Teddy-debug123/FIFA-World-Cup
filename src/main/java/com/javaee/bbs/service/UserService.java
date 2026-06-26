package com.javaee.bbs.service;

import com.javaee.bbs.dao.LoginTicketMapper;
import com.javaee.bbs.dao.UserMapper;
import com.javaee.bbs.entity.LoginTicket;
import com.javaee.bbs.entity.User;
import com.javaee.bbs.util.BbsConstant;
import com.javaee.bbs.util.BbsUtil;
import com.javaee.bbs.util.MailClient;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * @author: tianzihe
 * @date: 2026/4/3 - 08:25
 * @mail: maxtian123@hotmail.com
 * @info:
 */
@Service
public class UserService implements BbsConstant {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private MailClient mailClient;
    @Autowired
    private TemplateEngine templateEngine;
    @Autowired
    private LoginTicketMapper loginTicketMapper;
    @Value("${bbs.path.domain}")
    private String domain;
    @Value("${server.servlet.context-path}")
    private String contextPath;

    public User findUserById(int id) {
        return userMapper.selectById(id);
    }

    public Map<String, Object> register(User user) {
        Map<String, Object> map = new HashMap<>();
        if (user == null) {
            throw new IllegalArgumentException("参数不可为空！");
        }
        if (StringUtils.isBlank(user.getUsername())) {
            map.put("usernameMsg", "账号不可为空！");
            return map;
        }
        if (StringUtils.isBlank(user.getPassword())) {
            map.put("passwordMsg", "密码不可为空！");
            return map;
        }
        if (StringUtils.isBlank(user.getEmail())) {
            map.put("emailMsg", "邮箱不可为空！");
            return map;
        }
        //验证账号重复
        User u = userMapper.selectByName(user.getUsername());

        if (u != null) {
            map.put("usernameMsg", "该账号已存在!");
            return map;
        }

//验证邮箱重复
        u = userMapper.selectByEmail(user.getEmail());

        if (u != null) {
            map.put("emailMsg", "该邮箱已被注册!");
            return map;
        }
        user.setSalt(BbsUtil.generateUUID().substring(0, 5));
        user.setPassword(BbsUtil.md5(user.getPassword() + user.getSalt()));
        user.setType(0);
        user.setStatus(1);  // 直接激活，无需邮件验证
        user.setActivationCode(BbsUtil.generateUUID());
        user.setHeaderUrl("https://img.icons8.com/color/96/user-male-circle.png");
        user.setCreateTime(new Date());
        userMapper.insertUser(user);
        return map;

    }

    /**
     * 用户激活方法
     *
     * @param userId 用户ID
     * @param code   激活码
     * @return 激活结果状态码
     */
    public int activation(int userId, String code) {
        // 根据用户ID查询用户信息
        User user = userMapper.selectById(userId);

        // 1. 用户不存在
        if (user == null) {
            return ACTIVATION_FAILURE;
        }

        // 2. 已激活过
        if (user.getStatus() == 1) {
            return ACTIVATION_REPEAT;
        }
        // 获取数据库中的激活码
        String dbCode = user.getActivationCode();
        // 验证激活码是否匹配
        if (code != null && code.equals(dbCode)) {
            // 更新用户状态为已激活
            userMapper.updateStatus(userId, 1);
            return ACTIVATION_SUCCESS;
        } else {
            return ACTIVATION_FAILURE;
        }
    }

    public Map<String, Object> login(String username, String password, int expiredSeconds) {
        Map<String, Object> map = new HashMap<>();
        // 空值处理
        if (StringUtils.isBlank(username)) {
            map.put("usernameMsg", "账号不能为空！");
            return map;
        }

        if (StringUtils.isBlank(password)) {
            map.put("passwordMsg", "密码不能为空！");
            return map;
        }
        User user = userMapper.selectByName(username);
        if (user == null) {
            map.put("usernameMsg", "该账号不存在");
            return map;
        }
        if (user.getStatus() == 0) {
            map.put("usernameMsg", "该账号未激活");
            return map;
        }
        password = BbsUtil.md5(password + user.getSalt());
        if (!user.getPassword().equals(password)) {
            map.put("passwordMsg", "密码不正确");
            return map;
        }
        LoginTicket loginTicket=new LoginTicket();
        loginTicket.setUserId(user.getId());
        loginTicket.setTicket(BbsUtil.generateUUID());
        loginTicket.setStatus(0);
        loginTicket.setExpired(new Date(System.currentTimeMillis()+expiredSeconds));
        loginTicketMapper.insertLoginTicket(loginTicket);
        map.put("ticket",loginTicket.getTicket());
        return map;
    }
        //登出
        public void logout(String ticket){
            loginTicketMapper.updateStatus(ticket, 1);
        }

        //查询凭证
        public LoginTicket findLoginTicket(String ticket){
            return loginTicketMapper.selectByTicket(ticket);
        }

        //修改用户头像
        public int updateHeader(int userId,String headerUrl){
            return userMapper.updateHeaderUrl(userId, headerUrl);
        }

        //修改用户名查找用户信息
        public User findUserByName(String username){
            return userMapper.selectByName(username);
        }

        public java.util.List<User> findAllUsers() {
            return userMapper.selectAll();
        }
    }



