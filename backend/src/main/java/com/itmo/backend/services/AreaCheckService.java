package com.itmo.backend.services;

import com.itmo.backend.exceptions.ValidationException;
import com.itmo.backend.model.entity.Shot;
import com.itmo.backend.model.validators.ShotValidator;
import jakarta.ejb.Stateless;

public class AreaCheckService {
    public static boolean calculateResult(double x, double y, double r, boolean byClick) throws ValidationException {
        ShotValidator.validateX(x, byClick);
        ShotValidator.validateY(y, byClick);
        ShotValidator.validateR(r);
        boolean isInFirstQuarter = (y >= 0) && (x >= 0);
        boolean isInSecondQuarter = (y >= 0) && (x <= 0);
        boolean isInThirdQuarter = (y < 0) && (x < 0);
        boolean isInFourthQuarter = (y <= 0) && (x >= 0);

        return (( isInFirstQuarter & (Math.pow(x, 2) + Math.pow(y, 2) <= Math.pow(r, 2)) ) || ( isInSecondQuarter & (y <= (r + x)) ) || ( isInFourthQuarter  & (y >= -r) & (x <= r) )) & !isInThirdQuarter;
    }
}
