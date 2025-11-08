package com.game2048;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.game2048.database.GameDatabase;
import com.game2048.database.Score;
import com.game2048.game.GameManager;
import com.game2048.views.GameBoardView;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";
    private static final String PREFS_NAME = "GamePrefs";
    private static final String KEY_BEST_SCORE = "bestScore";
    
    // IMPORTANTE: Cambiar estos IDs por los tuyos de AdMob
    // Estos son IDs de prueba, debes reemplazarlos con tus IDs reales
    private static final String BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"; // Test ID
    private static final String INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"; // Test ID
    private static final String REWARDED_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"; // Test ID
    
    private GameBoardView gameBoardView;
    private TextView scoreText;
    private TextView bestScoreText;
    private Button newGameButton;
    private Button undoButton;
    private Button leaderboardButton;
    
    private GameManager gameManager;
    private SharedPreferences preferences;
    private GameDatabase database;
    private ExecutorService executorService;
    
    // Ads
    private AdView bannerAdView;
    private InterstitialAd interstitialAd;
    private RewardedAd rewardedAd;
    private int gamesPlayed = 0;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        // Inicializar vistas
        gameBoardView = findViewById(R.id.gameBoardView);
        scoreText = findViewById(R.id.scoreText);
        bestScoreText = findViewById(R.id.bestScoreText);
        newGameButton = findViewById(R.id.newGameButton);
        undoButton = findViewById(R.id.undoButton);
        leaderboardButton = findViewById(R.id.leaderboardButton);
        
        // Inicializar base de datos
        database = GameDatabase.getInstance(this);
        executorService = Executors.newSingleThreadExecutor();
        
        // Inicializar preferencias
        preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        
        // Inicializar game manager
        gameManager = new GameManager();
        gameManager.setBestScore(preferences.getInt(KEY_BEST_SCORE, 0));
        gameManager.setListener(new GameManager.GameListener() {
            @Override
            public void onScoreChanged(int score, int bestScore) {
                updateScores(score, bestScore);
            }
            
            @Override
            public void onGridChanged() {
                gameBoardView.setGrid(gameManager.getGrid());
                undoButton.setEnabled(gameManager.canUndo());
            }
            
            @Override
            public void onGameOver() {
                showGameOverDialog();
            }
            
            @Override
            public void onWin() {
                showWinDialog();
            }
        });
        
        // Configurar listeners
        gameBoardView.setOnSwipeListener(direction -> gameManager.move(direction));
        
        newGameButton.setOnClickListener(v -> {
            showNewGameConfirmation();
        });
        
        undoButton.setOnClickListener(v -> {
            if (gameManager.canUndo()) {
                showRewardedAdForUndo();
            }
        });
        
        leaderboardButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LeaderboardActivity.class);
            startActivity(intent);
        });
        
        // Inicializar AdMob
        initializeAds();
        
        // Actualizar UI
        gameBoardView.setGrid(gameManager.getGrid());
        updateScores(gameManager.getScore(), gameManager.getBestScore());
    }
    
    private void initializeAds() {
        // Inicializar Mobile Ads SDK
        MobileAds.initialize(this, initializationStatus -> {
            Log.d(TAG, "AdMob initialized");
        });
        
        // Cargar Banner Ad
        loadBannerAd();
        
        // Precargar Interstitial Ad
        loadInterstitialAd();
        
        // Precargar Rewarded Ad
        loadRewardedAd();
    }
    
    private void loadBannerAd() {
        bannerAdView = findViewById(R.id.adView);
        bannerAdView.setAdSize(AdSize.BANNER);
        bannerAdView.setAdUnitId(BANNER_AD_UNIT_ID);
        
        AdRequest adRequest = new AdRequest.Builder().build();
        bannerAdView.loadAd(adRequest);
    }
    
    private void loadInterstitialAd() {
        AdRequest adRequest = new AdRequest.Builder().build();
        
        InterstitialAd.load(this, INTERSTITIAL_AD_UNIT_ID, adRequest,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd ad) {
                        interstitialAd = ad;
                        Log.d(TAG, "Interstitial ad loaded");
                        
                        interstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                            @Override
                            public void onAdDismissedFullScreenContent() {
                                interstitialAd = null;
                                loadInterstitialAd(); // Precargar el siguiente
                            }
                            
                            @Override
                            public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
                                interstitialAd = null;
                            }
                        });
                    }
                    
                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        interstitialAd = null;
                        Log.d(TAG, "Interstitial ad failed to load: " + loadAdError.getMessage());
                    }
                });
    }
    
    private void loadRewardedAd() {
        AdRequest adRequest = new AdRequest.Builder().build();
        
        RewardedAd.load(this, REWARDED_AD_UNIT_ID, adRequest,
                new RewardedAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull RewardedAd ad) {
                        rewardedAd = ad;
                        Log.d(TAG, "Rewarded ad loaded");
                        
                        rewardedAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                            @Override
                            public void onAdDismissedFullScreenContent() {
                                rewardedAd = null;
                                loadRewardedAd(); // Precargar el siguiente
                            }
                            
                            @Override
                            public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
                                rewardedAd = null;
                            }
                        });
                    }
                    
                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        rewardedAd = null;
                        Log.d(TAG, "Rewarded ad failed to load: " + loadAdError.getMessage());
                    }
                });
    }
    
    private void showInterstitialAd() {
        if (interstitialAd != null) {
            interstitialAd.show(this);
        } else {
            Log.d(TAG, "Interstitial ad not ready");
        }
    }
    
    private void showRewardedAdForUndo() {
        if (rewardedAd != null) {
            rewardedAd.show(this, rewardItem -> {
                // Usuario vio el ad completo, permitir undo
                gameManager.undo();
                Toast.makeText(this, "Move undone!", Toast.LENGTH_SHORT).show();
            });
        } else {
            // Si no hay ad disponible, permitir undo gratis (opcional)
            Toast.makeText(this, "Ad not available, try again", Toast.LENGTH_SHORT).show();
            loadRewardedAd(); // Intentar cargar de nuevo
        }
    }
    
    private void updateScores(int score, int bestScore) {
        // Animar el cambio de score
        animateScoreChange(scoreText, Integer.parseInt(scoreText.getText().toString()), score);
        
        bestScoreText.setText(String.valueOf(bestScore));
        
        // Guardar best score
        if (bestScore > preferences.getInt(KEY_BEST_SCORE, 0)) {
            preferences.edit().putInt(KEY_BEST_SCORE, bestScore).apply();
            // Animar best score también
            animateBestScoreChange();
        }
    }
    
    private void animateScoreChange(final TextView textView, int oldScore, final int newScore) {
        android.animation.ValueAnimator animator = android.animation.ValueAnimator.ofInt(oldScore, newScore);
        animator.setDuration(300);
        animator.setInterpolator(new android.view.animation.DecelerateInterpolator());
        animator.addUpdateListener(animation -> {
            textView.setText(String.valueOf(animation.getAnimatedValue()));
        });
        
        // Pulso visual
        textView.animate()
                .scaleX(1.2f)
                .scaleY(1.2f)
                .setDuration(150)
                .withEndAction(() -> textView.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(150)
                        .start())
                .start();
        
        animator.start();
    }
    
    private void animateBestScoreChange() {
        bestScoreText.animate()
                .scaleX(1.3f)
                .scaleY(1.3f)
                .setDuration(200)
                .withEndAction(() -> bestScoreText.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(200)
                        .start())
                .start();
    }
    
    private void showGameOverDialog() {
        // Mostrar interstitial ad cada 3 game overs
        gamesPlayed++;
        if (gamesPlayed % 3 == 0) {
            showInterstitialAd();
        }
        
        // Guardar puntuación
        saveScore(gameManager.getScore());
        
        new AlertDialog.Builder(this)
                .setTitle(R.string.game_over)
                .setMessage(getString(R.string.your_score, gameManager.getScore()))
                .setPositiveButton(R.string.try_again, (dialog, which) -> {
                    gameManager.resetGame();
                })
                .setNegativeButton(R.string.leaderboard, (dialog, which) -> {
                    Intent intent = new Intent(MainActivity.this, LeaderboardActivity.class);
                    startActivity(intent);
                })
                .setCancelable(false)
                .show();
    }
    
    private void showWinDialog() {
        saveScore(gameManager.getScore());
        
        new AlertDialog.Builder(this)
                .setTitle(R.string.you_win)
                .setMessage(getString(R.string.your_score, gameManager.getScore()))
                .setPositiveButton(R.string.continue_game, (dialog, which) -> {
                    // Continuar jugando
                })
                .setNegativeButton(R.string.new_game, (dialog, which) -> {
                    gameManager.resetGame();
                })
                .show();
    }
    
    private void showNewGameConfirmation() {
        if (gameManager.getScore() > 0) {
            new AlertDialog.Builder(this)
                    .setTitle("Start New Game?")
                    .setMessage("Your current progress will be lost.")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        gameManager.resetGame();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        } else {
            gameManager.resetGame();
        }
    }
    
    private void saveScore(int score) {
        if (score > 0) {
            executorService.execute(() -> {
                Score scoreEntry = new Score(score, System.currentTimeMillis());
                database.scoreDao().insert(scoreEntry);
                database.scoreDao().keepOnlyTop10();
            });
        }
    }
    
    @Override
    protected void onPause() {
        if (bannerAdView != null) {
            bannerAdView.pause();
        }
        super.onPause();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        if (bannerAdView != null) {
            bannerAdView.resume();
        }
        // Actualizar best score por si cambió en leaderboard
        executorService.execute(() -> {
            int bestScore = database.scoreDao().getBestScore();
            runOnUiThread(() -> {
                gameManager.setBestScore(bestScore);
                updateScores(gameManager.getScore(), bestScore);
            });
        });
    }
    
    @Override
    protected void onDestroy() {
        if (bannerAdView != null) {
            bannerAdView.destroy();
        }
        executorService.shutdown();
        super.onDestroy();
    }
}
