package com.javaee.bbs.util;

import com.javaee.bbs.entity.User;
import org.springframework.stereotype.Component;

/**
 * @author: tianzihe
 * @date: 2026/3/27 - 08:19
 * @mail: maxtian123@hotmail.com
 * @info:
 */
@Component
public class HostHolder {
    private ThreadLocal<User> users = new ThreadLocal<>();

    public void setUsers(User user) {
        users.set(user);
    }

    public User getUser() {
        return users.get();
    }

    public void clear() {
        users.remove();
    }
}