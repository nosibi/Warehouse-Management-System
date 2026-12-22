package com.nosibi.wms.member.dto;

import com.nosibi.wms.common.validator.Password;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Data
@AllArgsConstructor
public class MemberUpdate {
    @Password
    private String password;
    @Length(min = 2, max = 10)
    private String name;
}