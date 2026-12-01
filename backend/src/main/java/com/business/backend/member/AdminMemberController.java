package com.business.backend.member;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** 관리자 전용 회원 관리 (/api/admin/** 는 관리자 권한 검사 대상) */
@RestController
@RequestMapping("/api/admin/members")
@RequiredArgsConstructor
public class AdminMemberController {

    private final MemberService memberService;

    @GetMapping
    public List<MemberSummary> list() {
        return memberService.findAll();
    }

    @PatchMapping("/{userId}/approval")
    public ResponseEntity<Void> changeApproval(@PathVariable String userId, @RequestBody ApprovalRequest request) {
        return memberService.changeApproval(userId, request.approved())
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
