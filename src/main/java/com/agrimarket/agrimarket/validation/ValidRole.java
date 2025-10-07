package com.agrimarket.agrimarket.validation;

import com.agrimarket.agrimarket.entity.User;
import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValidRole.RoleValidator.class)
@Documented
public @interface ValidRole {
    String message() default "Invalid role specified";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

    class RoleValidator implements ConstraintValidator<ValidRole, User.Role> {
        @Override
        public boolean isValid(User.Role role, ConstraintValidatorContext context) {
            if (role == null) {
                return false;
            }

            // Check if the role is one of the allowed values
            return role == User.Role.FARMER ||
                    role == User.Role.BUYER ||
                    role == User.Role.ADMIN;
        }
    }
}
