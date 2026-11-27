package com.example.logboard;

import androidx.room.Dao;
import androidx.room.Query;
import androidx.room.Transaction;

import java.util.List;

@Dao
public interface GameWithRoundsDAO {

    @Transaction
    @Query("SELECT * FROM Game")
    public List<GameWithRounds> getGameWithRounds();
}
