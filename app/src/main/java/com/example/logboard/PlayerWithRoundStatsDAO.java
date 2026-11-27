package com.example.logboard;

import androidx.room.Dao;
import androidx.room.Query;
import androidx.room.Transaction;

import java.util.List;

@Dao
public interface PlayerWithRoundStatsDAO {

    @Transaction
    @Query("SELECT * FROM Player")
    public List<PlayerWithRoundStats> getPlayerWithRoundStats();
}
