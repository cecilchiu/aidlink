package com.volunbridge.aidlink.service;

import org.springframework.stereotype.Service;

@Service
public interface MessageService {

  void  sendEmail(String name,String email);

  boolean validatedEmail(String email, String code);

    void sendStatusEmail(String name,String email,String status,String taskName);

}
