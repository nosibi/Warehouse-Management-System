package com.nosibi.wms.member;

import com.nosibi.wms.member.dto.MemberRequest;
import com.nosibi.wms.member.dto.MemberResponse;
import com.nosibi.wms.security.principal.MemberPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/members")
@RequiredArgsConstructor
public class AdminMemberController {
    private final MemberService memberService;

    //관리자 계정 생성
    @PostMapping("/enroll")
    @Operation(summary = "관리자 계정 생성 API")
    public ResponseEntity<MemberResponse> registerAdmin(@RequestBody MemberRequest memberRequest){
        MemberResponse adminResponse = memberService.registerAdmin(memberRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(adminResponse);
    }
    //계정 등록 승인
    @PatchMapping("/approval")
    @Operation(summary = "계정 등록 승인 API",description = "일반 사용자가 등록한 계정을 승인하여 status를 APPROVED로 변경")
    public ResponseEntity<MemberResponse> approveMember(@RequestParam Long memberId){
        MemberResponse memberResponse = memberService.approveMember(memberId);
        return ResponseEntity.status(HttpStatus.OK).body(memberResponse);
    }
    //사용자 등급 변경
    @PatchMapping("/role")
    @Operation(summary = "사용자 등급 변경 API")
    public ResponseEntity<Void> updateUserRole(@AuthenticationPrincipal MemberPrincipal memberPrincipal, @RequestParam Long memberId, @RequestBody MemberRole memberRole){
        memberService.changeMemberRole(memberPrincipal.getId(),memberId, memberRole);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
    //특정 창고 권한 부여
    @PatchMapping("/authority/grant")
    @Operation(summary = "특정 창고 권한 부여 API", description = "창고 관리자 등급일 경우 지정한 창고에 대한 권한을 부여")
    public ResponseEntity<Void> grantMember(@RequestParam Long memberId, @RequestParam Long warehouseId){
        memberService.assignWarehouseManager(memberId, warehouseId);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
    //특정 창고 권한 박탈
    @PatchMapping("/authority/revoke")
    @Operation(summary = "특정 창고 권한 박탈 API", description = "창고 관리자 등급일 경우 권한이 부여되어 있는 창고에 대한 권한을 박탈")
    public ResponseEntity<Void> depriveMember(@RequestParam Long memberId, @RequestParam Long warehouseId){
        memberService.depriveWarehouseManager(memberId, warehouseId);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
    //사용자 조회
    @GetMapping("/find")
    @Operation(summary = "사용자 조회 API", description = "사용자 ID를 통해 특정 사용자를 조회")
    public ResponseEntity<MemberResponse> getMember(@RequestParam Long memberId){
        MemberResponse memberResponse = memberService.findMember(memberId);
        return ResponseEntity.status(HttpStatus.OK).body(memberResponse);
    }
    //사용자 리스트 조회
    @GetMapping("/findAll")
    @Operation(summary = "사용자 리스트 조회 API",description = "모든 사용자 리스트를 조회하여 페이징 처리")
    public ResponseEntity<Page<MemberResponse>> getMemberList(@ParameterObject Pageable pageable){
        Page<MemberResponse> memberList = memberService.findMemberList(pageable);
        return ResponseEntity.status(HttpStatus.OK).body(memberList);
    }
}
