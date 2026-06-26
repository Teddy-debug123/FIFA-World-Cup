package com.javaee.bbs;

import com.javaee.bbs.dao.DiscussPostMapper;
import com.javaee.bbs.dao.LoginTicketMapper;
import com.javaee.bbs.dao.UserMapper;
import com.javaee.bbs.entity.DiscussPost;
import com.javaee.bbs.entity.LoginTicket;
import com.javaee.bbs.entity.User;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Date;
import java.util.List;

import com.javaee.bbs.util.BbsUtil;

/**
 * @author: tianzihe
 * @date: 2026/3/27 - 08:19
 * @mail: maxtian123@hotmail.com
 * @info:
 */
@RunWith(SpringRunner.class)
@SpringBootTest
@ContextConfiguration(classes = App.class)
public class MapperTest {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private DiscussPostMapper discussPostMapper;
    @Autowired
    private LoginTicketMapper loginTicketMapper;
    @Test
    public void testSelectUser1() {
        User user = userMapper.selectById(13);
        System.out.println(user);
    }

    @Test
    public void testSelectUser2() {
        User user = userMapper.selectByName("13");
        System.out.println(user);
    }

    @Test
    public void testSelectUser3() {
        User user = userMapper.selectByEmail("13@sina.com");
        System.out.println(user);
    }

    @Test
    public void testInsertUser() {
        User user = new User();
        user.setUsername("test1");
        user.setPassword("123456");
        user.setSalt("qwe");
        user.setEmail("123@qq.com");
        user.setHeaderUrl("qweqwe");
        user.setCreateTime(new Date());
        int row = userMapper.insertUser(user);
        System.out.println(row);
        System.out.println(user.getId());
    }

/**
 * 测试更新用户信息的方法
 * 该方法测试了用户Mapper中的三个更新操作：更新用户状态、更新用户头像URL和更新用户密码
 * 每个更新操作都会返回影响的行数，并打印输出
 */
    @Test
    public void testUpdateUser() {
    // 更新ID为161的用户的状态为1，并打印影响的行数
        int row = userMapper.updateStatus(161, 1);
        System.out.println(row);
    // 更新ID为161的用户的头像URL为"iopiop"，并打印影响的行数
        row = userMapper.updateHeaderUrl(161, "iopiop");
        System.out.println(row);
    // 更新ID为161的用户的密码为"zxczxc"，并打印影响的行数
        row = userMapper.updatePassword(161, "zxczxc");
        System.out.println(row);
    }

/**
 * 测试查询帖子列表的方法
 * 该方法用于测试两个功能：
 * 1. 查询指定数量的帖子列表
 * 2. 查询符合条件的帖子总数
 */
    @Test
    public void testSelectPosts() {
    // 查询前10条帖子，参数分别为：用户ID(0表示所有用户), 帖子类型(0表示所有类型), 帖子数量(10条)
        List<DiscussPost> list = discussPostMapper.selectDiscussPosts(0, 0, 10);
    // 遍历并打印每条帖子的信息
        for (DiscussPost post : list) {
            System.out.println(post);
        }
    // 查询符合条件的帖子总数，参数为：用户ID(0表示所有用户)
        int rows = discussPostMapper.selectDiscussPostRows(0);
    // 打印帖子总数
        System.out.println(rows);
    }
/**
 * 测试插入登录票据的方法
 * 用于验证LoginTicket实体类的数据插入功能是否正常
 */
    @Test
    public void testInsertLoginTicket(){
        // 创建一个新的LoginTicket对象
        LoginTicket loginTicket = new LoginTicket();
        // 设置用户ID为21
        loginTicket.setUserId(21);
        // 设置票据值为"abc"
        loginTicket.setTicket("abc");
        // 设置票据状态为0（通常表示有效状态）
        loginTicket.setStatus(0);
        // 设置票据过期时间为当前时间后1小时
        loginTicket.setExpired(new Date(System.currentTimeMillis()+1000*60*60));
        // 调用loginTicketMapper的insertLoginTicket方法将票据插入数据库
        loginTicketMapper.insertLoginTicket(loginTicket);
    }
/**
 * 测试登录票据的查询和状态更新功能
 * 该方法测试了登录票据的查询和状态更新两个操作
 * 首先查询票据"abc"，然后将其状态更新为1，再次查询验证状态是否更新成功
 */
    @Test
    public void testSelectLoginTicket(){
    // 查询票据为"abc"的登录信息
        LoginTicket loginTicket = loginTicketMapper.selectByTicket("abc");
    // 打印查询结果
        System.out.println(loginTicket);
    // 将票据"abc"的状态更新为1
        loginTicketMapper.updateStatus("abc", 1);
    // 再次查询票据为"abc"的登录信息
        loginTicket = loginTicketMapper.selectByTicket("abc");
    // 打印更新后的查询结果
        System.out.println(loginTicket);
    }

    /**
     * 测试计算密码MD5值
     */
    @Test
    public void testPasswordMd5() {
        String[] salts = {"abc123", "def456", "ghi789", "jkl012", "mno345", "pqr678", "stu901", "vwx234", "yzabc", "defgh"};
        String password = "123456";
        for (String salt : salts) {
            String md5Password = BbsUtil.md5(password + salt);
            System.out.println("salt: " + salt + " -> password: " + md5Password);
        }
    }
}
