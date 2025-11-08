package com.game2048.model;

public class GameState {
    private Tile[][] grid;
    private int score;

    public GameState(Tile[][] grid, int score) {
        this.grid = grid;
        this.score = score;
    }

    public Tile[][] getGrid() {
        return grid;
    }

    public int getScore() {
        return score;
    }

    public GameState copy() {
        Tile[][] newGrid = new Tile[4][4];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                newGrid[i][j] = grid[i][j].copy();
            }
        }
        return new GameState(newGrid, score);
    }
}
