package com.game2048.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ScoreDao {
    @Insert
    void insert(Score score);
    
    @Query("SELECT * FROM scores ORDER BY score DESC LIMIT 10")
    List<Score> getTopScores();
    
    @Query("SELECT MAX(score) FROM scores")
    int getBestScore();
    
    @Query("DELETE FROM scores WHERE id NOT IN (SELECT id FROM scores ORDER BY score DESC LIMIT 10)")
    void keepOnlyTop10();
}
