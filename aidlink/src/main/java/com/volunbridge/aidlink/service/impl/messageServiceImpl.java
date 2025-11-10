package com.volunbridge.aidlink.service.impl;

import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.Email;
import com.sendgrid.helpers.mail.objects.Personalization;
import com.volunbridge.aidlink.service.MessageService;

import com.sendgrid.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@Service
public class messageServiceImpl implements MessageService {

    @Value("${sendgrid.api.key}")
    private String sendGridApiKey;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Override
    public void sendEmail(String name,String email) {
        // 信件基本資料

        String verificationCode = String.format("%04d", new Random().nextInt(10000));
        System.out.println("驗證碼：" + verificationCode);

        // 將驗證碼存入 Redis，並設定 10 分鐘 TTL
        cacheVerificationCode(email, verificationCode);

        Email from = new Email("yilynn0519@gmail.com"); //SendGrid 驗證過的寄件人
        String templateId = "d-b1fddecf693249018ced6b001d50a0e4"; // 你的模板 ID
        Mail mail = new Mail();
        mail.setFrom(from);
        mail.setTemplateId(templateId);

        Personalization personalization = new Personalization();
        personalization.addTo(new Email(email));
        personalization.addDynamicTemplateData("volunteer_name",name);
        personalization.addDynamicTemplateData("verification_code", verificationCode);

        mail.addPersonalization(personalization);

        SendGrid sg = new SendGrid(sendGridApiKey);
        Request request = new Request();

        try {
            request.setMethod(Method.POST);
            request.setEndpoint("mail/send");
            request.setBody(mail.build());
            Response response = sg.api(request);

            // 印出回應
            System.out.println("狀態碼: " + response.getStatusCode());
            System.out.println("回應內容: " + response.getBody());
            System.out.println("回應標頭: " + response.getHeaders());

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }


    public void cacheVerificationCode(String email, String verificationCode) {
        redisTemplate.opsForValue().set(email, verificationCode, 10, TimeUnit.MINUTES);
    }

    @Override
    public boolean validatedEmail(String email, String code) {
        String cachedCode = redisTemplate.opsForValue().get(email);
        if (cachedCode != null && cachedCode.equals(code)) {
            redisTemplate.delete(email);
            return true;
        }
        return false;
    }
    @Override
    public void sendStatusEmail(String name,String email,String status,String taskName) {
        Email from = new Email("yilynn0519@gmail.com"); //SendGrid 驗證過的寄件人
        String templateId = "d-1246d8460f90437a8542b54e92944c8a"; // 你的模板 ID
        Mail mail = new Mail();
        mail.setFrom(from);
        mail.setTemplateId(templateId);



        Personalization personalization = new Personalization();
        personalization.addTo(new Email(email));
        personalization.addDynamicTemplateData("name",name);
        personalization.addDynamicTemplateData("status",status);
        personalization.addDynamicTemplateData("taskName",taskName);

        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("西元 yyyy / MM / dd HH:mm");
        String formattedDateTime = now.format(formatter);
        personalization.addDynamicTemplateData("time", formattedDateTime);

        mail.addPersonalization(personalization);

        SendGrid sg = new SendGrid(sendGridApiKey);
        Request request = new Request();

        try {
            request.setMethod(Method.POST);
            request.setEndpoint("mail/send");
            request.setBody(mail.build());
            Response response = sg.api(request);

            // 印出回應
            System.out.println("狀態碼: " + response.getStatusCode());
            System.out.println("回應內容: " + response.getBody());
            System.out.println("回應標頭: " + response.getHeaders());

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

}