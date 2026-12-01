package com.business.backend.mail;

import com.business.backend.common.SessionUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/mail")
@RequiredArgsConstructor
public class MailController {

    private final MailService mailService;

    /** 보낸 사람은 요청 값이 아니라 로그인 사용자로 기록한다 */
    @PostMapping
    public ResponseEntity<Void> send(@RequestBody @Valid MailRequest request,
                                     @SessionAttribute(name = SessionUser.KEY, required = false) SessionUser user) {
        mailService.send(request, user == null ? null : user.userSeq());
        return ResponseEntity.noContent().build();
    }
}
