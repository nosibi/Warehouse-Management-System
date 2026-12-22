package com.nosibi.wms.member;

import com.nosibi.wms.common.exception.AlreadyExistsException;
import com.nosibi.wms.common.exception.InvalidRoleException;
import com.nosibi.wms.common.exception.NotApprovedException;
import com.nosibi.wms.common.exception.NotFoundException;
import com.nosibi.wms.member.dto.MemberRequest;
import com.nosibi.wms.member.dto.MemberResponse;
import com.nosibi.wms.member.dto.MemberUpdate;
import com.nosibi.wms.warehouse.*;
import com.nosibi.wms.warehouse.dto.WarehouseResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

import static com.nosibi.wms.warehouse.WarehouseAuthority.AUTHORIZED;

@Service
@RequiredArgsConstructor
@Transactional
public class MemberService {

    private final MemberRepository memberRepository;
    private final WarehouseRepository warehouseRepository;
    private final WarehouseAssignmentRepository warehouseAssignmentRepository;
    private final PasswordEncoder passwordEncoder;

    //관리자 계정 생성
    public MemberResponse registerAdmin(MemberRequest createRequest) {
        if(memberRepository.existsByLoginId(createRequest.getLoginId())) {
            throw new AlreadyExistsException("중복된 ID 입니다. LoginId = " +  createRequest.getLoginId());
        }
        Member member = Member.createAdmin(createRequest, passwordEncoder);
        Member savedMember = memberRepository.save(member);
        return savedMember.convert();
    }

    //사용자 계정 생성 승인
    @PreAuthorize("hasRole('ADMIN')")
    public MemberResponse approveMember(Long memberId){
        Member member = memberRepository.findById(memberId).orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다. id = " + memberId));
        if(member.getStatus() !=  MemberStatus.PENDING){
            throw new IllegalStateException("이미 등록 승인이 된 사용자입니다. id = " + member.getId());
        }
        member.acceptMember();
        return member.convert();
    }

    //사용자 역할 변경
    @PreAuthorize("hasRole('ADMIN')")
    public void changeMemberRole(Long adminId, Long memberId, MemberRole role){
        Member member = memberRepository.findById(memberId).orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다. id = " + memberId));
        validateStatus(member);
        if(member.getRole() == role){
            throw new InvalidRoleException("이미 부여된 권한입니다. MemberRole = " + member.getRole());
        }
        if(member.getId().equals(adminId)){
            throw new InvalidRoleException("자기 자신의 등급은 변경할 수 없습니다.");
        }
        if(member.getRole() == MemberRole.ADMIN){
            throw new InvalidRoleException("관리자 계정의 등급은 변경할 수 없습니다.");
        }

        switch (role){
            case WAREHOUSE_MANAGER -> {
                member.grantManager();
            }
            case USER -> {
                if(warehouseAssignmentRepository.existsByMemberIdAndAuthority(memberId, AUTHORIZED)){
                    throw new InvalidRoleException("창고 권한을 박탈시켜야 변경이 가능합니다.");
                }
                member.resetUser();
            }
            case ADMIN -> {
                throw new InvalidRoleException("변경할 수 없는 역할입니다. role = " + role);
            }
        }
    }

    //창고 권한 부여
    @PreAuthorize("hasRole('ADMIN')")
    public void assignWarehouseManager(Long memberId, Long warehouseId) {
        Member member = memberRepository.findById(memberId).orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다. id = " + memberId));
        validateStatus(member);
        if(member.getRole() !=  MemberRole.WAREHOUSE_MANAGER){
            throw new InvalidRoleException("권한을 부여할 수 없습니다. MemberRole = " + member.getRole());
        }
        Warehouse warehouse = warehouseRepository.findById(warehouseId).orElseThrow(() -> new NotFoundException("창고를 찾을 수 없습니다. id = " + warehouseId));

        WarehouseAssignment assignment = warehouseAssignmentRepository.findByWarehouseIdAndMemberId(warehouseId, memberId).orElse(null);
        if(assignment != null){
            if(assignment.getAuthority() == AUTHORIZED){
                throw new AlreadyExistsException("이미 권한이 부여되어 있습니다. warehouseId = " + warehouseId + " memberId = " + memberId );
            }
            assignment.grantAuthority();
        }else {
            warehouseAssignmentRepository.save(new WarehouseAssignment(warehouse, member, AUTHORIZED));
        }
    }

