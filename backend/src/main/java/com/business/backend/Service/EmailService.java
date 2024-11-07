package com.business.backend.Service;

import com.business.backend.DAO.WebDAO;
import com.business.backend.WebVO.WebVO;
import jakarta.mail.MessagingException;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.util.Random;

@Slf4j
@Service
@AllArgsConstructor
public class EmailService {


    @Autowired(required = false)
    private WebDAO webDAO;
    private JavaMailSender mailSender;
    private final SpringTemplateEngine templateEngine;


    public void sendMail(WebVO vo) {
        webDAO.insertEmail(vo);
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(vo.getEmailReceiver());
        message.setSubject(vo.getSubject());
        message.setText(vo.getBody());
        message.setFrom(vo.getEmail()); // 발신자 이메일 주소

        mailSender.send(message);
    }

}