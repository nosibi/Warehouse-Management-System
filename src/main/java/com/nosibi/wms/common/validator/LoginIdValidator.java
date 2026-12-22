package com.nosibi.wms.common.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class LoginIdValidator implements ConstraintValidator<LoginId, String> {
    @Override
    public boolean isValid(String s, ConstraintValidatorContext constraintValidatorContext) {
        if(s.length() >= 8 && s.length() <= 12) {
            return s.matches("^[a-zA-Z]+$");
        }
        return false;
    }
}
