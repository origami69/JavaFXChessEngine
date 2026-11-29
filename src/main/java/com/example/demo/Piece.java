package com.example.demo;

import java.util.ArrayList;

public class Piece {
    //if general moves is the same as kill moves
    //if empty then we dont move
    //slide is default else it is a jump
    private Boolean isSlide = true;
    private Boolean isWhite = true;
    public int[][] generalMoves;
    //set to null if the same
    public int[][] killMoves;

    private String name;
    public Piece(String name){
        this.name = name;
    }

    public void setIsSlide(Boolean isSlide) {
        this.isSlide = isSlide;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setWhite(Boolean white) {
        isWhite = white;
    }

    public String getName() {
        return name;
    }

    public Boolean getSlide() {
        return isSlide;
    }

    public Boolean getWhite() {
        return isWhite;
    }
}
