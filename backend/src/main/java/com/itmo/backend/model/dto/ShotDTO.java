package com.itmo.backend.model.dto;

public class ShotDTO {
    private double x;
    private double y;
    private double r;
    private boolean byAreaClick;

    public ShotDTO(){

    }
    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getR() {
        return r;
    }

    public void setR(double r) {
        this.r = r;
    }

    public boolean isByAreaClick() {
        return byAreaClick;
    }

    public void setByAreaClick(boolean byAreaClick) {
        this.byAreaClick = byAreaClick;
    }
}
