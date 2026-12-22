package com.nosibi.wms.warehouse.dto;

import com.nosibi.wms.warehouse.WarehouseStatus;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class WarehouseResponse {
    private Long id;
    private String code;
    private String name;
    private String address;

    @Enumerated(EnumType.STRING)
    private WarehouseStatus status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
