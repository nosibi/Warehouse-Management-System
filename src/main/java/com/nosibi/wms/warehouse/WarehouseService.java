package com.nosibi.wms.warehouse;

import com.nosibi.wms.common.exception.AccessDeniedException;
import com.nosibi.wms.common.exception.NotFoundException;
import com.nosibi.wms.member.Member;
import com.nosibi.wms.member.MemberRepository;
import com.nosibi.wms.member.MemberRole;
import com.nosibi.wms.warehouse.dto.WarehouseRequest;
import com.nosibi.wms.warehouse.dto.WarehouseResponse;
import com.nosibi.wms.warehouse.dto.WarehouseUpdate;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.nosibi.wms.warehouse.WarehouseAuthority.AUTHORIZED;

@Service
@RequiredArgsConstructor
@Transactional
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;
    private final WarehouseAssignmentRepository warehouseAssignmentRepository;
    private final MemberRepository memberRepository;

    @PreAuthorize("hasRole('ADMIN')")
    public WarehouseResponse registerWarehouse(WarehouseRequest createRequest) {
        Warehouse warehouse = new Warehouse(
                            createRequest.getCode(),
                            createRequest.getName(),
                            createRequest.getAddress(),
                            createRequest.getStatus());
        Warehouse savedWarehouse = warehouseRepository.save(warehouse);
        return savedWarehouse.convert();
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void updateWarehouse(Long warehouseId, WarehouseUpdate updateRequest) {
        Warehouse warehouse = warehouseRepository.findById(warehouseId).orElseThrow(()-> new NotFoundException("창고를 찾을 수 없습니다. id = " + warehouseId));
        warehouse.updateWarehouseInfo(updateRequest);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public WarehouseResponse activateWarehouse(Long warehouseId) {
        Warehouse warehouse = warehouseRepository.findById(warehouseId).orElseThrow(()-> new NotFoundException("창고를 찾을 수 없습니다. id = " + warehouseId));
        warehouse.activate();
        return warehouse.convert();
    }

    @PreAuthorize("hasRole('ADMIN')")
    public WarehouseResponse deleteWarehouse(Long warehouseId) {
        Warehouse warehouse = warehouseRepository.findById(warehouseId).orElseThrow(()-> new NotFoundException("창고를 찾을 수 없습니다. id = " + warehouseId));
        warehouse.softDelete();
        return warehouse.convert();
    }

    @PreAuthorize("hasRole('ADMIN')")
    public List<WarehouseResponse> findAllWarehouse() {
        List<Warehouse> warehouseList = warehouseRepository.findAll();
        return warehouseList.stream().map(Warehouse::convert).toList();
    }

    @PreAuthorize("hasRole('WAREHOUSE_MANAGER')")
    public List<WarehouseResponse> findAllAuthorizedWarehouse(Long memberId) {
        List<WarehouseAssignment> warehouseAssignments = warehouseAssignmentRepository.findByMemberIdAndAuthority(memberId, AUTHORIZED).orElseThrow(() -> new NotFoundException("권한이 부여된 창고가 없습니다. 사용자 id = " + memberId));
        List<WarehouseResponse> responseList = new ArrayList<>();
        for (WarehouseAssignment warehouseAssignment : warehouseAssignments) {
            Warehouse warehouse = warehouseRepository.findById(warehouseAssignment.getWarehouse().getId()).orElseThrow(() -> new NotFoundException("해당 창고를 찾을 수 없습니다. id = " + warehouseAssignment.getWarehouse().getId()));
            responseList.add(warehouse.convert());
        }
        return responseList;
    }

    @PreAuthorize("hasAnyRole('ADMIN','WAREHOUSE_MANAGER')")
    public WarehouseResponse findWarehouse(Long warehouseId, Long memberId) {
        MemberRole memberRole = validateWarehouseAccess(warehouseId, memberId);
        switch (memberRole) {
            case ADMIN -> {
                Warehouse warehouse = warehouseRepository.findById(warehouseId).orElseThrow(() -> new NotFoundException("해당 창고를 찾을 수 없습니다. id = " + warehouseId));
                return warehouse.convert();
            }
            case WAREHOUSE_MANAGER -> {
                Warehouse warehouse = warehouseRepository.findAccessibleWarehouse(warehouseId,memberId).orElseThrow(()->new AccessDeniedException("해당 창고에 접근 권한이 없습니다. id = " + warehouseId));
                return warehouse.convert();
            }
        }
        throw new AccessDeniedException("접근 권한이 없습니다. 현재 권한 = " + memberRole);
    }

    private MemberRole validateWarehouseAccess(Long warehouseId, Long memberId){
        Member member = memberRepository.findById(memberId).orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다. id = " + memberId));
        if(!warehouseRepository.existsById(warehouseId)){
            throw new NotFoundException("해당 창고를 찾을 수 없습니다. id = " +  warehouseId);
        }
        switch (member.getRole()){
            case USER -> {
                throw new AccessDeniedException("접근 권한이 없습니다. 현재 권한 = " + member.getRole());
            }
            case WAREHOUSE_MANAGER -> {
                WarehouseAssignment warehouseAssignment = warehouseAssignmentRepository.findByWarehouseIdAndMemberId(warehouseId, memberId).orElseThrow(() -> new NotFoundException("해당 창고를 찾을 수 없습니다. id = " + warehouseId));
                if (warehouseAssignment.getAuthority() != AUTHORIZED){
                    throw new AccessDeniedException("접근 권한이 없습니다.");
                }
                return MemberRole.WAREHOUSE_MANAGER;
            }
            case ADMIN -> {
                return MemberRole.ADMIN;
            }
        }
        throw new NotFoundException("존재하지 않는 권한입니다. 현재 권한 = " +  member.getRole());
    }
}