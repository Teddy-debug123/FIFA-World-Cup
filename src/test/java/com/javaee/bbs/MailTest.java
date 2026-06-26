package com.javaee.bbs;
import com.javaee.bbs.util.MailClient;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@RunWith(SpringRunner.class)
@SpringBootTest
@ContextConfiguration(classes= App.class)
public class MailTest {
    @Autowired
    private MailClient mailClient;

    @Autowired
    private TemplateEngine templateEngine;

    @Test
    public void testConstentMail(){
        mailClient.sendMail("12345612xin@sina.com","Test","It is a test");
    }
    @Test
    public void testHtmlMail(){
        Context context=new Context();
        context.setVariable("username","张三");
        String content=templateEngine.process("mail/demo",context);
        System.out.println(content);
        mailClient.sendMail("12345612xin@sina.com","hello",content);
    }
}