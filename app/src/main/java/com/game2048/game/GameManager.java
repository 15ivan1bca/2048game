package com.game2048.game;

import com.game2048.model.GameState;
import com.game2048.model.Tile;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Stack;

public class GameManager {
    private static final int GRID_SIZE = 4;
    private Tile[][] grid;
    private int score;
    private int bestScore;
    private Random random;
    private Stack<GameState> undoStack;
    private boolean canUndo;
    
    public interface GameListener {
        void onScoreChanged(int score, int bestScore);
        void onGridChanged();
        void onGameOver();
        void onWin();
    }
    
    private GameListener listener;
    
    public GameManager() {
        grid = new Tile[GRID_SIZE][GRID_SIZE];
        random = new Random();
        undoStack = new Stack<>();
        canUndo = false;
        resetGame();
    }
    
    public void setListener(GameListener listener) {
        this.listener = listener;
    }
    
    public void setBestScore(int bestScore) {
        this.bestScore = bestScore;
    }
    
    public void resetGame() {
        score = 0;
        canUndo = false;
        undoStack.clear();
        
        // Inicializar grid vacío
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                grid[i][j] = new Tile(0);
            }
        }
        
        // Añadir 2 fichas iniciales
        addRandomTile();
        addRandomTile();
        
        if (listener != null) {
            listener.onScoreChanged(score, bestScore);
            listener.onGridChanged();
        }
    }
    
    private void addRandomTile() {
        List<int[]> emptyTiles = new ArrayList<>();
        
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                if (grid[i][j].isEmpty()) {
                    emptyTiles.add(new int[]{i, j});
                }
            }
        }
        
        if (!emptyTiles.isEmpty()) {
            int[] pos = emptyTiles.get(random.nextInt(emptyTiles.size()));
            // 90% probabilidad de 2, 10% de 4
            int value = random.nextInt(10) < 9 ? 2 : 4;
            grid[pos[0]][pos[1]] = new Tile(value);
        }
    }
    
    public boolean move(Direction direction) {
        // Guardar estado para undo
        saveState();
        
        boolean moved = false;
        
        // Resetear flags de merge
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                grid[i][j].setMerged(false);
            }
        }
        
        switch (direction) {
            case UP:
                moved = moveUp();
                break;
            case DOWN:
                moved = moveDown();
                break;
            case LEFT:
                moved = moveLeft();
                break;
            case RIGHT:
                moved = moveRight();
                break;
        }
        
        if (moved) {
            addRandomTile();
            canUndo = true;
            
            if (listener != null) {
                listener.onGridChanged();
                listener.onScoreChanged(score, Math.max(score, bestScore));
            }
            
            if (isGameOver()) {
                if (listener != null) {
                    listener.onGameOver();
                }
            } else if (hasWon()) {
                if (listener != null) {
                    listener.onWin();
                }
            }
        } else {
            // No se movió, quitar el último estado guardado
            if (!undoStack.isEmpty()) {
                undoStack.pop();
            }
        }
        
        return moved;
    }
    
    private void saveState() {
        Tile[][] gridCopy = new Tile[GRID_SIZE][GRID_SIZE];
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                gridCopy[i][j] = grid[i][j].copy();
            }
        }
        undoStack.push(new GameState(gridCopy, score));
        
        // Mantener solo los últimos 1 estados (para undo de video ad)
        if (undoStack.size() > 1) {
            undoStack.remove(0);
        }
    }
    
    public boolean undo() {
        if (canUndo && !undoStack.isEmpty()) {
            GameState previousState = undoStack.pop();
            grid = previousState.getGrid();
            score = previousState.getScore();
            canUndo = false;
            
            if (listener != null) {
                listener.onGridChanged();
                listener.onScoreChanged(score, bestScore);
            }
            return true;
        }
        return false;
    }
    
    public boolean canUndo() {
        return canUndo && !undoStack.isEmpty();
    }
    
    private boolean moveLeft() {
        boolean moved = false;
        
        for (int i = 0; i < GRID_SIZE; i++) {
            int[] line = new int[GRID_SIZE];
            for (int j = 0; j < GRID_SIZE; j++) {
                line[j] = grid[i][j].getValue();
            }
            
            int[] newLine = mergeLine(line);
            
            for (int j = 0; j < GRID_SIZE; j++) {
                if (grid[i][j].getValue() != newLine[j]) {
                    moved = true;
                }
                grid[i][j].setValue(newLine[j]);
            }
        }
        
        return moved;
    }
    
    private boolean moveRight() {
        boolean moved = false;
        
        for (int i = 0; i < GRID_SIZE; i++) {
            int[] line = new int[GRID_SIZE];
            for (int j = 0; j < GRID_SIZE; j++) {
                line[j] = grid[i][GRID_SIZE - 1 - j].getValue();
            }
            
            int[] newLine = mergeLine(line);
            
            for (int j = 0; j < GRID_SIZE; j++) {
                if (grid[i][GRID_SIZE - 1 - j].getValue() != newLine[j]) {
                    moved = true;
                }
                grid[i][GRID_SIZE - 1 - j].setValue(newLine[j]);
            }
        }
        
        return moved;
    }
    
    private boolean moveUp() {
        boolean moved = false;
        
        for (int j = 0; j < GRID_SIZE; j++) {
            int[] line = new int[GRID_SIZE];
            for (int i = 0; i < GRID_SIZE; i++) {
                line[i] = grid[i][j].getValue();
            }
            
            int[] newLine = mergeLine(line);
            
            for (int i = 0; i < GRID_SIZE; i++) {
                if (grid[i][j].getValue() != newLine[i]) {
                    moved = true;
                }
                grid[i][j].setValue(newLine[i]);
            }
        }
        
        return moved;
    }
    
    private boolean moveDown() {
        boolean moved = false;
        
        for (int j = 0; j < GRID_SIZE; j++) {
            int[] line = new int[GRID_SIZE];
            for (int i = 0; i < GRID_SIZE; i++) {
                line[i] = grid[GRID_SIZE - 1 - i][j].getValue();
            }
            
            int[] newLine = mergeLine(line);
            
            for (int i = 0; i < GRID_SIZE; i++) {
                if (grid[GRID_SIZE - 1 - i][j].getValue() != newLine[i]) {
                    moved = true;
                }
                grid[GRID_SIZE - 1 - i][j].setValue(newLine[i]);
            }
        }
        
        return moved;
    }
    
    private int[] mergeLine(int[] line) {
        int[] result = new int[GRID_SIZE];
        int position = 0;
        
        // Primero, mover todos los valores no-cero a la izquierda
        for (int i = 0; i < GRID_SIZE; i++) {
            if (line[i] != 0) {
                result[position++] = line[i];
            }
        }
        
        // Luego, mergear valores adyacentes iguales
        for (int i = 0; i < GRID_SIZE - 1; i++) {
            if (result[i] != 0 && result[i] == result[i + 1]) {
                result[i] *= 2;
                score += result[i];
                result[i + 1] = 0;
            }
        }
        
        // Finalmente, mover de nuevo a la izquierda
        int[] finalResult = new int[GRID_SIZE];
        position = 0;
        for (int i = 0; i < GRID_SIZE; i++) {
            if (result[i] != 0) {
                finalResult[position++] = result[i];
            }
        }
        
        return finalResult;
    }
    
    private boolean isGameOver() {
        // Verificar si hay movimientos posibles
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                if (grid[i][j].isEmpty()) {
                    return false;
                }
                
                // Verificar merge horizontal
                if (j < GRID_SIZE - 1 && grid[i][j].getValue() == grid[i][j + 1].getValue()) {
                    return false;
                }
                
                // Verificar merge vertical
                if (i < GRID_SIZE - 1 && grid[i][j].getValue() == grid[i + 1][j].getValue()) {
                    return false;
                }
            }
        }
        
        return true;
    }
    
    private boolean hasWon() {
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                if (grid[i][j].getValue() == 2048) {
                    return true;
                }
            }
        }
        return false;
    }
    
    public Tile[][] getGrid() {
        return grid;
    }
    
    public int getScore() {
        return score;
    }
    
    public int getBestScore() {
        return bestScore;
    }
    
    public enum Direction {
        UP, DOWN, LEFT, RIGHT
    }
}
