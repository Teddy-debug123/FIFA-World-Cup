package com.javaee.bbs.dao;

import com.javaee.bbs.entity.LoginTicket;
import org.apache.ibatis.annotations.*;

/**
 * @author: tianzihe
 * @date: 2026/5/8 - 08:31
 * @mail: maxtian123@hotmail.com
 * @info:
 */
@Mapper
public interface LoginTicketMapper {
    @Insert({
            "Insert into login_ticket(user_id,ticket,status,expired) ",
            "values(#{userId},#{ticket},#{status},#{expired})"
    })
    @Options(useGeneratedKeys = true, keyProperty = "id")
    // 添加登录凭证
    int insertLoginTicket(LoginTicket loginTicket);
    // 查找凭证
// 查找凭证
    @Select({
            "select id,user_id,ticket,status,expired ",
            "from login_ticket where ticket=#{ticket}"
            })
            LoginTicket selectByTicket(@Param("ticket") String ticket);
    @Update({
            "update login_ticket set status=#{status} where ticket=#{ticket}"
    })

    int updateStatus(String ticket, int status);
}
