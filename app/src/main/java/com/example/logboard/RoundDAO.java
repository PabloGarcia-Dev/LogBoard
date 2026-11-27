package com.example.logboard;

import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

public interface RoundDAO {
    @Insert
    void insertRound(Round round);
    @Update
    void updateRound(Round round);
    @Delete
    void deleteRound(Round round);
    @Query("SELECT * FROM Round WHERE roundID = :roundID")
    Player getRound(int roundID);
    @Query("SELECT * FROM Round")
    List<Round> getAllRounds();
}