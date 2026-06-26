package com.javaee.bbs.controller;

import com.javaee.bbs.entity.DiscussPost;
import com.javaee.bbs.entity.User;
import com.javaee.bbs.service.DiscussPostService;
import com.javaee.bbs.service.UserService;
import com.javaee.bbs.util.BbsUtil;
import com.javaee.bbs.util.HostHolder;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Controller
@RequestMapping("/user")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Value("C:\\Users\\HUAWEI\\Desktop\\动画\\img")
    private String uploadPath;

    @Value("http://localhost:8082")
    private String domain;
    @Value("${server.servlet.context-path}")
    private String contextPath;
    @Autowired
    private UserService userService;
    @Autowired
    private DiscussPostService discussPostService;
    @Autowired
    private HostHolder hostHolder;

    // 修改点1：把路径改成 /settings（加个s），避免和LoginController的 /user/setting 冲突
    @RequestMapping(path = "/settings", method = RequestMethod.GET)
    public String getSettingPage() {
        return "site/setting";
    }

    @RequestMapping(path = "/profile", method = RequestMethod.GET)
    public String getProfilePage(Model model) {
        User user = hostHolder.getUser();
        if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("user", user);
        
        java.util.List<DiscussPost> posts = discussPostService.findDiscussPosts(user.getId(), 0, 100);
        model.addAttribute("posts", posts);
        
        int postCount = discussPostService.findDiscussPostRows(user.getId());
        model.addAttribute("postCount", postCount);
        model.addAttribute("likeCount", 0);
        model.addAttribute("commentCount", 0);
        
        return "site/profile";
    }

    @RequestMapping(path = "/admin", method = RequestMethod.GET)
    public String getAdminPage(Model model) {
        User user = hostHolder.getUser();
        if (user == null) {
            return "redirect:/login";
        }
        if (user.getType() != 1) {
            return "redirect:/index";
        }
        model.addAttribute("users", userService.findAllUsers());
        return "site/admin";
    }

    @RequestMapping(path = "/upload",method = RequestMethod.POST)
    public String uploadHeader(MultipartFile headerImage, Model model) {
        if (headerImage == null) {
            model.addAttribute("error", "您还没有选择图片");
            return "site/setting";
        }
        String fileName=headerImage.getOriginalFilename();
        String suffix=fileName.substring(fileName.lastIndexOf("."));
        if (StringUtils.isBlank(suffix)){
            model.addAttribute("error","文件的格式不正确！");
            return "site/setting";
        }
        fileName= BbsUtil.generateUUID()+suffix;
        File dest=new File(uploadPath+"/"+fileName);
        try{
            headerImage.transferTo(dest);
        }catch (IOException e){
            logger.error("上传文件失败:"+e.getMessage());
            throw new RuntimeException("上传文件失败，服务器发生异常");
        }

        //=====新增打印代码开始=====
        User user=hostHolder.getUser();
        System.out.println("【当前登录用户】"+user);
        if(user != null){
            System.out.println("【用户ID】"+user.getId());
        }

        String headerUrl=domain+contextPath+"/user/header/"+fileName;
        System.out.println("【要存入数据库的头像地址】"+headerUrl);

        //接收返回的更新行数
        int updateRow = userService.updateHeader(user.getId(),headerUrl);
        System.out.println("【数据库更新影响行数】"+updateRow);
        //=====新增打印代码结束=====

        return "redirect:/index";
    }

    @RequestMapping(path = "/header/{fileName}", method = RequestMethod.GET)
    public void getHeader(@PathVariable("fileName") String fileName, HttpServletResponse response) {
        fileName = uploadPath + "/" + fileName;
        String suffix = fileName.substring(fileName.lastIndexOf("."));
        response.setContentType("image/" + suffix);
        try (
                FileInputStream fis = new FileInputStream(fileName);
                OutputStream os = response.getOutputStream();
        ) {
            byte[] buffer = new byte[1024];
            int b = 0;
            while ((b = fis.read(buffer)) != -1) {
                os.write(buffer, 0, b);
            }
        } catch (IOException e) {
            logger.error("读取头像失败:" + e.getMessage());
        }
    }

    private static final ConcurrentHashMap<String, String> verificationCodes = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Long> sendTimeMap = new ConcurrentHashMap<>();

    @RequestMapping(path = "/send-code", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> sendVerificationCode(String email) {
        Map<String, Object> result = new HashMap<>();

        if (StringUtils.isBlank(email)) {
            result.put("success", false);
            result.put("msg", "请输入邮箱");
            return result;
        }

        Long lastSendTime = sendTimeMap.get(email);
        if (lastSendTime != null && System.currentTimeMillis() - lastSendTime < 60000) {
            result.put("success", false);
            result.put("msg", "发送过于频繁，请稍后再试");
            return result;
        }

        String code = String.format("%06d", new Random().nextInt(999999));
        verificationCodes.put(email, code);
        sendTimeMap.put(email, System.currentTimeMillis());

        System.out.println("【验证码发送】邮箱: " + email + ", 验证码: " + code);

        result.put("success", true);
        result.put("msg", "验证码已发送");
        return result;
    }

    @RequestMapping(path = "/check-username", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> checkUsername(String username) {
        Map<String, Object> result = new HashMap<>();

        if (StringUtils.isBlank(username)) {
            result.put("exists", false);
            return result;
        }

        User user = userService.findUserByName(username);
        result.put("exists", user != null);
        return result;
    }

    @RequestMapping(path = "/check-code", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> checkVerificationCode(String email, String code) {
        Map<String, Object> result = new HashMap<>();

        String storedCode = verificationCodes.get(email);
        if (storedCode == null) {
            result.put("valid", false);
            result.put("msg", "验证码已过期，请重新获取");
        } else if (storedCode.equals(code)) {
            result.put("valid", true);
            result.put("msg", "验证码正确");
        } else {
            result.put("valid", false);
            result.put("msg", "验证码不正确");
        }

        return result;
    }

    public static String getVerificationCode(String email) {
        return verificationCodes.get(email);
    }

    public static void removeVerificationCode(String email) {
        verificationCodes.remove(email);
        sendTimeMap.remove(email);
    }
}