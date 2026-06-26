package com.javaee.bbs.controller.interceptor;

import com.javaee.bbs.entity.LoginTicket;
import com.javaee.bbs.entity.User;
import com.javaee.bbs.service.UserService;
import com.javaee.bbs.util.CookieUtil;
import com.javaee.bbs.util.HostHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Date;

/**
 * @author: tianzihe
 * @date: 2026/3/27 - 08:19
 * @mail: maxtian123@hotmail.com
 * @info:
 */
@Component
public class LoginTicketInterceptor implements HandlerInterceptor {
    @Autowired
    private UserService userService;
    @Autowired
    private HostHolder hostHolder;
    private  static final Logger logger=
            LoggerFactory.getLogger(LoginTicketInterceptor.class);
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        String ticket= CookieUtil.getValue(request,"ticket");
        if (ticket!=null){
            LoginTicket loginTicket=userService.findLoginTicket(ticket);
            if (loginTicket!=null&&loginTicket.getStatus()==0&&
                    loginTicket.getExpired().after(new Date())) {
                User user=userService.findUserById(loginTicket.getUserId());
                hostHolder.setUsers(user);
            }
        }



        return true;
    }

    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, @Nullable ModelAndView modelAndView) throws Exception {
        User user=hostHolder.getUser();
        if (user!=null&&modelAndView!=null){
            modelAndView.addObject("loginUser",user);
        }
    }

    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, @Nullable Exception ex) throws Exception {
        hostHolder.clear();

    }

}