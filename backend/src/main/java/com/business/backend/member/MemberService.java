package com.business.backend.member;

import com.business.backend.common.SessionUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberMapper memberMapper;
    private final PasswordEncoder passwordEncoder;

    /**
     * 아이디 · 비밀번호가 맞으면 회원, 아니면 null (승인 여부는 호출하는 쪽에서 판단).
     * 이전 방식(salt 없는 SHA-256)으로 저장된 계정은 로그인에 성공하는 순간 BCrypt 로 바꿔 저장한다.
     */
    public Member authenticate(String userId, String rawPassword) {
        Member member = memberMapper.findByUserId(userId);
        if (member == null || member.getPassword() == null) {
            return null;
        }

        String stored = member.getPassword();
        if (isBcrypt(stored)) {
            return passwordEncoder.matches(rawPassword, stored) ? member : null;
        }
        if (stored.equals(legacySha256(rawPassword))) {
            memberMapper.updatePassword(userId, passwordEncoder.encode(rawPassword));
            return member;
        }
        return null;
    }

    public SessionUser toSessionUser(Member member) {
        return new SessionUser(member.getUserSeq(), member.getUserId(), member.getUserName(), member.getRole());
    }

    /** 가입 신청. 관리자가 승인해야 로그인할 수 있다. 이미 있는 아이디면 false */
    public boolean signup(SignupRequest request) {
        if (memberMapper.existsByUserId(request.userId())) {
            return false;
        }
        Member member = new Member();
        member.setUserId(request.userId());
        member.setPassword(passwordEncoder.encode(request.password()));
        member.setUserName(request.userName());
        member.setEmail(request.email());
        member.setRole(request.role());
        member.setApproved(false);
        memberMapper.insert(member);
        return true;
    }

    public List<MemberSummary> findAll() {
        return memberMapper.findAll();
    }

    /** 승인 상태 변경. 대상이 없으면 false */
    public boolean changeApproval(String userId, boolean approved) {
        return memberMapper.updateApproval(userId, approved) == 1;
    }

    private boolean isBcrypt(String value) {
        return value.startsWith("$2a$") || value.startsWith("$2b$") || value.startsWith("$2y$");
    }

    /** 리팩토링 이전 저장 방식. 기존 계정 확인에만 쓴다 */
    private String legacySha256(String raw) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return Base64.getEncoder().encodeToString(md.digest(raw.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not found", e);
        }
    }
}
