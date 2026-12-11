package com.gymforge.Validation;


import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = StrongPasswordValidator.class)
public @interface StrongPassword {

    int minLength();

    String message() default "A jelszó legalább 8 karakter legyen, tartalmazzon számot és betűt";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};


}
