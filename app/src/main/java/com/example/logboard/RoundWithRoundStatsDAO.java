package com.example.logboard;

import androidx.room.Dao;
import androidx.room.Query;
import androidx.room.Transaction;

import java.util.List;

// DAO for RoundWithRoundStats entity
@Dao
public interface RoundWithRoundStatsDAO{
    @Transaction
    @Query("SELECT * FROM Round WHERE roundID = :roundID") // Query to get round with its stats
    RoundWithRoundStats getRoundWithStats(int roundID);
}
