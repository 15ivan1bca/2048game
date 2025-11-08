package com.game2048.model;

public class Tile {
    private int value;
    private boolean merged;

    public Tile(int value) {
        this.value = value;
        this.merged = false;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public boolean isMerged() {
        return merged;
    }

    public void setMerged(boolean merged) {
        this.merged = merged;
    }

    public boolean isEmpty() {
        return value == 0;
    }

    public Tile copy() {
        return new Tile(this.value);
    }
}