    //창고 권한 박탈
    @PreAuthorize("hasRole('ADMIN')")
    public void depriveWarehouseManager(Long memberId, Long warehouseId) {
        Member member = memberRepository.findById(memberId).orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다. id = " + memberId));
        validateStatus(member);
        if(member.getRole() !=  MemberRole.WAREHOUSE_MANAGER){
            throw new InvalidRoleException("해당 창고에 권한이 없는 사용자입니다. MemberRole = " + member.getRole());
        }
        WarehouseAssignment warehouseAssignment = warehouseAssignmentRepository.findByWarehouseIdAndMemberId(warehouseId, memberId).orElseThrow(() -> new NotFoundException("해당 창고 권한을 찾을 수 없습니다. memberId = " + memberId + " warehouseId = " + warehouseId));
        if(warehouseAssignment.getAuthority() == WarehouseAuthority.UNAUTHORIZED){
            throw new InvalidRoleException("해당 창고에 권한이 없는 사용자입니다. Authority = " + warehouseAssignment.getAuthority());
        }
        warehouseAssignment.revokeAuthority();
    }

    //사용자 조회
    @PreAuthorize("hasAnyRole('ADMIN','WAREHOUSE_MANAGER','USER')")
    public MemberResponse findMember(Long memberId){
        Member member = memberRepository.findById(memberId).orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다. id = " + memberId));
        return convertMemberInfo(member);
    }

    //사용자 전체 조회
    @PreAuthorize("hasRole('ADMIN')")
    public Page<MemberResponse> findMemberList(Pageable pageable){
        return memberRepository.findAll(pageable).map(this::convertMemberInfo);
    }

    //사용자 계정 생성 등록
    public MemberResponse enrollMember(MemberRequest createRequest) {
        if(memberRepository.existsByLoginId(createRequest.getLoginId())) {
            throw new AlreadyExistsException("중복된 ID 입니다. LoginId = " +  createRequest.getLoginId());
        }
        Member member = Member.createUser(createRequest, passwordEncoder);
        Member savedMember = memberRepository.save(member);
        return savedMember.convert();
    }

    //사용자 계정 정보 수정
    @PreAuthorize("isAuthenticated() and #memberId == principal.id")
    public MemberResponse updateMember(Long memberId, MemberUpdate updateRequest) {
        Member member = memberRepository.findById(memberId).orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다. id = " + memberId));
        validateStatus(member);
        member.update(updateRequest,passwordEncoder);
        return member.convert();
    }

    //사용자 계정 삭제
    @PreAuthorize("isAuthenticated() and #memberId == principal.id")
    public void deleteMember(Long memberId){
        Member member = memberRepository.findById(memberId).orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다. id = " + memberId));
        member.softDelete();
    }

    //계정 등록 승인 여부 검증 메서드
    private void validateStatus(Member member){
        if(member.getStatus() != MemberStatus.APPROVED){
            throw new NotApprovedException("계정 등록 승인이 되지 않은 사용자입니다. id = " + member.getId());
        }
    }

    //부여된 창고 권한이 있을 경우 창고 정보 리스트를 포함, 없을 경우 미포함하여 변환
    private MemberResponse convertMemberInfo(Member member){
        if(warehouseAssignmentRepository.existsByMemberIdAndAuthority(member.getId(), AUTHORIZED)){
            List<WarehouseAssignment> warehouseAssignments = warehouseAssignmentRepository.findByMemberIdAndAuthority(member.getId(), AUTHORIZED).orElseThrow(()->new NotFoundException("창고 권한을 찾을 수 없습니다."));
            List<WarehouseResponse> responseList = new ArrayList<>();
            for (WarehouseAssignment warehouseAssignment : warehouseAssignments) {
                Warehouse warehouse = warehouseRepository.findById(warehouseAssignment.getWarehouse().getId()).orElseThrow(() -> new NotFoundException("창고를 찾을 수 없습니다. id = " + warehouseAssignment.getWarehouse().getId()));
                responseList.add(warehouse.convert());
            }
            return member.convert(responseList);
        }else {
            return member.convert();
        }
    }
}
