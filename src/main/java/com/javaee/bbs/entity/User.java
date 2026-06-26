package com.javaee.bbs.entity;

import java.util.Date;

/**
 * @author: tianzihe
 * @date: 2026/3/23 - 14:17
 * @mail: maxtian123@hotmail.com
 * @info:
 */
public class User {
    private int id;
    private String username;
    private String salt;
    private String email;
    private int type;
    private int status;
    private String activationCode;
    private String headerUrl;
    private Date createTime;

    public String getPassword() {
        return Password;
    }

    public void setPassword(String password) {
        Password = password;
    }

    private String Password;


    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

/**
 * 获取对象ID的方法
 * @return 返回对象的ID值
 */
    public int getId() {
        // 获取并返回当前对象的id属性值
        return id; // 返回当前对象的id属性值
    }

/**
 * 设置ID的方法
 * @param id 要设置的ID值
 */
    public void setId(int id) {
        this.id = id;    // 将传入的id值赋给当前对象的id属性
    }

/**
 * 获取用户名的方法
 * @return 返回用户名字符串
 */
    public String getUsername() {
        return username;    // 返回username字段的值
    }

/**
 * 设置用户名的方法
 * @param username 要设置的用户名
 */
    public void setUsername(String username) {
    // 将传入的username参数赋值给对象的username属性
        this.username = username;  // 使用this关键字区分实例变量和参数
    }

    public String getSalt() {
        return salt;
    }

    public void setSalt(String salt) {
        this.salt = salt;
    }

/**
 * 获取邮箱地址的方法
 * @return 返回邮箱地址字符串
 */
    public String getEmail() {
        return email;    // 返回email字段的值
    }

    public void setEmail(String email) {
        this.email = email;
    }

/**
 * 获取状态值的getter方法
 * @return 返回当前状态值
 */
    public int getStatus() {
        return status;  // 返回status成员变量的值
    }

/**
 * 设置状态的方法
 * @param status 要设置的状态值
 */
    public void setStatus(int status) {
        this.status = status;  // 将传入的status参数赋值给对象的status属性
    }

/**
 * 获取激活码的方法
 * @return 返回激活码字符串
 */
    public String getActivationCode() {
        return activationCode; // 返回成员变量activationCode的值
    }

    public void setActivationCode(String activationCode) {
        this.activationCode = activationCode;
    }

/**
 * 获取头部URL的方法
 * @return 返回headerUrl的值，即头部资源的URL地址
 */
    public String getHeaderUrl() { // 方法定义开始，获取头部URL的方法
        return headerUrl; // 返回头部URL的值
    }

/**
 * 设置头像URL的方法
 * @param headerUrl 头像的URL地址
 */
    public void setHeaderUrl(String headerUrl) {
        this.headerUrl = headerUrl;    // 将传入的URL参数赋值给当前对象的headerUrl属性
    }

/**
 * 获取创建时间的方法
 * @return 返回创建时间对象
 */
    public Date getCreateTime() {
        return createTime; // 返回创建时间属性
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
    @Override
    public String toString() {

        // 返回User对象的字符串表示形式，包含所有属性
        return "User{" +               // 开始标记User对象
                "id=" + id +            // 添加id属性
                ", username='" + username + '\'' +  // 添加username属性，使用单引号包围字符串值
                ", salt='" + salt + '\'' +          // 添加salt属性，使用单引号包围字符串值
                ", email='" + email + '\'' +        // 添加email属性，使用单引号包围字符串值
                ", type=" + type +                 // 添加type属性
                ", status=" + status +             // 添加status属性
                ", activationCode='" + activationCode + '\'' +  // 添加activationCode属性，使用单引号包围字符串值
                ", headerUrl='" + headerUrl + '\'' +            // 添加headerUrl属性，使用单引号包围字符串值
                ", createTime=" + createTime +     // 添加createTime属性
                '}';                              // 结束标记User对象
    }

}
