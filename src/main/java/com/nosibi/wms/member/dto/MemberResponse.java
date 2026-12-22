package com.nosibi.wms.member.dto;

import com.nosibi.wms.member.MemberRole;
import com.nosibi.wms.member.MemberStatus;
import com.nosibi.wms.warehouse.dto.WarehouseResponse;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@AllArgsConstructor
public class MemberResponse {
    private Long id;
    private String loginId;
    private String name;
    private MemberRole role;
    private MemberStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<WarehouseResponse> warehouseResponses = new ArrayList<>();
}
