package com.nosibi.wms.member;

import com.nosibi.wms.member.dto.MemberRequest;
import com.nosibi.wms.member.dto.MemberResponse;
import com.nosibi.wms.member.dto.MemberUpdate;
import com.nosibi.wms.security.principal.MemberPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/members")
@RequiredArgsConstructor
public class MemberController {
    private final MemberService memberService;

    @PostMapping("/enroll")
    @Operation(summary = "일반 사용자 계정 등록 API", description = "일반 사용자 계정 생성이 등록되며 관리자가 승인해주어야만 다른 기능을 사용할 수 있는 권한이 생김")
    public ResponseEntity<MemberResponse> registerMember(@Validated @RequestBody MemberRequest memberRequest) {
        MemberResponse memberResponse = memberService.enrollMember(memberRequest);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(memberResponse);
    }

    @PutMapping
    @Operation(summary = "사용자 정보 수정 API")
    public ResponseEntity<MemberResponse> updateMember(@AuthenticationPrincipal MemberPrincipal memberPrincipal, @Validated @RequestBody MemberUpdate memberUpdate) {
        MemberResponse memberResponse = memberService.updateMember(memberPrincipal.getId(), memberUpdate);
        return ResponseEntity.status(HttpStatus.OK).body(memberResponse);
    }

    @GetMapping
    @Operation(summary = "사용자 조회 API")
    public ResponseEntity<MemberResponse> getMember(@AuthenticationPrincipal MemberPrincipal memberPrincipal){
        return ResponseEntity.status(HttpStatus.OK).body(memberService.findMember(memberPrincipal.getId()));
    }

    @DeleteMapping
    @Operation(summary = "사용자 삭제 API")
    public ResponseEntity<String> deleteMember(@AuthenticationPrincipal MemberPrincipal memberPrincipal){
        memberService.deleteMember(memberPrincipal.getId());
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}