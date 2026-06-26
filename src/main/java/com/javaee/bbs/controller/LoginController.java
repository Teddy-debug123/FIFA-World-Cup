package com.javaee.bbs.controller;

import com.google.code.kaptcha.Producer;
import com.javaee.bbs.entity.User;
import com.javaee.bbs.service.UserService;
import com.javaee.bbs.util.BbsConstant;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import javax.imageio.ImageIO;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Map;

/**
 * @author: tianzihe
 * @date: 2026/4/17 - 09:29
 * @mail: maxtian123@hotmail.com
 * @info:
 */
@Controller
public class LoginController implements BbsConstant {
    private static final Logger logger = LoggerFactory.getLogger(LoginController.class);
    @Autowired
    private Producer kaptcharProducer;

    @Autowired
    private UserService userService;
    @Value("${server.servlet.context-path}")
    private String contextPath;

    //通过get请求来结合界面
    @RequestMapping(path = "/register", method = RequestMethod.GET)
    public String getRegisterPage() {
        return "site/register";
    }

    @RequestMapping(path = "/login", method = RequestMethod.GET)
    public String getLoginPage() {
        return "site/login";
    }

    @RequestMapping(path = "/user/setting", method = RequestMethod.GET)
    public String getSettingPage() {
        return "site/setting";
    }

    @RequestMapping(path = "/register", method = RequestMethod.POST)
    public String register(Model model, User user) {
        Map<String, Object> map = userService.register(user);
        if (map == null || map.isEmpty()) {
            model.addAttribute("msg", "注册成功！您可以立即登录使用");
            model.addAttribute("url", "/login");
            return "site/operate-result";
        } else {
            model.addAttribute("usernameMsg", map.get("usernameMsg"));
            model.addAttribute("passwordMsg", map.get("passwordMsg"));
            model.addAttribute("emailMsg", map.get("emailMsg"));
            return "site/register";
        }
    }

    /**
     * 处理用户账号激活请求的控制器方法
     *
     * @param model  用于向视图传递数据
     * @param userId 用户ID，从URL路径中获取
     * @param code   激活码，从URL路径中获取
     * @return 返回操作结果页面的视图名称
     */
    @RequestMapping(path = "/activation/{userId}/{code}", method = RequestMethod.GET)
    public String activation(Model model, @PathVariable("userId") int userId,
                             @PathVariable("code") String code) {
        // 调用userService处理激活逻辑，获取激活结果
        int result = userService.activation(userId, code);
        // 判断激活结果并设置相应的提示信息和跳转URL
        if (result == ACTIVATION_SUCCESS) {
            // 激活成功，设置成功提示信息并跳转到登录页面
            model.addAttribute("msg", "激活成功，您可以使用本账号进行登录了");
            model.addAttribute("url", "/login");

        } else if (result == ACTIVATION_REPEAT) {
            // 账号已激活，设置提示信息并跳转到首页
            model.addAttribute("msg", "无效激活，该账号之前已经激活！");
            model.addAttribute("url", "/index");
        } else {
            //激活失败，跳转到主页
            model.addAttribute("msg", "激活失败，激活码不正确！");
            model.addAttribute("url", "/index");
        }
        return "site/operate-result";
    }

    @RequestMapping(path = "/login", method = RequestMethod.POST)
    public String login(String username, String password,String code, boolean rememberme,
                        Model model, HttpSession session, HttpServletResponse httpServletResponse) {
        String kaptcha = (String) session.getAttribute("kaptcha");
        if (StringUtils.isBlank(kaptcha) || StringUtils.isBlank(code) || !kaptcha.equalsIgnoreCase(code)) {
            model.addAttribute("codeMsg", "验证码不正确!");
            return "site/login";
        }

        int expiredSeconds = REMEMBER_EXPIRED_SECONDS;
        Map<String, Object> map = userService.login(username, password, expiredSeconds);
        if (map.containsKey("ticket")) {
            // 登录成功
            Cookie cookie = new Cookie("ticket", map.get("ticket").toString());
            cookie.setPath(contextPath);
            cookie.setMaxAge(expiredSeconds);
            httpServletResponse.addCookie(cookie);
            return "redirect:/index";
        } else {
            model.addAttribute("usernameMsg", map.get("usernameMsg"));
            model.addAttribute("passwordMsg", map.get("passwordMsg"));
            return "site/login";
        }
    }
        //退出登录
        @RequestMapping(value = "/logout",method = RequestMethod.GET)
        public String logout(@CookieValue("ticket") String ticket){
            userService.logout(ticket);
            return "redirect:/login";

    }

    @RequestMapping(path = "/kaptcha", method = RequestMethod.GET)
    public void getKaptcha(HttpServletResponse response, HttpSession session){
        String text = kaptcharProducer.createText();
        BufferedImage image = kaptcharProducer.createImage(text);
        session.setAttribute("kaptcha",text);
        response.setContentType("image/png");
        try {
            OutputStream os = response.getOutputStream();
            ImageIO.write(image,"png",os);
        } catch (IOException e) {
            logger.error("响应验证码失败：" + e.getMessage());
        }
    }
}