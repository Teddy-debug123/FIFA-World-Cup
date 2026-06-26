package com.javaee.bbs.dao;

import com.javaee.bbs.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author: tianzihe
 * @date: 2026/3/23 - 14:36
 * @mail: maxtian123@hotmail.com
 * @info:
 */
@Mapper
public interface UserMapper {
    //查询方法,通过id，user，email查询用户信息
    User selectById(int id);
    User selectByName(String username);
    User selectByEmail(String email);

    //加入新用户的信息
    int insertUser(User user);
    //修改用户信息
    int updateStatus(@Param("id")int id,@Param("status")int status);

    int updatePassword(@Param("id")int id,@Param("password")String password);

    // 添加 @Param 注解指定别名
    int updateHeaderUrl(@Param("id") int id, @Param("headerUrl") String headerUrl);

    List<User> selectAll();

}
