package com.gymforge.Validation;


import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;


public class StrongPasswordValidator implements ConstraintValidator<StrongPassword, String> {

    private int minLength;

    @Override
    public void initialize(StrongPassword annotation){
        this.minLength = annotation.minLength();
    }

    @Override
    public boolean isValid(String password, ConstraintValidatorContext context){



        if (password == null){
            return true;
        }

        boolean vanBetu = false;
        boolean vanSzam = false;
        boolean vanSpecialis = false;


        for (char c : password.toCharArray()){
            if (Character.isLetter(c)){
                vanBetu = true;
            }
            else if (Character.isDigit(c)){
                vanSzam = true;
            }
            else if(!Character.isWhitespace(c)){
                vanSpecialis = true;
            }
        }

        boolean elegHosszu = password.length() >= minLength;
        return elegHosszu && vanBetu && vanSzam;
    }

}
