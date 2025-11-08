package com.game2048.views;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.util.Log;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.game2048.R;
import com.game2048.game.GameManager;
import com.game2048.model.Tile;

import java.util.HashMap;
import java.util.Map;

public class GameBoardView extends View {
    private static final int GRID_SIZE = 4;
    private static final float TILE_MARGIN = 10f;
    private static final float CORNER_RADIUS = 8f;
    private static final long ANIMATION_DURATION = 200;
    private static final long MERGE_ANIMATION_DURATION = 150;
    
    private Paint backgroundPaint;
    private Paint tilePaint;
    private Paint textPaint;
    private Paint shadowPaint;
    private float tileSize;
    private float boardPadding = 20f;
    
    private Tile[][] grid;
    private GestureDetector gestureDetector;
    private OnSwipeListener swipeListener;
    
    // Animaciones
    private Map<String, Float> tileScales;
    private Map<String, Float> tileAlphas;
    private Map<String, TilePosition> tilePositions;
    private boolean isAnimating = false;
    
    private class TilePosition {
        float x, y;
        TilePosition(float x, float y) {
            this.x = x;
            this.y = y;
        }
    }
    
    public interface OnSwipeListener {
        void onSwipe(GameManager.Direction direction);
    }
    
    public GameBoardView(Context context) {
        super(context);
        init();
    }
    
