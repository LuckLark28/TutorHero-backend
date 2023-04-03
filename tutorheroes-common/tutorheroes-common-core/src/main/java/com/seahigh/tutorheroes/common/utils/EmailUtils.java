package com.seahigh.tutorheroes.common.utils;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.Properties;

public class EmailUtils {
    private final static String MAIL_HOST = "smtp.163.com";
    private final static String MAIL_PORT = "465";
    private final static String MAIL_USER = "uom1234@163.com";
    private final static String MAIL_PASSWORD = "LIECQHJCRTOAPPIV";

    // TODO 用于发送邮件
    private static MimeMessage createMail(){
        try {
            Properties properties = new Properties();
            properties.put("mail.smtp.auth", true);
            properties.put("mail.smtp.host", MAIL_HOST);
            properties.put("mail.transport.protocol", "smtp");
            properties.put("mail.smtp.port", MAIL_PORT);
            properties.put("mail.user", MAIL_USER);
            properties.put("mail.password", MAIL_PASSWORD);
            // 构建授权信息，用于进行SMTP进行身份验证
            Authenticator authenticator = new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(MAIL_USER, MAIL_PASSWORD);
                }
            };
            // 使用环境属性和授权信息，创建邮件会话
            Session mailSession = Session.getInstance(properties, authenticator);
            // 创建邮件消息
            return new MimeMessage(mailSession);
        }catch (Exception e){
            e.printStackTrace();
        }
        return null;
    }

    public static boolean sendEmail(String to, String title, String text) {
        MimeMessage message = createMail();
        if (message==null){
            return false;
        }
        try {
            // 设置发件人
            InternetAddress form = new InternetAddress(MAIL_USER);
            message.setFrom(form);

            // 设置收件人
            InternetAddress toAddress = new InternetAddress(to);
            message.setRecipient(Message.RecipientType.TO, toAddress);

            // 设置邮件标题
            message.setSubject(title);

            // 设置邮件的内容体
            message.setContent(text, "text/html;charset=UTF-8");
            message.saveChanges();


            // 发送邮件
            Transport.send(message);
        }catch (Exception e){
            e.printStackTrace();
        }
        return true;
    }
}
