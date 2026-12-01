package com.business.backend.mail;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MailService {

    private final MailMapper mailMapper;
    private final JavaMailSender mailSender;

    /** 발송 이력을 남기고 메일을 보낸다. 발송에 실패하면 이력도 롤백된다 */
    @Transactional
    public void send(MailRequest request, Integer userSeq) {
        mailMapper.insertEmail(userSeq, request);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(request.emailReceiver());
        message.setSubject(request.subject());
        message.setText(request.body());
        mailSender.send(message);
    }
}
