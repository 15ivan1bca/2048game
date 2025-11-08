package com.game2048;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.game2048.adapters.ScoreAdapter;
import com.game2048.database.GameDatabase;
import com.game2048.database.Score;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LeaderboardActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private TextView emptyView;
    private ScoreAdapter adapter;
    private GameDatabase database;
    private ExecutorService executorService;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);
        
        recyclerView = findViewById(R.id.scoresRecyclerView);
        emptyView = findViewById(R.id.emptyView);
        Button closeButton = findViewById(R.id.closeButton);
        
        database = GameDatabase.getInstance(this);
        executorService = Executors.newSingleThreadExecutor();
        
        adapter = new ScoreAdapter(new ArrayList<>());
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
        
        closeButton.setOnClickListener(v -> finish());
        
        loadScores();
    }
    
    private void loadScores() {
        executorService.execute(() -> {
            List<Score> scores = database.scoreDao().getTopScores();
            runOnUiThread(() -> {
                if (scores.isEmpty()) {
                    recyclerView.setVisibility(View.GONE);
                    emptyView.setVisibility(View.VISIBLE);
                } else {
                    recyclerView.setVisibility(View.VISIBLE);
                    emptyView.setVisibility(View.GONE);
                    adapter.updateScores(scores);
                }
            });
        });
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        executorService.shutdown();
    }
}
