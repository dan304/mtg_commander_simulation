package com.mtg.commander.model;

public class Counter {
    private CounterType type;
    private int count;
    
    public Counter(CounterType type, int count) {
        this.type = type;
        this.count = count;
    }
    
    // Getters and setters
    public CounterType getType() {
        return type;
    }
    
    public void setType(CounterType type) {
        this.type = type;
    }
    
    public int getCount() {
        return count;
    }
    
    public void setCount(int count) {
        this.count = count;
    }
}