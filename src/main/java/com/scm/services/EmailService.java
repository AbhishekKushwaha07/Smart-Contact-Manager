package com.scm.services;

public interface EmailService {

    void sedEmail(String to,String subject,String body);

    void sendEmailWithHtml(String to,String subject,String HtmlPage);
}
