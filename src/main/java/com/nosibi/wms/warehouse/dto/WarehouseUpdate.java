package com.nosibi.wms.warehouse.dto;

import com.nosibi.wms.warehouse.WarehouseStatus;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class WarehouseUpdate {
    @Pattern(regexp = ".*\\S.*", message = "식별 코드는 공백일 수 없습니다.")
    private String code;
    @Pattern(regexp = ".*\\S.*", message = "창고 이름은 공백일 수 없습니다.")
    private String name;
    @Pattern(regexp = ".*\\S.*", message = "창고 주소는 공백일 수 없습니다.")
    private String address;
    private WarehouseStatus status;
}
