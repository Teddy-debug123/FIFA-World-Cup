package com.javaee.bbs.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;

/**
 * @author: tianzihe
 * @date: 2026/4/10 - 08:48
 * @mail: maxtian123@hotmail.com
 * @info:
 */
@Component
public class MailClient {
    //导入邮件相关核心组件
    @Autowired
    private JavaMailSender mailSender;
    //日志设置，将相关信息可以显示在日志上
    private static final Logger logger = LoggerFactory.getLogger(MailClient.class);
    //设置发件人，即设置文件里的发件邮箱，直接导入过来
    @Value("${spring.mail.username}")
    private String from;

    //发送邮件的方法，需要有收件邮箱，邮件的标题和内容
    public void sendMail (String to,String subject,String content){
        try {
            MimeMessage message = mailSender.createMimeMessage();
//用MimeMessage组件将信息存入到message中
            MimeMessageHelper helper = new MimeMessageHelper(message);
            helper.setFrom(from);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content, true);
//用send方法发送邮件
            mailSender.send(helper.getMimeMessage());
        } catch (MessagingException e) {
            logger.error("发送邮件失败:"+"e.getMessage()");
        }


    }
}

