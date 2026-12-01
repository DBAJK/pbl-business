package com.business.backend.member;

import com.business.backend.common.SessionUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody @Valid LoginRequest request, HttpServletRequest httpRequest) {
        Member member = memberService.authenticate(request.userId(), request.password());
        if (member == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "아이디와 비밀번호를 확인하세요."));
        }
        if (!member.isApproved()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", "관리자 승인 대기 중인 계정입니다."));
        }

        // 로그인 전 세션을 버리고 새로 발급 (세션 고정 방지)
        HttpSession old = httpRequest.getSession(false);
        if (old != null) {
            old.invalidate();
        }
        SessionUser user = memberService.toSessionUser(member);
        httpRequest.getSession(true).setAttribute(SessionUser.KEY, user);
        return ResponseEntity.ok(user);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public ResponseEntity<SessionUser> me(@SessionAttribute(name = SessionUser.KEY, required = false) SessionUser user) {
        return user == null ? ResponseEntity.status(HttpStatus.UNAUTHORIZED).build() : ResponseEntity.ok(user);
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody @Valid SignupRequest request) {
        if (!memberService.signup(request)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "이미 사용 중인 아이디입니다."));
        }
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