    public GameBoardView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }
    
    private void init() {
        backgroundPaint = new Paint();
        backgroundPaint.setColor(ContextCompat.getColor(getContext(), R.color.board_background));
        backgroundPaint.setAntiAlias(true);
        
        tilePaint = new Paint();
        tilePaint.setAntiAlias(true);
        
        textPaint = new Paint();
        textPaint.setAntiAlias(true);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        
        shadowPaint = new Paint();
        shadowPaint.setAntiAlias(true);
        shadowPaint.setColor(Color.argb(40, 0, 0, 0));
        
        tileScales = new HashMap<>();
        tileAlphas = new HashMap<>();
        tilePositions = new HashMap<>();
        
        gestureDetector = new GestureDetector(getContext(), new SwipeGestureListener());
        
        // Configurar para recibir actualizaciones
        setWillNotDraw(false);
    }
    
    public void setOnSwipeListener(OnSwipeListener listener) {
        this.swipeListener = listener;
    }
    
    public void setGrid(Tile[][] grid) {
        Log.d("GameBoard", "===== setGrid() LLAMADO =====");
        
        // Siempre comparar con el grid anterior guardado
        if (this.grid != null) {
            Log.d("GameBoard", "Comparando con grid anterior");
            detectChanges(this.grid, grid);
        } else {
            Log.d("GameBoard", "Primera vez - no hay grid anterior");
        }
        
        // Hacer copia profunda del grid para la próxima comparación
        this.grid = copyGrid(grid);
        
        invalidate();
    }
    
    private Tile[][] copyGrid(Tile[][] original) {
        Tile[][] copy = new Tile[GRID_SIZE][GRID_SIZE];
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                copy[i][j] = new Tile(original[i][j].getValue());
            }
        }
        return copy;
    }
    
    private void detectChanges(Tile[][] oldGrid, Tile[][] newGrid) {
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                int oldValue = oldGrid[i][j].getValue();
                int newValue = newGrid[i][j].getValue();
                String key = i + "," + j;
                
                // Nueva ficha apareció
                if (newValue > 0 && oldValue == 0) {
                    Log.d("GameBoard", "Nueva ficha en " + key + " valor: " + newValue);
                    animateTileAppear(key);
                }
                // Ficha fusionada (valor aumentó)
                else if (newValue > oldValue && oldValue > 0) {
                    Log.d("GameBoard", "Fusión en " + key + " de " + oldValue + " a " + newValue);
                    animateTileMerge(key);
                }
            }
        }
    }
    
    private void animateTileAppear(final String key) {
        Log.d("GameBoard", "Iniciando animación de aparición para " + key);
        
        // Inicializar escala en 0 ANTES de animar
        tileScales.put(key, 0f);
        tileAlphas.put(key, 0f);
        
        ValueAnimator scaleAnimator = ValueAnimator.ofFloat(0f, 1f);
        scaleAnimator.setDuration(ANIMATION_DURATION);
        scaleAnimator.setInterpolator(new OvershootInterpolator(1.2f));
        scaleAnimator.addUpdateListener(animation -> {
            float value = (Float) animation.getAnimatedValue();
            tileScales.put(key, value);
            tileAlphas.put(key, value);
            Log.d("GameBoard", "Animando " + key + " escala: " + value);
            invalidate();
        });
        scaleAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                tileScales.remove(key);
                tileAlphas.remove(key);
                Log.d("GameBoard", "Animación terminada para " + key);
                invalidate();
            }
        });
        scaleAnimator.start();
    }
    
    private void animateTileMerge(final String key) {
        Log.d("GameBoard", "Iniciando animación de fusión para " + key);
        
        ValueAnimator scaleAnimator = ValueAnimator.ofFloat(1f, 1.3f, 1f);
        scaleAnimator.setDuration(MERGE_ANIMATION_DURATION);
        scaleAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        scaleAnimator.addUpdateListener(animation -> {
            float value = (Float) animation.getAnimatedValue();
            tileScales.put(key, value);
            invalidate();
        });
        scaleAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                tileScales.remove(key);
                invalidate();
            }
        });
        scaleAnimator.start();
    }
    
    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        setMeasuredDimension(width, width);
    }
    
    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        tileSize = (w - boardPadding * 2 - TILE_MARGIN * (GRID_SIZE + 1)) / GRID_SIZE;
    }
    
    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        
        // Dibujar fondo del tablero
        RectF boardRect = new RectF(0, 0, getWidth(), getHeight());
        canvas.drawRoundRect(boardRect, CORNER_RADIUS * 2, CORNER_RADIUS * 2, backgroundPaint);
        
        if (grid == null) return;
        
        // Dibujar fichas
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                drawTile(canvas, grid[i][j], i, j);
            }
        }
    }
    
    private void drawTile(Canvas canvas, Tile tile, int row, int col) {
        float x = boardPadding + TILE_MARGIN + col * (tileSize + TILE_MARGIN);
        float y = boardPadding + TILE_MARGIN + row * (tileSize + TILE_MARGIN);
        
        String key = row + "," + col;
        float scale = tileScales.containsKey(key) ? tileScales.get(key) : 1f;
        float alpha = tileAlphas.containsKey(key) ? tileAlphas.get(key) : 1f;
        
        // Log solo cuando hay animación
        if (scale != 1f) {
            Log.d("GameBoard", "Dibujando " + key + " con escala " + scale + " alpha " + alpha);
        }
        
        canvas.save();
        
        // Centro de la ficha para escalar
        float centerX = x + tileSize / 2;
        float centerY = y + tileSize / 2;
        
        // Trasladar al centro, escalar, y volver
        canvas.translate(centerX, centerY);
        canvas.scale(scale, scale);
        canvas.translate(-centerX, -centerY);
        
        // Sombra suave
        if (!tile.isEmpty() && scale > 0.3f) {
            RectF shadowRect = new RectF(x + 4, y + 4, x + tileSize + 4, y + tileSize + 4);
            shadowPaint.setAlpha((int)(40 * alpha));
            canvas.drawRoundRect(shadowRect, CORNER_RADIUS, CORNER_RADIUS, shadowPaint);
        }
        
        RectF rect = new RectF(x, y, x + tileSize, y + tileSize);
        
        // Color de la ficha con alpha
        int color = getTileColor(tile.getValue());
        tilePaint.setColor(color);
        tilePaint.setAlpha((int)(255 * alpha));
        canvas.drawRoundRect(rect, CORNER_RADIUS, CORNER_RADIUS, tilePaint);
        
        // Dibujar número si no está vacío
        if (!tile.isEmpty() && scale > 0.1f) {
            String text = String.valueOf(tile.getValue());
            
            // Color del texto
            int textColor = tile.getValue() <= 4 ? 
                ContextCompat.getColor(getContext(), R.color.text_dark) : 
                ContextCompat.getColor(getContext(), R.color.text_light);
            textPaint.setColor(textColor);
            textPaint.setAlpha((int)(255 * alpha));
            
            // Tamaño del texto
            textPaint.setTextSize(tile.getValue() < 100 ? tileSize * 0.5f :
                                 tile.getValue() < 1000 ? tileSize * 0.4f :
                                 tileSize * 0.35f);
            
            float textX = x + tileSize / 2;
            float textY = y + tileSize / 2 - (textPaint.descent() + textPaint.ascent()) / 2;
            
            canvas.drawText(text, textX, textY, textPaint);
        }
        
        canvas.restore();
        
        // Resetear alpha
        tilePaint.setAlpha(255);
        textPaint.setAlpha(255);
    }
    
    private int getTileColor(int value) {
        switch (value) {
            case 0: return ContextCompat.getColor(getContext(), R.color.empty_tile);
            case 2: return ContextCompat.getColor(getContext(), R.color.tile_2);
            case 4: return ContextCompat.getColor(getContext(), R.color.tile_4);
            case 8: return ContextCompat.getColor(getContext(), R.color.tile_8);
            case 16: return ContextCompat.getColor(getContext(), R.color.tile_16);
            case 32: return ContextCompat.getColor(getContext(), R.color.tile_32);
            case 64: return ContextCompat.getColor(getContext(), R.color.tile_64);
            case 128: return ContextCompat.getColor(getContext(), R.color.tile_128);
            case 256: return ContextCompat.getColor(getContext(), R.color.tile_256);
            case 512: return ContextCompat.getColor(getContext(), R.color.tile_512);
            case 1024: return ContextCompat.getColor(getContext(), R.color.tile_1024);
            case 2048: return ContextCompat.getColor(getContext(), R.color.tile_2048);
            default: return ContextCompat.getColor(getContext(), R.color.tile_super);
        }
    }
    
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        return gestureDetector.onTouchEvent(event) || super.onTouchEvent(event);
    }
    
    private class SwipeGestureListener extends GestureDetector.SimpleOnGestureListener {
        private static final int SWIPE_THRESHOLD = 100;
        private static final int SWIPE_VELOCITY_THRESHOLD = 100;
        
        @Override
        public boolean onDown(@NonNull MotionEvent e) {
            return true;
        }
        
        @Override
        public boolean onFling(MotionEvent e1, @NonNull MotionEvent e2, float velocityX, float velocityY) {
            float diffX = e2.getX() - e1.getX();
            float diffY = e2.getY() - e1.getY();
            
            if (Math.abs(diffX) > Math.abs(diffY)) {
                // Swipe horizontal
                if (Math.abs(diffX) > SWIPE_THRESHOLD && Math.abs(velocityX) > SWIPE_VELOCITY_THRESHOLD) {
                    if (diffX > 0) {
                        onSwipeRight();
                    } else {
                        onSwipeLeft();
                    }
                    return true;
                }
            } else {
                // Swipe vertical
                if (Math.abs(diffY) > SWIPE_THRESHOLD && Math.abs(velocityY) > SWIPE_VELOCITY_THRESHOLD) {
                    if (diffY > 0) {
                        onSwipeDown();
                    } else {
                        onSwipeUp();
                    }
                    return true;
                }
            }
            
            return false;
        }
    }
    
    private void onSwipeLeft() {
        if (swipeListener != null) {
            swipeListener.onSwipe(GameManager.Direction.LEFT);
        }
    }
    
    private void onSwipeRight() {
        if (swipeListener != null) {
            swipeListener.onSwipe(GameManager.Direction.RIGHT);
        }
    }
    
    private void onSwipeUp() {
        if (swipeListener != null) {
            swipeListener.onSwipe(GameManager.Direction.UP);
        }
    }
    
    private void onSwipeDown() {
        if (swipeListener != null) {
            swipeListener.onSwipe(GameManager.Direction.DOWN);
        }
    }
}
