package com.nosibi.wms.member.dto;

import com.nosibi.wms.common.validator.LoginId;
import com.nosibi.wms.common.validator.Password;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Data
@AllArgsConstructor
public class MemberRequest {
    @LoginId
    @NotBlank(message = "아이디를 입력하십시오.")
    private String loginId;

    @Password
    @NotBlank(message = "비밀번호를 입력하십시오.")
    private String password;

    @Length(min = 2, max = 10)
    @NotBlank(message = "이름을 입력하십시오.")
    private String name;
}
