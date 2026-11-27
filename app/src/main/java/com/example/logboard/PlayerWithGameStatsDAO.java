package com.example.logboard;

import androidx.room.Dao;
import androidx.room.Query;
import androidx.room.Transaction;

import java.util.List;

@Dao
public interface PlayerWithGameStatsDAO {

    @Transaction
    @Query("SELECT * FROM Player")
    public List<PlayerWithGameStats> getPlayerWithGameStats();
}
