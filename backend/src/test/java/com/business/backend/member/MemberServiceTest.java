package com.business.backend.member;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class MemberServiceTest {

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private MemberMapper memberMapper;
    private MemberService memberService;

    @BeforeEach
    void setUp() {
        memberMapper = mock(MemberMapper.class);
        memberService = new MemberService(memberMapper, passwordEncoder);
    }

    @Test
    void BCrypt_비밀번호가_맞으면_로그인된다() {
        when(memberMapper.findByUserId("user1")).thenReturn(member("user1", passwordEncoder.encode("pw1234")));

        assertThat(memberService.authenticate("user1", "pw1234")).isNotNull();
        assertThat(memberService.authenticate("user1", "wrong")).isNull();
        verify(memberMapper, never()).updatePassword(anyString(), anyString());
    }

    @Test
    void 이전_SHA256_계정은_로그인_성공_시_BCrypt_로_바뀐다() throws Exception {
        String legacy = Base64.getEncoder().encodeToString(
                MessageDigest.getInstance("SHA-256").digest("pw1234".getBytes(StandardCharsets.UTF_8)));
        when(memberMapper.findByUserId("user1")).thenReturn(member("user1", legacy));

        assertThat(memberService.authenticate("user1", "pw1234")).isNotNull();

        ArgumentCaptor<String> saved = ArgumentCaptor.forClass(String.class);
        verify(memberMapper).updatePassword(eq("user1"), saved.capture());
        assertThat(passwordEncoder.matches("pw1234", saved.getValue())).isTrue();
    }

    @Test
    void 이전_SHA256_계정도_비밀번호가_틀리면_전환하지_않는다() throws Exception {
        String legacy = Base64.getEncoder().encodeToString(
                MessageDigest.getInstance("SHA-256").digest("pw1234".getBytes(StandardCharsets.UTF_8)));
        when(memberMapper.findByUserId("user1")).thenReturn(member("user1", legacy));

        assertThat(memberService.authenticate("user1", "wrong")).isNull();
        verify(memberMapper, never()).updatePassword(anyString(), anyString());
    }

    @Test
    void 없는_아이디는_null() {
        assertThat(memberService.authenticate("nobody", "pw")).isNull();
    }

    @Test
    void 가입_시_비밀번호는_해시로_저장되고_미승인_상태다() {
        when(memberMapper.existsByUserId("new1")).thenReturn(false);

        boolean created = memberService.signup(new SignupRequest("new1", "pw1234", "홍길동", "a@b.com", "사용자"));

        assertThat(created).isTrue();
        ArgumentCaptor<Member> saved = ArgumentCaptor.forClass(Member.class);
        verify(memberMapper).insert(saved.capture());
        assertThat(saved.getValue().getPassword()).isNotEqualTo("pw1234");
        assertThat(passwordEncoder.matches("pw1234", saved.getValue().getPassword())).isTrue();
        assertThat(saved.getValue().isApproved()).isFalse();
    }

    @Test
    void 이미_있는_아이디로는_가입할_수_없다() {
        when(memberMapper.existsByUserId("user1")).thenReturn(true);

        assertThat(memberService.signup(new SignupRequest("user1", "pw", "이름", "a@b.com", "사용자"))).isFalse();
        verify(memberMapper, never()).insert(any());
    }

    private Member member(String userId, String password) {
        Member member = new Member();
        member.setUserId(userId);
        member.setPassword(password);
        member.setApproved(true);
        return member;
    }
}
