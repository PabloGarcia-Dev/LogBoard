package com.example.logboard;

import androidx.room.Dao;
import androidx.room.Query;
import androidx.room.Transaction;

import java.util.List;

@Dao
public interface RoundWithRoundStatsDAO {

    @Transaction
    @Query("SELECT * FROM Round")
    public List<RoundWithRoundStats> getRoundRoundStats();
}
