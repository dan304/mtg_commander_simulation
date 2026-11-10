package com.mtg.commander.model;

public enum Colour {
    WHITE("W"),
    BLUE("U"), 
    BLACK("B"),
    RED("R"),
    GREEN("G");
    
    private final String symbol;
    
    Colour(String symbol) {
        this.symbol = symbol;
    }
    
    public String getSymbol() {
        return symbol;
    }
}