package com.mtg.commander.model;

public enum Colour {
    WHITE("W"),
    BLUE("U"), 
    BLACK("B"),
    RED("R"),
    GREEN("G"),
    WHITE_P("W/P"),
    BLUE_P("U/P"),
    BLACK_P("B/P"),
    RED_P("R/P"),
    GREEN_P("G/P");
    
    private final String symbol;
    
    Colour(String symbol) {
        this.symbol = symbol;
    }
    
    public String getSymbol() {
        return symbol;
    }
}
