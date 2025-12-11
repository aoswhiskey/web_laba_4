package com.itmo.backend.model.validators;

import com.itmo.backend.exceptions.ValidationException;
import jakarta.ejb.Stateless;

public class ShotValidator {

    public static void validateX(double x, boolean areaClick) throws ValidationException {
        try{
            if (!areaClick && (x < -3 || x > 5)){
                throw new ValidationException("X must be in interval (-3, 5)");
            }
        } catch (NumberFormatException e){
            throw new ValidationException("X must be a double!");
        }

    }

    public static void validateY(double y, boolean areaClick) throws ValidationException{
        try{
            if (!areaClick && (y < -5 || y > 5)){
                throw new ValidationException("Y must be in interval (-5, 5)");
            }
        } catch (NumberFormatException e){
            throw new ValidationException("Y must be a double!");
        }

    }

    public static void validateR(double r) throws ValidationException{
        try{
            if (r < -3 || r > 5){
                throw new ValidationException("R must be in interval (-3, 5)");
            }
        } catch (NumberFormatException e){
            throw new ValidationException("R must be an double!");
        }
    }
}
