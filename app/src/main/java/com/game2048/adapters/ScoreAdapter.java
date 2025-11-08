package com.game2048.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.game2048.R;
import com.game2048.database.Score;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ScoreAdapter extends RecyclerView.Adapter<ScoreAdapter.ScoreViewHolder> {
    private List<Score> scores;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("MMM d, yyyy", Locale.getDefault());
    
    public ScoreAdapter(List<Score> scores) {
        this.scores = scores;
    }
    
    public void updateScores(List<Score> newScores) {
        this.scores = newScores;
        notifyDataSetChanged();
    }
    
    @NonNull
    @Override
    public ScoreViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_score, parent, false);
        return new ScoreViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ScoreViewHolder holder, int position) {
        Score score = scores.get(position);
        holder.rankText.setText(String.valueOf(position + 1));
        holder.scoreText.setText(String.valueOf(score.getScore()));
        holder.dateText.setText(dateFormat.format(new Date(score.getTimestamp())));
        
        // Mostrar medallas para los primeros 3
        if (position == 0) {
            holder.medalText.setText("🥇");
        } else if (position == 1) {
            holder.medalText.setText("🥈");
        } else if (position == 2) {
            holder.medalText.setText("🥉");
        } else {
            holder.medalText.setText("");
        }
    }
    
    @Override
    public int getItemCount() {
        return scores.size();
    }
    
    static class ScoreViewHolder extends RecyclerView.ViewHolder {
        TextView rankText;
        TextView scoreText;
        TextView dateText;
        TextView medalText;
        
        ScoreViewHolder(View itemView) {
            super(itemView);
            rankText = itemView.findViewById(R.id.rankText);
            scoreText = itemView.findViewById(R.id.scoreItemText);
            dateText = itemView.findViewById(R.id.dateText);
            medalText = itemView.findViewById(R.id.medalText);
        }
    }
}
