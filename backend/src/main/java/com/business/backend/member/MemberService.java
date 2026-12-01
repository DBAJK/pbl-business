package com.business.backend.member;

import com.business.backend.common.SessionUser;
import lombok.RequiredArgsConstructor;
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

    /** 아이디 · 비밀번호가 맞으면 회원, 아니면 null (승인 여부는 호출하는 쪽에서 판단) */
    public Member authenticate(String userId, String rawPassword) {
        Member member = memberMapper.findByUserId(userId);
        if (member == null || member.getPassword() == null) {
            return null;
        }
        return member.getPassword().equals(sha256(rawPassword)) ? member : null;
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
        member.setPassword(sha256(request.password()));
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

    private String sha256(String raw) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return Base64.getEncoder().encodeToString(md.digest(raw.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not found", e);
        }
    }
}
